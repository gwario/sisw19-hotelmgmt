package com.sisw19.hotelmgnt.service.exception;

import org.zalando.problem.AbstractThrowableProblem;

public class ValidationException extends AbstractThrowableProblem {
    private String defaultMessage;
    private String entityName;
    private String errorKey;

    public ValidationException(String defaultMessage, String entityName, String errorKey) {
        this.defaultMessage = defaultMessage;
        this.entityName = entityName;
        this.errorKey = errorKey;
    }
}
