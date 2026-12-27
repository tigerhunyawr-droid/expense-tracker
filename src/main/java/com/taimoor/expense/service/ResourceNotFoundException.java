package com.taimoor.expense.service;

/** Thrown when a requested expense or category does not exist. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
