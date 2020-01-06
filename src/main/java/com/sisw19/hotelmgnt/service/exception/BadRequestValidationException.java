package com.sisw19.hotelmgnt.service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestValidationException extends RuntimeException {
    private String defaultMessage;
    private String entityName;
    private String errorKey;

    public BadRequestValidationException(String defaultMessage, String entityName, String errorKey) {
        this.defaultMessage = defaultMessage;
        this.entityName = entityName;
        this.errorKey = errorKey;
    }
}
