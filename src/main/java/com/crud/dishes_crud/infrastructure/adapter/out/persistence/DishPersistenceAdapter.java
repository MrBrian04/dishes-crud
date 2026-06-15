package com.crud.dishes_crud.infrastructure.adapter.out.persistence;

import com.crud.dishes_crud.domain.model.Dish;
import com.crud.dishes_crud.domain.port.out.DishRepository;
import com.crud.dishes_crud.infrastructure.adapter.out.persistence.mapper.DishPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DishPersistenceAdapter implements DishRepository {

    private final DishJpaRepository jpaRepository;
    private final DishPersistenceMapper persistenceMapper;

    @Override
    public Dish save(Dish dish) {
        return persistenceMapper.toDomain(
                jpaRepository.save(persistenceMapper.toEntity(dish)));
    }

    @Override
    public List<Dish> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(persistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Dish> findById(Long id) {
        return jpaRepository.findById(id).map(persistenceMapper::toDomain);
    }

    @Override
    public Optional<Dish> findByName(String name) {
        return Optional.empty();
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
