package com.restaurant.app.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class OrderDraft {
    private final List<Dish> dishes = new ArrayList<>();
    private final AtomicLong totalSumCents = new AtomicLong(0);
    private volatile String specialComments = "";

    public void addDish(Dish dish) {
        dishes.add(dish);
        totalSumCents.addAndGet(dish.getPriceCents());
    }

    public List<Dish> getDishesSnapshot() {
        return Collections.unmodifiableList(new ArrayList<>(dishes));
    }

    public long getTotalSumCents() {
        return totalSumCents.get();
    }

    public String getSpecialComments() {
        return specialComments;
    }

    public void setSpecialComments(String specialComments) {
        this.specialComments = specialComments == null ? "" : specialComments;
    }

    public void clear() {
        dishes.clear();
        totalSumCents.set(0);
        specialComments = "";
    }
}
