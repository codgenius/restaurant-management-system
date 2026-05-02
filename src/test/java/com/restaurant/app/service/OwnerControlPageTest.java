package com.restaurant.app.service;

import com.restaurant.app.model.Dish;
import com.restaurant.app.model.DishCategory;
import com.restaurant.app.model.Order;
import com.restaurant.app.model.OrderDraft;
import com.restaurant.app.model.UserMenuView;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class OwnerControlPageTest {

    @Test
    public void ownerShouldRegisterMenuViewsAndDistributeDishes() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        OwnerControlPage ownerControlPage = new OwnerControlPage("192.168.1.10", boardService);

        UserMenuView table1View = new UserMenuView("192.168.1.101");
        UserMenuView table2View = new UserMenuView("192.168.1.102");

        ownerControlPage.registerMenuView(table1View);
        ownerControlPage.registerMenuView(table2View);

        Dish steak = new Dish(1, "Steak", 2500, 18, DishCategory.MEAT);
        Dish soup = new Dish(2, "Soup", 900, 7, DishCategory.STARTER);

        ownerControlPage.addDishToUsersMenu(steak);
        ownerControlPage.addDishToUsersMenu(soup);

        List<Dish> table1Meat = table1View.getDishesForCategory(DishCategory.MEAT);
        List<Dish> table2Starters = table2View.getDishesForCategory(DishCategory.STARTER);

        Assert.assertEquals(1, table1Meat.size());
        Assert.assertEquals("Steak", table1Meat.get(0).getName());
        Assert.assertEquals(1, table2Starters.size());
        Assert.assertEquals("Soup", table2Starters.get(0).getName());
    }

    @Test
    public void ownerShouldAddOrdersAndViewTableMenu() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        OwnerControlPage ownerControlPage = new OwnerControlPage("192.168.1.10", boardService);

        OrderDraft draft = new OrderDraft();
        draft.addDish(new Dish(1, "Pasta", 1200, 10, DishCategory.MEAT));
        Order order = new Order(1, 5, draft.getDishesSnapshot(), draft.getTotalSumCents(), "");

        ownerControlPage.addOrder(order);

        List<Order> tableOrders = ownerControlPage.ordersMenu(5);
        Assert.assertEquals(1, tableOrders.size());
        Assert.assertEquals(1200L, tableOrders.get(0).getTotalSumCents());
    }

    @Test
    public void ownerShouldTrackCashFlow() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        OwnerControlPage ownerControlPage = new OwnerControlPage("192.168.1.10", boardService);

        OrderDraft draft1 = new OrderDraft();
        draft1.addDish(new Dish(1, "Burger", 1500, 12, DishCategory.MEAT));
        Order order1 = new Order(1, 3, draft1.getDishesSnapshot(), draft1.getTotalSumCents(), "");

        OrderDraft draft2 = new OrderDraft();
        draft2.addDish(new Dish(2, "Salad", 800, 5, DishCategory.STARTER));
        Order order2 = new Order(2, 3, draft2.getDishesSnapshot(), draft2.getTotalSumCents(), "");

        ownerControlPage.addOrder(order1);
        ownerControlPage.addOrder(order2);

        // Bills must be served to add to total cash flow
        long billAmount = ownerControlPage.serveTheBill(3);
        Assert.assertEquals(2300L, billAmount);
        Assert.assertEquals(2300L, ownerControlPage.cashFlowCents());
    }

    @Test
    public void ownerShouldServeBillAndGetTableTotal() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        OwnerControlPage ownerControlPage = new OwnerControlPage("192.168.1.10", boardService);

        OrderDraft draft = new OrderDraft();
        draft.addDish(new Dish(1, "Pizza", 1800, 15, DishCategory.MEAT));
        draft.addDish(new Dish(2, "Tiramisu", 600, 5, DishCategory.DESSERT));
        Order order = new Order(1, 7, draft.getDishesSnapshot(), draft.getTotalSumCents(), "");

        ownerControlPage.addOrder(order);

        long billAmount = ownerControlPage.serveTheBill(7);
        Assert.assertEquals(2400L, billAmount);
    }

    @Test
    public void ownerShouldViewAllTablesStatus() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        OwnerControlPage ownerControlPage = new OwnerControlPage("192.168.1.10", boardService);

        OrderDraft draft1 = new OrderDraft();
        draft1.addDish(new Dish(1, "Fish", 2000, 20, DishCategory.FISH));
        Order order1 = new Order(1, 2, draft1.getDishesSnapshot(), draft1.getTotalSumCents(), "");

        OrderDraft draft2 = new OrderDraft();
        draft2.addDish(new Dish(2, "Chicken", 1500, 15, DishCategory.MEAT));
        Order order2 = new Order(2, 4, draft2.getDishesSnapshot(), draft2.getTotalSumCents(), "");

        ownerControlPage.addOrder(order1);
        ownerControlPage.addOrder(order2);

        List<TableStatus> tablesStatus = ownerControlPage.tablesMenu();
        Assert.assertEquals(2, tablesStatus.size());
    }

    @Test
    public void ownerControlPageShouldStoredCorrectIp() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        OwnerControlPage ownerControlPage = new OwnerControlPage("192.168.1.10", boardService);

        Assert.assertEquals("192.168.1.10", ownerControlPage.getOwnerIp());
    }
}
