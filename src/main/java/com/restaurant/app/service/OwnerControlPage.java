package com.restaurant.app.service;

import com.restaurant.app.model.Dish;
import com.restaurant.app.model.Order;
import com.restaurant.app.model.UserMenuView;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class OwnerControlPage {
    private final String ownerIp;
    private final OwnerOrderBoardService ownerOrderBoardService;
    private final List<UserMenuView> registeredViews = new CopyOnWriteArrayList<>();

    public OwnerControlPage(String ownerIp, OwnerOrderBoardService ownerOrderBoardService) {
        this.ownerIp = ownerIp;
        this.ownerOrderBoardService = ownerOrderBoardService;
    }

    public String getOwnerIp() {
        return ownerIp;
    }

    public void registerMenuView(UserMenuView userMenuView) {
        registeredViews.add(userMenuView);
    }

    public void addDishToUsersMenu(Dish dish) {
        for (UserMenuView menuView : registeredViews) {
            menuView.addDishToMenu(dish);
        }
    }

    public void addOrder(Order order) {
        ownerOrderBoardService.addToTable(order);
    }

    public List<Order> ordersMenu(int tableNumber) {
        return ownerOrderBoardService.showOwnerOrders(tableNumber);
    }

    public List<TableStatus> tablesMenu() {
        return ownerOrderBoardService.getAllTablesStatus();
    }

    public long cashFlowCents() {
        return ownerOrderBoardService.getTotalCashCents();
    }

    public long serveTheBill(int tableNumber) {
        return ownerOrderBoardService.serveTheBill(tableNumber);
    }
}
