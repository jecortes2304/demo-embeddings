package com.cortestudios.demoembeddings.service;

import com.cortestudios.demoembeddings.exception.ResourceAlreadyExistsException;
import com.cortestudios.demoembeddings.exception.ResourceNotFoundException;
import com.cortestudios.demoembeddings.model.CreateProductModel;
import com.cortestudios.demoembeddings.model.ProductFakeStoreApiModel;
import com.cortestudios.demoembeddings.model.ProductModel;
import com.cortestudios.demoembeddings.model.ProductSearchModel;
import com.cortestudios.demoembeddings.model.generic.PageInfo;
import com.cortestudios.demoembeddings.model.generic.Pagination;
import com.cortestudios.demoembeddings.persistence.entity.ProductEntity;
import com.cortestudios.demoembeddings.persistence.repository.ProductRepository;
import com.cortestudios.demoembeddings.persistence.specification.product.ProductSpecificationService;
import com.cortestudios.demoembeddings.util.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final OllamaApiClient ollamaApiClient;
    private final FakeStoreApiClient fakeStoreApiClient;
    private final ProductMapper productMapper;
    private final ProductSpecificationService productSpecificationService;

    @Async
    public void generarEmbeddingAsync(Long productId, String description) {
        ollamaApiClient.generarEmbedding(description)
                .map(this::toPgVectorLiteral)
                .subscribe(embString ->
                        productRepository.updateEmbedding(productId, embString)
                );
    }

    public List<ProductModel> populateDatabase() {
        if(productRepository.count() > 0) {
            throw new RuntimeException("Database is not empty. Population aborted.");
        }
        List<ProductFakeStoreApiModel> fakeProducts = fakeStoreApiClient.fetchProducts();
        List<ProductModel> productsModelList = productMapper.toModelFromFakeStoreApiModel(fakeProducts);
        List<ProductEntity> entityList = productMapper.toEntity(productsModelList);
        List<ProductEntity> savedList = productRepository.saveAll(entityList);

        savedList.forEach(saved ->
                generarEmbeddingAsync(saved.getId(), saved.getDescription().toLowerCase())
        );

        return productMapper.toModel(savedList);
    }

    public List<ProductModel> createSeveral(List<CreateProductModel> createProductModels) {
        List<String> names = createProductModels.stream()
                .map(CreateProductModel::getName)
                .toList();
        List<ProductEntity> entityList = productMapper.toEntityFromCreateModel(createProductModels);
        List<ProductEntity> productsAlreadyExists = productRepository.findAllByName(names);
        if (!productsAlreadyExists.isEmpty()){
            List<String> namesAlreadyExists = productsAlreadyExists.stream()
                    .map(ProductEntity::getName)
                    .toList();
            List<Long> ids = productsAlreadyExists.stream()
                    .map(ProductEntity::getId)
                    .toList();
            throw new ResourceAlreadyExistsException(namesAlreadyExists, ids);
        }
        List<ProductEntity> savedList = productRepository.saveAll(entityList);

        for (ProductEntity saved : savedList) {
            String description = saved.getDescription().toLowerCase();
            generarEmbeddingAsync(saved.getId(), description);
        }

        return productMapper.toModel(savedList);
    }

    public ProductModel getById(Long id) {
        ProductEntity entity = productRepository
                .findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return productMapper.toModel(entity);
    }

    public ProductModel update(Long id, CreateProductModel model) {
        model.setId(id);
        ProductEntity entity = productRepository
                .findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        entity.setName(model.getName());
        entity.setDescription(model.getDescription());
        entity.setCategory(model.getCategory());
        entity.setActive(model.isActive());

        ProductEntity saved = productRepository.save(entity);

        if (model.getDescription() != null) {
            generarEmbeddingAsync(saved.getId(), model.getDescription().toLowerCase());
        }

        return productMapper.toModel(saved);
    }

    public void delete(Long id) {
        ProductEntity entity = productRepository
                .findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        entity.setDeleted(true);
        productRepository.save(entity);
    }

    public Pagination<ProductModel> search(ProductSearchModel productSearchModel) {
        Sort sort = getSort(productSearchModel);
        Pageable pageable = PageRequest.of(productSearchModel.getPage(), productSearchModel.getSize(), sort);
        PageInfo.PageInfoBuilder pageInfoBuilder = PageInfo.builder();

        if (productSearchModel.getIsSemanticSearch() != null && productSearchModel.getIsSemanticSearch()
        && productSearchModel.getDescription() != null && !productSearchModel.getDescription().isEmpty()) {
            String textLowerCase = productSearchModel.getDescription().toLowerCase();
            List<Float> vec = ollamaApiClient.generarEmbedding(textLowerCase).block();
            String embAsString = toPgVectorLiteral(Objects.requireNonNull(vec));
            Page<Long> productIdsPage = productRepository.searchByEmbedding(embAsString, pageable);
            List<Long> productIds = productIdsPage.getContent();

            productSearchModel.setId(new HashSet<>(productIds));
            productSearchModel.setDescription(null);
        }
        return traditionalSearch(productSearchModel, pageable, pageInfoBuilder);
    }

    private Pagination<ProductModel> traditionalSearch(ProductSearchModel productSearchModel, Pageable pageable, PageInfo.PageInfoBuilder pageInfoBuilder) {
        Specification<ProductEntity> spec = productSpecificationService.createSpecification(productSearchModel);
        Page<ProductEntity> productsPage = productRepository.findAll(spec, pageable);
        List<ProductEntity> productEntityList = productsPage.getContent();
        List<ProductModel> productsModelList = productMapper.toModel(productEntityList);

        pageInfoBuilder.pageNumber(productsPage.getNumber())
                .pageSize(productsPage.getSize())
                .totalElements(productsPage.getTotalElements())
                .totalPages(productsPage.getTotalPages())
                .sort(productSearchModel.getSort() != null ? Set.copyOf(productSearchModel.getSort()) : Set.of())
                .build();

        return Pagination.<ProductModel>builder().content(productsModelList)
                .pageInfo(pageInfoBuilder.build())
                .build();
    }

    // Convierte List<Float> -> "[0.1,0.2,...]"
    private String toPgVectorLiteral(List<Float> vec) {
        return "[" +
                vec.stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(",")) +
                "]";
    }

    private Sort getSort(ProductSearchModel search) {
        if (search.getSort() == null || search.getSort().isEmpty()) {
            return Sort.unsorted();
        }

        List<Sort.Order> orders = search.getSort().stream()
                .map(sortStr -> {
                    String[] parts = sortStr.split(",");
                    String property = parts[0];
                    Sort.Direction direction = Sort.Direction.fromString(parts[1]);
                    return new Sort.Order(direction, property);
                })
                .collect(Collectors.toList());

        return Sort.by(orders);
    }
}
