package com.cortestudios.demoembeddings.util.mapper;

import com.cortestudios.demoembeddings.model.CreateProductModel;
import com.cortestudios.demoembeddings.model.ProductFakeStoreApiModel;
import com.cortestudios.demoembeddings.model.ProductModel;
import com.cortestudios.demoembeddings.persistence.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    ProductModel toModel(ProductEntity source);
    List<ProductModel> toModel(List<ProductEntity> source);

    ProductEntity toEntity(ProductModel source);
    List<ProductEntity> toEntity(List<ProductModel> source);

    ProductEntity toEntityFromCreateModel(CreateProductModel source);
    List<ProductEntity> toEntityFromCreateModel(List<CreateProductModel> source);

    @Mapping(target = "name", source = "title")
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "deleted", constant = "false")
    ProductModel toModelFromFakeStoreApiModel(ProductFakeStoreApiModel source);

    List<ProductModel> toModelFromFakeStoreApiModel(List<ProductFakeStoreApiModel> source);

}
