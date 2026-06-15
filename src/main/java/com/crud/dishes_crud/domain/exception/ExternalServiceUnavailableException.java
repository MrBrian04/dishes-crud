package com.crud.dishes_crud.domain.exception;

public class ExternalServiceUnavailableException extends DomainException {
    public ExternalServiceUnavailableException(Throwable cause) {
        super("Servicio indisponible.");
        initCause(cause);
    }
}
