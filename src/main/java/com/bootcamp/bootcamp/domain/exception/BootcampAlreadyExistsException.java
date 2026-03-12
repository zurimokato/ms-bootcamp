package com.bootcamp.bootcamp.domain.exception;

public class BootcampAlreadyExistsException extends RuntimeException {
    public BootcampAlreadyExistsException(String name) {
        super("El bootcamp con nombre '" + name + "' ya existe");
    }
}
