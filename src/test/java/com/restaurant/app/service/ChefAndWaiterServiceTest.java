package com.restaurant.app.service;

import com.restaurant.app.model.Dish;
import com.restaurant.app.model.DishCategory;
import com.restaurant.app.model.Order;
import com.restaurant.app.model.OrderDraft;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class ChefAndWaiterServiceTest {

    @Test
    public void chefServiceShouldShowTablesAndUpdateSpecificTableReady() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        ChefService chefService = new ChefService("192.168.1.20", boardService);

        boardService.addToTable(sampleOrder(1, 1, 700));
        boardService.addToTable(sampleOrder(2, 2, 900));

        List<ChefTableOrdersView> chefTables = chefService.showTablesWithOrders();
        Assert.assertEquals(2, chefTables.size());

        boolean updated = chefService.tableReady(2);
        Assert.assertTrue(updated);
        Assert.assertTrue(boardService.getTableStatus(2).isReady());
        Assert.assertEquals(0, boardService.getTableStatus(2).getPendingOrdersCount());
    }

    @Test
    public void waiterServiceShouldCompleteByTableOnlyWhenAllowed() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        WaiterService waiterService = new WaiterService("192.168.1.30", boardService);

        boardService.addToTable(sampleOrder(1, 3, 900));

        boolean firstAttempt = waiterService.orderComplete(3);
        Assert.assertFalse(firstAttempt);

        boardService.markTableReady(3);
        boolean secondAttempt = waiterService.orderComplete(3);
        Assert.assertTrue(secondAttempt);
        Assert.assertTrue(boardService.getTableStatus(3).isComplete());
    }

    private Order sampleOrder(long dishId, int tableNumber, long priceCents) {
        Dish dish = new Dish(dishId, "Dish-" + dishId, priceCents, 10, DishCategory.STARTER);
        OrderDraft draft = new OrderDraft();
        draft.addDish(dish);
        return new Order(dishId, tableNumber, draft.getDishesSnapshot(), draft.getTotalSumCents(), "");
    }
}
