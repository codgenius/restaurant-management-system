package com.restaurant.app.model;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class UserMenuViewTest {

    @Test
    public void userMenuViewShouldStoreCorrectIp() {
        UserMenuView menuView = new UserMenuView("192.168.1.101");

        Assert.assertEquals("192.168.1.101", menuView.getViewIp());
    }

    @Test
    public void userMenuViewShouldStartWithEmptyMenu() {
        UserMenuView menuView = new UserMenuView("192.168.1.101");

        Assert.assertEquals(0, menuView.getDishesForCategory(DishCategory.STARTER).size());
        Assert.assertEquals(0, menuView.getDishesForCategory(DishCategory.MEAT).size());
        Assert.assertEquals(0, menuView.getDishesForCategory(DishCategory.FISH).size());
        Assert.assertEquals(0, menuView.getDishesForCategory(DishCategory.DESSERT).size());
    }

    @Test
    public void userMenuViewShouldAddDishToCorrectCategory() {
        UserMenuView menuView = new UserMenuView("192.168.1.101");

        Dish steak = new Dish(1, "Steak", 2500, 18, DishCategory.MEAT);
        Dish soup = new Dish(2, "Soup", 900, 7, DishCategory.STARTER);
        Dish salmon = new Dish(3, "Salmon", 2000, 20, DishCategory.FISH);

        menuView.addDishToMenu(steak);
        menuView.addDishToMenu(soup);
        menuView.addDishToMenu(salmon);

        List<Dish> meatDishes = menuView.getDishesForCategory(DishCategory.MEAT);
        List<Dish> starterDishes = menuView.getDishesForCategory(DishCategory.STARTER);
        List<Dish> fishDishes = menuView.getDishesForCategory(DishCategory.FISH);

        Assert.assertEquals(1, meatDishes.size());
        Assert.assertEquals("Steak", meatDishes.get(0).getName());
        Assert.assertEquals(1, starterDishes.size());
        Assert.assertEquals("Soup", starterDishes.get(0).getName());
        Assert.assertEquals(1, fishDishes.size());
        Assert.assertEquals("Salmon", fishDishes.get(0).getName());
    }

    @Test
    public void userMenuViewShouldAddMultipleDishesToSameCategory() {
        UserMenuView menuView = new UserMenuView("192.168.1.102");

        Dish steak = new Dish(1, "Steak", 2500, 18, DishCategory.MEAT);
        Dish chicken = new Dish(2, "Chicken", 1500, 15, DishCategory.MEAT);
        Dish pork = new Dish(3, "Pork", 1800, 16, DishCategory.MEAT);

        menuView.addDishToMenu(steak);
        menuView.addDishToMenu(chicken);
        menuView.addDishToMenu(pork);

        List<Dish> meatDishes = menuView.getDishesForCategory(DishCategory.MEAT);
        Assert.assertEquals(3, meatDishes.size());
    }

    @Test
    public void userMenuViewShouldAddDishToOrderDraft() {
        UserMenuView menuView = new UserMenuView("192.168.1.101");
        OrderDraft draft = new OrderDraft();

        Dish dish = new Dish(1, "Pizza", 1500, 12, DishCategory.MEAT);
        menuView.addToOrderDraft(draft, dish);

        Assert.assertEquals(1, draft.getDishesSnapshot().size());
        Assert.assertEquals(1500L, draft.getTotalSumCents());
    }

    @Test
    public void userMenuViewCategoryListShouldBeImmutable() {
        UserMenuView menuView = new UserMenuView("192.168.1.101");
        menuView.addDishToMenu(new Dish(1, "Soup", 800, 7, DishCategory.STARTER));

        List<Dish> starters = menuView.getDishesForCategory(DishCategory.STARTER);

        try {
            starters.add(new Dish(2, "Salad", 600, 5, DishCategory.STARTER));
            Assert.fail("Should not be able to modify category list");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
    }
}
