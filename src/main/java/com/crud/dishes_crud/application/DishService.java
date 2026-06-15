package com.crud.dishes_crud.application;

import com.crud.dishes_crud.domain.exception.DishNotFoundException;
import com.crud.dishes_crud.domain.exception.UserNotFoundInExternalServiceException;
import com.crud.dishes_crud.domain.model.Dish;
import com.crud.dishes_crud.domain.port.in.DishUseCase;
import com.crud.dishes_crud.domain.port.out.DishRepository;
import com.crud.dishes_crud.domain.port.out.UserExternalPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DishService implements DishUseCase {

    private final DishRepository dishRepository;
    private final UserExternalPort userExternalPort;

    @Transactional
    @Override
    public Dish register(Dish dish) {
        if (!userExternalPort.existsById(dish.getUserId())) {
            throw new UserNotFoundInExternalServiceException(dish.getUserId());
        }
        return dishRepository.save(dish);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Dish> findAll() {
        return dishRepository.findAll();
    }

    @Transactional(readOnly = true)
    @Override
    public Dish findById(Long id) {
        return dishRepository.findById(id)
                .orElseThrow(() -> new DishNotFoundException(id));
    }

    @Transactional
    @Override
    public void update(Long id, Dish dish) {
        Dish existingDish = findById(id);

        if (!existingDish.getUserId().equals(dish.getUserId())) {
            if (!userExternalPort.existsById(dish.getUserId())) {
                throw new UserNotFoundInExternalServiceException(dish.getUserId());
            }
        }

        existingDish.updateWith(dish);
        dishRepository.save(existingDish);
    }

    @Transactional
    @Override
    public void delete(Long id) {
        if (!dishRepository.existsById(id)) {
            throw new DishNotFoundException(id);
        }
        dishRepository.deleteById(id);
    }
}
