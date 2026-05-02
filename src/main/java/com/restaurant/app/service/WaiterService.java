package com.restaurant.app.service;

import java.util.List;

public class WaiterService implements WaiterPageView {
    private final String waiterIp;
    private final OwnerOrderBoardService ownerOrderBoardService;

    public WaiterService(String waiterIp, OwnerOrderBoardService ownerOrderBoardService) {
        this.waiterIp = waiterIp;
        this.ownerOrderBoardService = ownerOrderBoardService;
    }

    @Override
    public String getWaiterIp() {
        return waiterIp;
    }

    @Override
    public List<TableStatus> showTables() {
        return ownerOrderBoardService.getAllTablesStatus();
    }

    @Override
    public boolean orderComplete(int tableNumber) {
        return ownerOrderBoardService.completeTableIfReady(tableNumber);
    }
}
