package com.crud.dishes_crud.infrastructure.adapter.out.persistence.mapper;

import com.crud.dishes_crud.domain.model.Dish;
import com.crud.dishes_crud.infrastructure.adapter.out.persistence.entity.DishEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DishPersistenceMapper {
    DishEntity toEntity(Dish dish);
    Dish toDomain(DishEntity entity);
}
