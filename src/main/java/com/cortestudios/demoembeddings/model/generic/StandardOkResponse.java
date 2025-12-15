package com.cortestudios.demoembeddings.model.generic;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;


@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@Getter
@Setter
public class StandardOkResponse<T> extends StandardResponse {
    private T result;
}