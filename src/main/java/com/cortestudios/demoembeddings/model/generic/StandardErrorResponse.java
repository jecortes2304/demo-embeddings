package com.cortestudios.demoembeddings.model.generic;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@SuperBuilder
public class StandardErrorResponse extends StandardResponse {
    private List<String> errors;
}