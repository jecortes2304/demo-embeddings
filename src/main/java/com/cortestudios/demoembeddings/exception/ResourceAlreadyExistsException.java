package com.cortestudios.demoembeddings.exception;

import java.util.List;

public class ResourceAlreadyExistsException extends RuntimeException {

    public ResourceAlreadyExistsException(List<String> names, List<Long> ids) {
        super("Resources with names " + names + " already exist with IDs " + ids + ".");
    }
}
