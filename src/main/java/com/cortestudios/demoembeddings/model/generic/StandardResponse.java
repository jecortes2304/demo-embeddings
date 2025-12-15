package com.cortestudios.demoembeddings.model.generic;

import lombok.Data;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
public abstract class StandardResponse {
    private String statusCode;
    private String statusMessage;
}