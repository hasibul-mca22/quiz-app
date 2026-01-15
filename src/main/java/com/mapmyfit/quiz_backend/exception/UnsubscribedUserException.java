package com.mapmyfit.quiz_backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class UnsubscribedUserException extends RuntimeException{
    private final HttpStatus status = HttpStatus.FORBIDDEN;

    public UnsubscribedUserException() {
        super("User is not subscribed to the service.");
    }
}
