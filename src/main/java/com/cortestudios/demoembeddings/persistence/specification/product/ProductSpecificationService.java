package com.cortestudios.demoembeddings.persistence.specification.product;

import com.cortestudios.demoembeddings.model.ProductSearchModel;
import com.cortestudios.demoembeddings.persistence.entity.ProductEntity;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public interface ProductSpecificationService {

    Specification<ProductEntity> createSpecification(ProductSearchModel searchModel);
}
