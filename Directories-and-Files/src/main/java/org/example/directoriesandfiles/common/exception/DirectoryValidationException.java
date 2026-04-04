package org.example.directoriesandfiles.common.exception;

public class DirectoryValidationException extends RuntimeException {

    public DirectoryValidationException(String message) {
        super(message);
    }

    public DirectoryValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
