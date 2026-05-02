package com.restaurant.app.service;

import com.restaurant.app.model.Dish;
import com.restaurant.app.model.DishCategory;
import com.restaurant.app.model.Order;
import com.restaurant.app.model.OrderDraft;
import org.junit.Assert;
import org.junit.Test;

public class CartOrderFlowTest {

    @Test
    public void orderShouldReachOwnerBoardOnlyAfterCheckoutAndCreateOrder() {
        TableCartService tableCartService = new TableCartService();
        CartService cartService = new CartService();
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();

        int table = 12;
        tableCartService.addDish(table, new Dish(1, "Soup", 800, 7, DishCategory.STARTER));
        tableCartService.addDish(table, new Dish(2, "Steak", 2500, 18, DishCategory.MEAT));

        Assert.assertEquals(0, boardService.showOwnerOrders(table).size());

        OrderDraft draft = tableCartService.checkoutDraft(table);
        Order order = cartService.createOrder(table, draft);
        boardService.addToTable(order);

        Assert.assertEquals(1, boardService.showOwnerOrders(table).size());
        Assert.assertEquals(3300L, boardService.getTableCashFlowCents(table));
    }
}
