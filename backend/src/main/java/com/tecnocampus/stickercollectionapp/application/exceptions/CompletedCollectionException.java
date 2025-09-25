package com.tecnocampus.stickercollectionapp.application.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.CREATED)
public class CompletedCollectionException extends Exception {
    public CompletedCollectionException(String message) {
        super(message);
    }
}
