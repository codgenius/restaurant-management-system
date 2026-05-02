package com.restaurant.app.service;

import com.restaurant.app.model.Dish;
import com.restaurant.app.model.OrderDraft;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class TableCartService {
    private static class CartState {
        private final ReentrantLock lock = new ReentrantLock();
        private final List<Dish> dishes = new ArrayList<>();
        private String specialComments = "";
    }

    private final ConcurrentHashMap<Integer, CartState> carts = new ConcurrentHashMap<>();

    private CartState state(int tableNumber) {
        return carts.computeIfAbsent(tableNumber, ignored -> new CartState());
    }

    public void addDish(int tableNumber, Dish dish) {
        CartState cartState = state(tableNumber);
        cartState.lock.lock();
        try {
            cartState.dishes.add(dish);
        } finally {
            cartState.lock.unlock();
        }
    }

    public boolean removeDishAt(int tableNumber, int index) {
        CartState cartState = state(tableNumber);
        cartState.lock.lock();
        try {
            if (index < 0 || index >= cartState.dishes.size()) {
                return false;
            }
            cartState.dishes.remove(index);
            return true;
        } finally {
            cartState.lock.unlock();
        }
    }

    public void updateComments(int tableNumber, String comments) {
        CartState cartState = state(tableNumber);
        cartState.lock.lock();
        try {
            cartState.specialComments = comments == null ? "" : comments;
        } finally {
            cartState.lock.unlock();
        }
    }

    public TableCartSnapshot getSnapshot(int tableNumber) {
        CartState cartState = state(tableNumber);
        cartState.lock.lock();
        try {
            List<Dish> copy = new ArrayList<>(cartState.dishes);
            long total = 0;
            for (Dish dish : copy) {
                total += dish.getPriceCents();
            }
            return new TableCartSnapshot(tableNumber, copy, cartState.specialComments, total);
        } finally {
            cartState.lock.unlock();
        }
    }

    public int getItemsCount(int tableNumber) {
        CartState cartState = state(tableNumber);
        cartState.lock.lock();
        try {
            return cartState.dishes.size();
        } finally {
            cartState.lock.unlock();
        }
    }

    public OrderDraft checkoutDraft(int tableNumber) {
        CartState cartState = state(tableNumber);
        cartState.lock.lock();
        try {
            if (cartState.dishes.isEmpty()) {
                return null;
            }

            OrderDraft orderDraft = new OrderDraft();
            for (Dish dish : cartState.dishes) {
                orderDraft.addDish(dish);
            }
            orderDraft.setSpecialComments(cartState.specialComments);

            cartState.dishes.clear();
            cartState.specialComments = "";
            return orderDraft;
        } finally {
            cartState.lock.unlock();
        }
    }
}
