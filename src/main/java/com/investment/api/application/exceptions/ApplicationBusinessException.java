package com.investment.api.application.exceptions;

import com.investment.api.domain.exception.BusinessException;

public class ApplicationBusinessException extends BusinessException {
    public ApplicationBusinessException(String message) {
        super(message);
    }
}
