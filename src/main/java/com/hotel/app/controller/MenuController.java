package com.hotel.app.controller;

import com.hotel.app.entities.Drink;
import com.hotel.app.services.DrinkMenuService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/menu")
public class MenuController {
    private final DrinkMenuService drinkMenuService;

    public MenuController(DrinkMenuService drinkMenuService) {
        this.drinkMenuService = drinkMenuService;
    }

    @GetMapping("/drinks")
    @PreAuthorize("hasRole('ROLE_WAITER')")
    public String getMenuPage(Model model) {
        List<Drink> drinks = drinkMenuService.getAllDrinks();

        model.addAttribute("drinks", drinks);

        return "menu_page";
    }
}

