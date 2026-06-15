package com.crud.dishes_crud.infrastructure.adapter.in.web;

import com.crud.dishes_crud.domain.model.Dish;
import com.crud.dishes_crud.domain.port.in.DishUseCase;
import com.crud.dishes_crud.infrastructure.adapter.in.web.dto.DishRequest;
import com.crud.dishes_crud.infrastructure.adapter.in.web.dto.DishResponse;
import com.crud.dishes_crud.infrastructure.adapter.in.web.mapper.DishWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dishes")
@RequiredArgsConstructor
public class DishController {

    private final DishUseCase dishUseCase;
    private final DishWebMapper dishWebMapper;

    @GetMapping
    public ResponseEntity<List<DishResponse>> findAll() {
        List<Dish> dishes = dishUseCase.findAll();
        return ResponseEntity.ok(dishes.stream()
                .map(dishWebMapper::toResponse)
                .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DishResponse> findById(@PathVariable Long id) {
        Dish dish = dishUseCase.findById(id);
        return ResponseEntity.ok(dishWebMapper.toResponse(dish));
    }

    @PostMapping
    public ResponseEntity<DishResponse> create(@Valid @RequestBody DishRequest request) {
        Dish dish = dishUseCase.register(dishWebMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dishWebMapper.toResponse(dish));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DishResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody DishRequest request) {
        dishUseCase.update(id, dishWebMapper.toDomain(request));
        Dish updated = dishUseCase.findById(id);
        return ResponseEntity.ok(dishWebMapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dishUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }
}
