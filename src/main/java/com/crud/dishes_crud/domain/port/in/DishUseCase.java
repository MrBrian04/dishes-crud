package com.crud.dishes_crud.domain.port.in;

import com.crud.dishes_crud.domain.model.Dish;

import java.util.List;

public interface DishUseCase {

    Dish register(Dish dish);

    List<Dish> findAll();

    Dish findById(Long id);

    void update(Long id, Dish dish);

    void delete(Long id);
}
