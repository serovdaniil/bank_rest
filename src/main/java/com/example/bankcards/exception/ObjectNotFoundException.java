package com.example.bankcards.exception;

/**
 * Exception thrown to indicate that a requested or required object was not found.
 * This runtime exception is typically used when an operation attempts to access
 * an object that does not exist.
 *
 * @author Serov Daniil
 * @version 1.0
 */
public class ObjectNotFoundException extends RuntimeException {

    /**
     * Constructs a new ObjectNotFoundException with the specified detail message.
     *
     * @param message the detail message that describes the reason for the exception
     */
    public ObjectNotFoundException(String message) {
        super(message);
    }

}