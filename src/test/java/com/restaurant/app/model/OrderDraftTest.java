package com.restaurant.app.model;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class OrderDraftTest {

    @Test
    public void orderDraftShouldStartEmpty() {
        OrderDraft draft = new OrderDraft();

        Assert.assertEquals(0, draft.getDishesSnapshot().size());
        Assert.assertEquals(0L, draft.getTotalSumCents());
        Assert.assertEquals("", draft.getSpecialComments());
    }

    @Test
    public void orderDraftShouldAddDishesAndCalculateTotal() {
        OrderDraft draft = new OrderDraft();

        Dish dish1 = new Dish(1, "Soup", 900, 7, DishCategory.STARTER);
        Dish dish2 = new Dish(2, "Steak", 2500, 18, DishCategory.MEAT);

        draft.addDish(dish1);
        draft.addDish(dish2);

        Assert.assertEquals(2, draft.getDishesSnapshot().size());
        Assert.assertEquals(3400L, draft.getTotalSumCents());
    }

    @Test
    public void orderDraftShouldStoreSpecialComments() {
        OrderDraft draft = new OrderDraft();

        draft.setSpecialComments("No pepper please");
        Assert.assertEquals("No pepper please", draft.getSpecialComments());
    }

    @Test
    public void orderDraftShouldHandleNullComments() {
        OrderDraft draft = new OrderDraft();

        draft.setSpecialComments(null);
        Assert.assertEquals("", draft.getSpecialComments());
    }

    @Test
    public void orderDraftShouldClearAllData() {
        OrderDraft draft = new OrderDraft();

        draft.addDish(new Dish(1, "Pasta", 1200, 10, DishCategory.MEAT));
        draft.addDish(new Dish(2, "Salad", 800, 5, DishCategory.STARTER));
        draft.setSpecialComments("Extra sauce");

        draft.clear();

        Assert.assertEquals(0, draft.getDishesSnapshot().size());
        Assert.assertEquals(0L, draft.getTotalSumCents());
        Assert.assertEquals("", draft.getSpecialComments());
    }

    @Test
    public void orderDraftShouldReturnImmutableSnapshot() {
        OrderDraft draft = new OrderDraft();
        draft.addDish(new Dish(1, "Pizza", 1500, 12, DishCategory.MEAT));

        List<Dish> snapshot = draft.getDishesSnapshot();

        try {
            snapshot.add(new Dish(2, "Burger", 1000, 10, DishCategory.MEAT));
            Assert.fail("Should not be able to modify snapshot");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
    }

    @Test
    public void orderDraftShouldAllowMultipleDishesOfSameType() {
        OrderDraft draft = new OrderDraft();

        Dish steak = new Dish(1, "Steak", 2500, 18, DishCategory.MEAT);
        draft.addDish(steak);
        draft.addDish(steak);
        draft.addDish(steak);

        Assert.assertEquals(3, draft.getDishesSnapshot().size());
        Assert.assertEquals(7500L, draft.getTotalSumCents());
    }

    @Test
    public void orderDraftShouldHandleZeroPriceDishes() {
        OrderDraft draft = new OrderDraft();

        draft.addDish(new Dish(1, "Water", 0, 0, DishCategory.STARTER));
        draft.addDish(new Dish(2, "Bread", 0, 1, DishCategory.STARTER));

        Assert.assertEquals(2, draft.getDishesSnapshot().size());
        Assert.assertEquals(0L, draft.getTotalSumCents());
    }
}
