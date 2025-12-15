package com.cortestudios.demoembeddings.model;

import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
public class ProductSearchModel {
    private Set<@Positive Long> id;
    private String name;
    private String description;
    private String category;
    private Boolean active;
    private Boolean deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isSemanticSearch;
    private int page;
    private int size;
    private Set<String> sort;
}
