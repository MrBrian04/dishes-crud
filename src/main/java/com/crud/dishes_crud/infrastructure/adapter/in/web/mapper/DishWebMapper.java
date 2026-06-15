package com.crud.dishes_crud.infrastructure.adapter.in.web.mapper;

import com.crud.dishes_crud.domain.model.Dish;
import com.crud.dishes_crud.infrastructure.adapter.in.web.dto.DishRequest;
import com.crud.dishes_crud.infrastructure.adapter.in.web.dto.DishResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DishWebMapper {

    @Mapping(target = "id", ignore = true)
    Dish toDomain(DishRequest request);

    DishResponse toResponse(Dish dish);
}
