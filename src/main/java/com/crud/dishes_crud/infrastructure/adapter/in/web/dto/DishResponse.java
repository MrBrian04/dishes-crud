package com.crud.dishes_crud.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;

public class DishResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Long userId;

    public DishResponse() {}

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Long getUserId() { return userId; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setUserId(Long userId) { this.userId = userId; }
}
