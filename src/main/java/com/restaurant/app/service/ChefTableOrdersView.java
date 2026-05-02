package com.restaurant.app.service;

import com.restaurant.app.model.Order;

import java.util.Collections;
import java.util.List;

public class ChefTableOrdersView {
    private final int tableNumber;
    private final boolean ready;
    private final List<Order> pendingOrders;

    public ChefTableOrdersView(int tableNumber, boolean ready, List<Order> pendingOrders) {
        this.tableNumber = tableNumber;
        this.ready = ready;
        this.pendingOrders = Collections.unmodifiableList(pendingOrders);
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public boolean isReady() {
        return ready;
    }

    public List<Order> getPendingOrders() {
        return pendingOrders;
    }
}
