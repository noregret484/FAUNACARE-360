package com.faunacare.faunacare360.exception;

public class DatabaseOperationException extends RuntimeException {
    public DatabaseOperationException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
