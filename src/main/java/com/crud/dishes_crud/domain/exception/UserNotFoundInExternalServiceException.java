package com.crud.dishes_crud.domain.exception;

public class UserNotFoundInExternalServiceException extends DomainException {
    public UserNotFoundInExternalServiceException(Long userId) {
        super("Usuario no existe");
    }
}
