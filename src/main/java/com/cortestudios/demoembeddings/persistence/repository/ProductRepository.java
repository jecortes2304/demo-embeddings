package com.cortestudios.demoembeddings.persistence.repository;

import com.cortestudios.demoembeddings.persistence.entity.ProductEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

        @Query(
                value = """
            SELECT p.id
            FROM public.product p
            ORDER BY p.embedding <-> CAST(:embedding AS vector)
            LIMIT :#{#pageable.pageSize}
            OFFSET :#{#pageable.offset}""",
                countQuery = """
            SELECT COUNT(*)
            FROM public.product
        """,
                nativeQuery = true
        )
        Page<Long> searchByEmbedding(
                @Param("embedding") String embedding,
                Pageable pageable
        );

    Page<ProductEntity> findAll(Specification<ProductEntity> spec, Pageable pageable);

    @Query("SELECT p FROM ProductEntity p WHERE p.name IN :names AND p.deleted = false")
    List<ProductEntity> findAllByName(Collection<String> names);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE public.product SET embedding = cast(:embedding AS vector) WHERE id = :id
        """, nativeQuery = true)
    void updateEmbedding(@Param("id") Long id, @Param("embedding") String embedding);

    Optional<ProductEntity> findByIdAndDeletedFalse(Long id);
}
