package com.restaurant.app.service;

import java.util.List;

public interface WaiterPageView {
    String getWaiterIp();

    List<TableStatus> showTables();

    boolean orderComplete(int tableNumber);
}
