package com.crud.dishes_crud.domain.model;

import com.crud.dishes_crud.domain.exception.DomainException;

import java.math.BigDecimal;

public class Dish {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Long userId;


    public Dish(Long id, String name, String description,  BigDecimal price, Long userId) {
        this.id = id;
        this.name = validateName(name);
        this.description = validateDescription(description);
        this.price = validatePrice(price);
        this.userId = validateUserId(userId);
    }

    public Long getId() { return id;}
    public String getName() { return name;}
    public String getDescription() { return description;}
    public BigDecimal getPrice() { return price;}
    public Long getUserId() { return userId;}

    public void setId(Long id) { this.id = id;}

    public void updateWith(Dish incoming) {
        this.name = validateName(incoming.getName());
        this.description = validateDescription(incoming.getDescription());
        this.price = validatePrice(incoming.getPrice());
        this.userId = validateUserId(incoming.getUserId());
    }

    private String validateName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new DomainException("El nombre es obligatorio.");
        if (name.length() < 2 || name.length() > 100)
            throw new DomainException("El nombre debe tener entre 2 y 100 caracteres.");
        return name;
    }

    private String validateDescription(String description) {
        if (description != null && description.trim().isEmpty())
            throw new DomainException("La descripción no puede estar vacía.");
        return description;
    }

    private BigDecimal validatePrice(BigDecimal price) {
        if (price == null)
            throw new DomainException("El precio no puede ser nulo.");
        if (price.compareTo(BigDecimal.ZERO) <= 0)
            throw new DomainException("El precio debe ser un valor positivo.");
        return price;
    }
    private Long validateUserId(Long userId) {
        if (userId == null)
            throw new DomainException("El ID de usuario es obligatorio para asociar el plato.");
        return userId;
    }

}
