package com.evan.chess;

import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Turns exceptions thrown by any controller into error answers.
@RestControllerAdvice
class ErrorHandler {

    // An illegal move or a bad square: 400 Bad Request.
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorView badRequest(IllegalArgumentException e) {
        return new ErrorView(e.getMessage());
    }

    // A game that doesn't exist: 404 Not Found.
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ErrorView notFound(NoSuchElementException e) {
        return new ErrorView(e.getMessage());
    }
}
