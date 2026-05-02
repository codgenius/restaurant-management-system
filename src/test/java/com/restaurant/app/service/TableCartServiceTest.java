package com.restaurant.app.service;

import com.restaurant.app.model.Dish;
import com.restaurant.app.model.DishCategory;
import com.restaurant.app.model.OrderDraft;
import org.junit.Assert;
import org.junit.Test;

public class TableCartServiceTest {

    @Test
    public void addAndSnapshotShouldReflectItemsAndTotal() {
        TableCartService cartService = new TableCartService();
        cartService.addDish(1, dish(1, 1000));
        cartService.addDish(1, dish(2, 600));

        TableCartSnapshot snapshot = cartService.getSnapshot(1);

        Assert.assertEquals(2, snapshot.getDishes().size());
        Assert.assertEquals(1600L, snapshot.getTotalCents());
    }

    @Test
    public void removeDishShouldUpdateCart() {
        TableCartService cartService = new TableCartService();
        cartService.addDish(2, dish(1, 500));
        cartService.addDish(2, dish(2, 700));

        boolean removed = cartService.removeDishAt(2, 0);

        Assert.assertTrue(removed);
        TableCartSnapshot snapshot = cartService.getSnapshot(2);
        Assert.assertEquals(1, snapshot.getDishes().size());
        Assert.assertEquals(700L, snapshot.getTotalCents());
    }

    @Test
    public void updateCommentsShouldPersistInSnapshot() {
        TableCartService cartService = new TableCartService();
        cartService.addDish(3, dish(3, 900));
        cartService.updateComments(3, "no onions");

        TableCartSnapshot snapshot = cartService.getSnapshot(3);

        Assert.assertEquals("no onions", snapshot.getSpecialComments());
    }

    @Test
    public void checkoutShouldReturnDraftAndClearCart() {
        TableCartService cartService = new TableCartService();
        cartService.addDish(4, dish(1, 400));
        cartService.addDish(4, dish(2, 600));
        cartService.updateComments(4, "extra spicy");

        OrderDraft draft = cartService.checkoutDraft(4);

        Assert.assertNotNull(draft);
        Assert.assertEquals(2, draft.getDishesSnapshot().size());
        Assert.assertEquals(1000L, draft.getTotalSumCents());
        Assert.assertEquals("extra spicy", draft.getSpecialComments());
        Assert.assertEquals(0, cartService.getItemsCount(4));
        Assert.assertEquals("", cartService.getSnapshot(4).getSpecialComments());
    }

    @Test
    public void checkoutEmptyCartShouldReturnNull() {
        TableCartService cartService = new TableCartService();

        OrderDraft draft = cartService.checkoutDraft(5);

        Assert.assertNull(draft);
    }

    private Dish dish(long id, long price) {
        return new Dish(id, "Dish-" + id, price, 10, DishCategory.STARTER);
    }
}
