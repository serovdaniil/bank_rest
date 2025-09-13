package com.example.bankcards.exception;

/**
 * Thrown to indicate that a requested funds transfer operation is not supported.
 * <p>
 * This exception can be thrown for various reasons, including unsupported transfer types,
 * currencies, amount limits, or account combinations.
 *
 * @author Serov Daniil
 * @version 1.0
 */
public class UnsupportedTransferException extends RuntimeException {

    public UnsupportedTransferException(String message) {
        super(message);
    }

}
