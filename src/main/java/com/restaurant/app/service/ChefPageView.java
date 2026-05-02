package com.restaurant.app.service;

import java.util.List;

public interface ChefPageView {
    String getChefIp();

    List<ChefTableOrdersView> showTablesWithOrders();

    List<ChefTableOrdersView> showTablesWithPendingOrdersOnly();

    boolean tableReady(int tableNumber);
}
