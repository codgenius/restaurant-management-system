package com.restaurant.app.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class Order {
    private final long orderId;
    private final int tableNumber;
    private final List<Dish> dishes;
    private final long totalSumCents;
    private final String specialComments;
    private final Instant createdAt;
    private final AtomicReference<OrderStatus> status = new AtomicReference<>(OrderStatus.PLACED);

    public Order(long orderId, int tableNumber, List<Dish> dishes, long totalSumCents, String specialComments) {
        this.orderId = orderId;
        this.tableNumber = tableNumber;
        this.dishes = Collections.unmodifiableList(new ArrayList<>(dishes));
        this.totalSumCents = totalSumCents;
        this.specialComments = specialComments;
        this.createdAt = Instant.now();
    }

    public long getOrderId() {
        return orderId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public List<Dish> getDishes() {
        return dishes;
    }

    public long getTotalSumCents() {
        return totalSumCents;
    }

    public String getSpecialComments() {
        return specialComments;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status.get();
    }

    public void setStatus(OrderStatus newStatus) {
        status.set(newStatus);
    }
}
