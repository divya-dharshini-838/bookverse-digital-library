package com.bookverse.library.exception;

import org.springframework.http.HttpStatus;

public class BookVerseException extends RuntimeException {
    private final HttpStatus status;

    public BookVerseException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}
