package com.cortestudios.demoembeddings.model;

import lombok.Data;

@Data
public class CreateProductModel {
    private Long id;
    private String name;
    private String description;
    private String category;
    private boolean active;
}
