package com.hotel.app.services;

import com.hotel.app.entities.Order;
import com.hotel.app.entities.OrderItem;
import com.hotel.app.entities.User;
import com.hotel.app.exceptions.BadRequestException;
import com.hotel.app.exceptions.UserNotFoundException;
import com.hotel.app.repositories.DrinkRepository;
import com.hotel.app.repositories.OrderRepository;
import com.hotel.app.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OrderService {
    private final OrderRepository  orderRepository;
    private final UserRepository userRepository;
    private final DrinkRepository  drinkRepository;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository, DrinkRepository drinkRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.drinkRepository = drinkRepository;
    }

    public void createOrder(Map<Long, Integer> orderItems, String username) {
        if(orderItems == null || orderItems.isEmpty()) {
            throw new BadRequestException("Cannot create an order with no items selected!");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Order order = new Order();

        for(Map.Entry<Long, Integer> entry : orderItems.entrySet()) {
            Long drinkId = entry.getKey();
            Integer quantity = entry.getValue();

            drinkRepository.findById(drinkId).ifPresent(drink -> {
                order.addDrink(drink, quantity);
            });
        }

        order.setServer(user);

        orderRepository.save(order);
    }
}
