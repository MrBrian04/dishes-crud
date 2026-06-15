package com.crud.dishes_crud.infrastructure.adapter.out.persistence;

import com.crud.dishes_crud.infrastructure.adapter.out.persistence.entity.DishEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DishJpaRepository extends JpaRepository<DishEntity, Long> {
}
