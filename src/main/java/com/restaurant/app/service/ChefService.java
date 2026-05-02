package com.restaurant.app.service;

import com.restaurant.app.model.Order;

import java.util.List;

public class ChefService implements ChefPageView {
    private final String chefIp;
    private final OwnerOrderBoardService ownerOrderBoardService;

    public ChefService(String chefIp, OwnerOrderBoardService ownerOrderBoardService) {
        this.chefIp = chefIp;
        this.ownerOrderBoardService = ownerOrderBoardService;
    }

    @Override
    public String getChefIp() {
        return chefIp;
    }

    @Override
    public boolean tableReady(int tableNumber) {
        return ownerOrderBoardService.markTableReady(tableNumber);
    }

    @Override
    public List<ChefTableOrdersView> showTablesWithOrders() {
        return ownerOrderBoardService.getAllChefTablesWithOrders();
    }

    @Override
    public List<ChefTableOrdersView> showTablesWithPendingOrdersOnly() {
        return ownerOrderBoardService.getChefTablesWithPendingOrdersOnly();
    }

    public List<Order> showPendingOrdersForTable(int tableNumber) {
        return ownerOrderBoardService.showOwnerOrders(tableNumber);
    }
}
