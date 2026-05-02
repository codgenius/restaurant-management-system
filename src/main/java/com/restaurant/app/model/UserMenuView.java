package com.restaurant.app.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UserMenuView {
    private final String viewIp;
    private final List<List<Dish>> dishesByCategory;

    public UserMenuView(String viewIp) {
        this.viewIp = viewIp;
        this.dishesByCategory = new ArrayList<>(DishCategory.values().length);
        for (int i = 0; i < DishCategory.values().length; i++) {
            dishesByCategory.add(new ArrayList<>());
        }
    }

    public String getViewIp() {
        return viewIp;
    }

    public void addDishToMenu(Dish dish) {
        dishesByCategory.get(dish.getCategory().ordinal()).add(dish);
    }

    public List<Dish> getDishesForCategory(DishCategory category) {
        return Collections.unmodifiableList(dishesByCategory.get(category.ordinal()));
    }

    public void addToOrderDraft(OrderDraft draft, Dish dish) {
        draft.addDish(dish);
    }
}
