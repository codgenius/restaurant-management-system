package com.restaurant.app.model;

import org.junit.Assert;
import org.junit.Test;

public class DishTest {

    @Test
    public void dishShouldStoreAllFieldsCorrectly() {
        Dish dish = new Dish(1, "Steak", 2500, 18, DishCategory.MEAT);

        Assert.assertEquals(1L, dish.getId());
        Assert.assertEquals("Steak", dish.getName());
        Assert.assertEquals(2500L, dish.getPriceCents());
        Assert.assertEquals(18, dish.getPreparationTimeMinutes());
        Assert.assertEquals(DishCategory.MEAT, dish.getCategory());
    }

    @Test
    public void dishShouldSupportDifferentCategories() {
        Dish starter = new Dish(1, "Soup", 800, 7, DishCategory.STARTER);
        Dish meat = new Dish(2, "Chicken", 1500, 15, DishCategory.MEAT);
        Dish fish = new Dish(3, "Salmon", 2000, 20, DishCategory.FISH);
        Dish dessert = new Dish(4, "Tiramisu", 600, 5, DishCategory.DESSERT);

        Assert.assertEquals(DishCategory.STARTER, starter.getCategory());
        Assert.assertEquals(DishCategory.MEAT, meat.getCategory());
        Assert.assertEquals(DishCategory.FISH, fish.getCategory());
        Assert.assertEquals(DishCategory.DESSERT, dessert.getCategory());
    }

    @Test
    public void dishShouldHandleZeroPriceAndTime() {
        Dish freeDish = new Dish(1, "Water", 0, 0, DishCategory.STARTER);

        Assert.assertEquals(0L, freeDish.getPriceCents());
        Assert.assertEquals(0, freeDish.getPreparationTimeMinutes());
    }

    @Test
    public void dishShouldHandleLargePrices() {
        Dish expensiveDish = new Dish(1, "Luxury Caviar", 1000000, 30, DishCategory.FISH);

        Assert.assertEquals(1000000L, expensiveDish.getPriceCents());
    }
}
