package com.crud.dishes_crud.domain.exception;

public class DishNotFoundException extends DomainException
{
    public DishNotFoundException(Long id) {
        super("Plato no encontrado con Identificador: " + id);
    }
}
