package com.hotel.app.services;

import com.hotel.app.entities.Drink;
import com.hotel.app.repositories.DrinkRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DrinkMenuService {
    private final DrinkRepository drinkRepository;

    public DrinkMenuService(DrinkRepository drinkRepository) {
        this.drinkRepository = drinkRepository;
    }

    public List<Drink> getAllDrinks() {
        return drinkRepository.findAll();
    }
}
