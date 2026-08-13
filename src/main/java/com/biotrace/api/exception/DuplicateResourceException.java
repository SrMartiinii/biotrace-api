package com.biotrace.api.exception;

/**
 * Se lanza al intentar crear un recurso que ya existe
 * (un usuario con el mismo username, por ejemplo).
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}