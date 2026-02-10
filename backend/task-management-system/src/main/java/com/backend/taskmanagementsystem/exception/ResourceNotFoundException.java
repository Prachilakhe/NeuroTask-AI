package com.backend.taskmanagementsystem.exception;

/**
 * Thrown when a requested resource (e.g., Task, User) cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    // Default no-arg ctor (optional)
    public ResourceNotFoundException() {
        super();
    }

    // Single-arg message ctor
    public ResourceNotFoundException(String message) {
        super(message);
    }

    // Three-arg formatted ctor
    public ResourceNotFoundException(String resourceName,
                                     String fieldName,
                                     Object fieldValue) {
        super(String.format("%s not found with %s : '%s'",
                resourceName, fieldName, fieldValue));
    }
}
