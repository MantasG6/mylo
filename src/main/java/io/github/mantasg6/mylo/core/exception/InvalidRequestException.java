package io.github.mantasg6.mylo.core.exception;

import lombok.Getter;

/**
 * Base exception thrown when a field in the request has a value that is not allowed.
 *
 */
@Getter
public class InvalidRequestException extends RuntimeException {

    /** Name of the request field that was rejected. */
    private final String field;

    public InvalidRequestException(String field, String message) {
        super(message);
        this.field = field;
    }
}
