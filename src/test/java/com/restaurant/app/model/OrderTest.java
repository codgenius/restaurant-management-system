package com.restaurant.app.model;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class OrderTest {

    @Test
    public void orderShouldStoreAllFieldsCorrectly() {
        Dish dish1 = new Dish(1, "Pasta", 1200, 10, DishCategory.MEAT);
        Dish dish2 = new Dish(2, "Salad", 800, 5, DishCategory.STARTER);
        List<Dish> dishes = Arrays.asList(dish1, dish2);

        Order order = new Order(100, 5, dishes, 2000, "No onions");

        Assert.assertEquals(100L, order.getOrderId());
        Assert.assertEquals(5, order.getTableNumber());
        Assert.assertEquals(2, order.getDishes().size());
        Assert.assertEquals(2000L, order.getTotalSumCents());
        Assert.assertEquals("No onions", order.getSpecialComments());
        Assert.assertNotNull(order.getCreatedAt());
        Assert.assertEquals(OrderStatus.PLACED, order.getStatus());
    }

    @Test
    public void orderShouldStartWithPlacedStatus() {
        Dish dish = new Dish(1, "Pizza", 1500, 12, DishCategory.MEAT);
        Order order = new Order(1, 3, Arrays.asList(dish), 1500, "");

        Assert.assertEquals(OrderStatus.PLACED, order.getStatus());
    }

    @Test
    public void orderStatusShouldBeUpdatable() {
        Dish dish = new Dish(1, "Burger", 1000, 10, DishCategory.MEAT);
        Order order = new Order(1, 2, Arrays.asList(dish), 1000, "");

        order.setStatus(OrderStatus.READY);
        Assert.assertEquals(OrderStatus.READY, order.getStatus());

        order.setStatus(OrderStatus.SERVED);
        Assert.assertEquals(OrderStatus.SERVED, order.getStatus());

        order.setStatus(OrderStatus.BILLED);
        Assert.assertEquals(OrderStatus.BILLED, order.getStatus());
    }

    @Test
    public void orderDishListShouldBeImmutable() {
        Dish dish = new Dish(1, "Steak", 2500, 18, DishCategory.MEAT);
        Order order = new Order(1, 1, Arrays.asList(dish), 2500, "");

        List<Dish> dishes = order.getDishes();
        try {
            dishes.add(new Dish(2, "Soup", 800, 7, DishCategory.STARTER));
            Assert.fail("Should not be able to modify dish list");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
    }

    @Test
    public void orderShouldHandleEmptySpecialComments() {
        Dish dish = new Dish(1, "Fish", 2000, 20, DishCategory.FISH);
        Order order = new Order(1, 4, Arrays.asList(dish), 2000, "");

        Assert.assertEquals("", order.getSpecialComments());
    }

    @Test
    public void orderShouldSupportMultipleDishes() {
        Dish dish1 = new Dish(1, "Appetizer", 500, 5, DishCategory.STARTER);
        Dish dish2 = new Dish(2, "Main", 1500, 15, DishCategory.MEAT);
        Dish dish3 = new Dish(3, "Dessert", 700, 8, DishCategory.DESSERT);
        List<Dish> dishes = Arrays.asList(dish1, dish2, dish3);

        Order order = new Order(1, 6, dishes, 2700, "Full course");

        Assert.assertEquals(3, order.getDishes().size());
        Assert.assertEquals(2700L, order.getTotalSumCents());
    }
}
