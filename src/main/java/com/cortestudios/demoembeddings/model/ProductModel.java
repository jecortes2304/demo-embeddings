package com.cortestudios.demoembeddings.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProductModel {
    private Long id;
    private String name;
    private String description;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean active;
    private boolean deleted;
}
