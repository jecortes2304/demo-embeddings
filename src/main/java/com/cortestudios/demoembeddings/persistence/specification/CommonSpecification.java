package com.cortestudios.demoembeddings.persistence.specification;

import org.springframework.data.jpa.domain.Specification;

import java.util.function.Function;

public class CommonSpecification {

    public static <T> Specification<T> notDeleted() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isFalse(root.get("deleted"));
    }

    public static <T, U> Specification<T> addIfNotEmpty(Specification<T> baseSpec, U values, Function<U, Specification<T>> specFunction) {
        if (values != null) {
            baseSpec = baseSpec.and(specFunction.apply(values));
        }

        return baseSpec;
    }
}
