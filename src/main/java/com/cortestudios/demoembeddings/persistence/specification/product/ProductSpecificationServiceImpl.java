package com.cortestudios.demoembeddings.persistence.specification.product;

import com.cortestudios.demoembeddings.model.ProductSearchModel;
import com.cortestudios.demoembeddings.persistence.entity.ProductEntity;
import com.cortestudios.demoembeddings.persistence.specification.CommonSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class ProductSpecificationServiceImpl implements ProductSpecificationService{
    @Override
    public Specification<ProductEntity> createSpecification(ProductSearchModel searchModel) {
        Specification<ProductEntity> spec = CommonSpecification.notDeleted();

        if (searchModel != null) {
            spec = CommonSpecification.addIfNotEmpty(spec, searchModel.getId(), ProductSpecification::id);
            spec = CommonSpecification.addIfNotEmpty(spec, searchModel.getName(), ProductSpecification::name);
            spec = CommonSpecification.addIfNotEmpty(spec, searchModel.getCategory(), ProductSpecification::category);
            spec = CommonSpecification.addIfNotEmpty(spec, searchModel.getDescription(), ProductSpecification::description);
            spec = CommonSpecification.addIfNotEmpty(spec, searchModel.getActive(), ProductSpecification::active);
            spec = CommonSpecification.addIfNotEmpty(spec, searchModel.getDeleted(), ProductSpecification::deleted);
            spec = CommonSpecification.addIfNotEmpty(spec, searchModel.getCreatedAt(), ProductSpecification::createdAt);
            spec = CommonSpecification.addIfNotEmpty(spec, searchModel.getUpdatedAt(), ProductSpecification::updatedAt);
        }

        return spec;
    }
}
