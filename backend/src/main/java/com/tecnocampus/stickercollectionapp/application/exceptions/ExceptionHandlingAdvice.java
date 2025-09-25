package com.tecnocampus.stickercollectionapp.application.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;

@ControllerAdvice
public class ExceptionHandlingAdvice {

    @ResponseBody
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(code = HttpStatus.NOT_FOUND)
    String objectNotFoundHandler(Exception ex) {
        return ex.getMessage();
    }

    @ResponseBody
    @ExceptionHandler({org.springframework.transaction.TransactionSystemException.class,
            org.springframework.dao.InvalidDataAccessApiUsageException.class})
    @ResponseStatus(code = HttpStatus.NOT_ACCEPTABLE)
    String invalidParametersHandler(Exception ex) {
        return ex.getMessage();
    }

    @ExceptionHandler({InvalidParamsException.class})
    @ResponseBody
    @ResponseStatus(code = HttpStatus.NOT_ACCEPTABLE)
    String objectAlreadyExists(Exception exception) {
        return exception.getMessage();
    }

    @ExceptionHandler({CompletedCollectionException.class})
    @ResponseBody
    @ResponseStatus(code = HttpStatus.CREATED)
    String completedCollectionHandler(Exception ex) {return ex.getMessage();}

    @ExceptionHandler({InvalidActionException.class, UserRegistrationdException.class})
    @ResponseBody
    @ResponseStatus(code = HttpStatus.FORBIDDEN)
    String invalidActionHandler(Exception ex) {return ex.getMessage();}

    @ExceptionHandler(InsufficientBalanceException.class)
    @ResponseBody
    @ResponseStatus(code = HttpStatus.PAYMENT_REQUIRED)
    String insufficientBalanceHandler(Exception ex) {return ex.getMessage();}

    @ExceptionHandler({MethodArgumentNotValidException.class})
    @ResponseBody
    @ResponseStatus(HttpStatus.NOT_ACCEPTABLE)
    public String handleValidationExceptions(MethodArgumentNotValidException ex) {
        return ex.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("Validation failed.");
    }

    @ExceptionHandler({HttpMessageNotReadableException.class})
    @ResponseBody
    @ResponseStatus(HttpStatus.NOT_ACCEPTABLE)
    public String handleValidationExceptions(HttpMessageNotReadableException ex) {
        return ex.getLocalizedMessage();
    }

}

