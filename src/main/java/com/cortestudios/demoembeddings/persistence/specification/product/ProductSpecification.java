package com.cortestudios.demoembeddings.persistence.specification.product;

import com.cortestudios.demoembeddings.persistence.entity.ProductEntity;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.Collection;

public abstract class ProductSpecification {
    public static Specification<ProductEntity> id(Collection<Long> ids) {
        return (root, query, criteriaBuilder) -> root.get("id").in(ids);
    }

    public static Specification<ProductEntity> name(String name) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("name"), name);
    }

    public static Specification<ProductEntity> category(String category) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.like(
            criteriaBuilder.lower(root.get("category")),
            "%" + category.toLowerCase() + "%"
        );
    }

    public static Specification<ProductEntity> description(String description) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.like(
                criteriaBuilder.lower(root.get("description")),
                "%" + description.toLowerCase() + "%"
        );
    }

    public static Specification<ProductEntity> active(Boolean active) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("active"), active);
    }

    public static Specification<ProductEntity> createdAt(LocalDateTime createdAt) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("createdAt"), createdAt);
    }

    public static Specification<ProductEntity> updatedAt(LocalDateTime updatedAt) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("updatedAt"), updatedAt);
    }

    public static Specification<ProductEntity> deleted(Boolean deleted) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("deleted"), deleted);
    }





}
