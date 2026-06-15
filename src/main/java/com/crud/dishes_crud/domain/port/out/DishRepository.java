package com.crud.dishes_crud.domain.port.out;

import com.crud.dishes_crud.domain.model.Dish;

import java.util.List;
import java.util.Optional;

public interface DishRepository {

    Dish save(Dish dish);

    List<Dish> findAll();

    Optional<Dish> findById(Long id);

    Optional<Dish> findByName(String name);

    boolean existsById(Long id);

    void deleteById(Long id);
}
