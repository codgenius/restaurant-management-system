package com.restaurant.app.service;

public class TableStatus {
    private final int tableNumber;
    private final boolean ready;
    private final boolean complete;
    private final int pendingOrdersCount;
    private final boolean canComplete;

    public TableStatus(int tableNumber, boolean ready, boolean complete, int pendingOrdersCount, boolean canComplete) {
        this.tableNumber = tableNumber;
        this.ready = ready;
        this.complete = complete;
        this.pendingOrdersCount = pendingOrdersCount;
        this.canComplete = canComplete;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public boolean isReady() {
        return ready;
    }

    public boolean isComplete() {
        return complete;
    }

    public int getPendingOrdersCount() {
        return pendingOrdersCount;
    }

    public boolean isCanComplete() {
        return canComplete;
    }
}
