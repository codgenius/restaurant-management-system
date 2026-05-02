package com.restaurant.app.service;

import com.restaurant.app.model.Dish;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TableCartSnapshot {
    private final int tableNumber;
    private final List<Dish> dishes;
    private final String specialComments;
    private final long totalCents;

    public TableCartSnapshot(int tableNumber, List<Dish> dishes, String specialComments, long totalCents) {
        this.tableNumber = tableNumber;
        this.dishes = Collections.unmodifiableList(new ArrayList<>(dishes));
        this.specialComments = specialComments == null ? "" : specialComments;
        this.totalCents = totalCents;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public List<Dish> getDishes() {
        return dishes;
    }

    public String getSpecialComments() {
        return specialComments;
    }

    public long getTotalCents() {
        return totalCents;
    }
}
