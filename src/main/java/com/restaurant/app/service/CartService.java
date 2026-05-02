package com.restaurant.app.service;

import com.restaurant.app.model.Order;
import com.restaurant.app.model.OrderDraft;

import java.util.concurrent.atomic.AtomicLong;

public class CartService {
    private final AtomicLong orderIdGenerator = new AtomicLong(1);

    public Order createOrder(int tableNumber, OrderDraft draft) {
        Order order = new Order(
                orderIdGenerator.getAndIncrement(),
                tableNumber,
                draft.getDishesSnapshot(),
                draft.getTotalSumCents(),
                draft.getSpecialComments()
        );
        draft.clear();
        return order;
    }
}
