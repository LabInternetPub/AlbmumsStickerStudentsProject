package com.tecnocampus.stickercollectionapp.application.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.UNAUTHORIZED)
public class InvalidActionException extends Exception {
    public InvalidActionException(String message) {
        super(message);
    }
}
