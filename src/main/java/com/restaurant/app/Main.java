package com.restaurant.app;

import com.restaurant.app.model.Dish;
import com.restaurant.app.model.DishCategory;
import com.restaurant.app.model.Order;
import com.restaurant.app.model.OrderDraft;
import com.restaurant.app.model.UserMenuView;
import com.restaurant.app.service.CartService;
import com.restaurant.app.service.ChefTableOrdersView;
import com.restaurant.app.service.ChefService;
import com.restaurant.app.service.OwnerControlPage;
import com.restaurant.app.service.OwnerOrderBoardService;
import com.restaurant.app.service.TableStatus;
import com.restaurant.app.service.WaiterService;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        OwnerControlPage ownerControlPage = new OwnerControlPage("192.168.1.10", boardService);
        CartService cartService = new CartService();
        ChefService chefService = new ChefService("192.168.1.20", boardService);
        WaiterService waiterService = new WaiterService("192.168.1.30", boardService);

        UserMenuView table1View = new UserMenuView("192.168.1.101");
        UserMenuView table2View = new UserMenuView("192.168.1.102");
        ownerControlPage.registerMenuView(table1View);
        ownerControlPage.registerMenuView(table2View);

        Dish steak = new Dish(1, "Steak", 2500, 18, DishCategory.MEAT);
        Dish soup = new Dish(2, "Soup", 900, 7, DishCategory.STARTER);
        ownerControlPage.addDishToUsersMenu(steak);
        ownerControlPage.addDishToUsersMenu(soup);

        OrderDraft draft = new OrderDraft();
        table1View.addToOrderDraft(draft, soup);
        table1View.addToOrderDraft(draft, steak);
        draft.setSpecialComments("No pepper");

        Order order = cartService.createOrder(1, draft);
        ownerControlPage.addOrder(order);

        List<ChefTableOrdersView> chefPage = chefService.showTablesWithOrders();
        for (ChefTableOrdersView tableView : chefPage) {
            System.out.println("Chef page -> Table " + tableView.getTableNumber()
                + ", ready=" + tableView.isReady()
                + ", orders=" + tableView.getPendingOrders().size());
        }

        chefService.tableReady(1);

        List<TableStatus> waiterPage = waiterService.showTables();
        for (TableStatus status : waiterPage) {
            System.out.println("Waiter page -> Table " + status.getTableNumber()
                    + ", ready=" + status.isReady()
                    + ", complete=" + status.isComplete()
                    + ", pendingOrders=" + status.getPendingOrdersCount());
        }

        waiterService.orderComplete(1);

        long billPaid = ownerControlPage.serveTheBill(1);
        System.out.println("Table 1 paid (cents): " + billPaid);
        System.out.println("Restaurant total cash (cents): " + ownerControlPage.cashFlowCents());
    }
}
