package com.restaurant.app.service;

import com.restaurant.app.model.Order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

public class OwnerOrderBoardService {
    private static class TableState {
        private final ReentrantLock lock = new ReentrantLock();
        private final AtomicLong tableCashFlowCents = new AtomicLong(0);
        private Map<Long, Order> pendingOrders = new LinkedHashMap<>();
        private boolean ready;
        private boolean complete;
    }

    private final ConcurrentHashMap<Integer, TableState> tableStates = new ConcurrentHashMap<>();
    private final AtomicLong totalCashCents = new AtomicLong(0);

    private TableState tableState(int tableNumber) {
        return tableStates.computeIfAbsent(tableNumber, ignored -> new TableState());
    }

    public void addToTable(Order order) {
        TableState tableState = tableState(order.getTableNumber());
        tableState.lock.lock();
        try {
            tableState.pendingOrders.put(order.getOrderId(), order);
            tableState.tableCashFlowCents.addAndGet(order.getTotalSumCents());
            tableState.ready = false;
            tableState.complete = false;
        } finally {
            tableState.lock.unlock();
        }
    }

    public List<Order> showOwnerOrders(int tableNumber) {
        TableState tableState = tableState(tableNumber);
        tableState.lock.lock();
        try {
            return Collections.unmodifiableList(new ArrayList<>(tableState.pendingOrders.values()));
        } finally {
            tableState.lock.unlock();
        }
    }

    public boolean markTableReady(int tableNumber) {
        TableState tableState = tableState(tableNumber);
        tableState.lock.lock();
        try {
            if (tableState.pendingOrders.isEmpty()) {
                return false;
            }

            tableState.pendingOrders.clear();
            tableState.ready = true;
            tableState.complete = false;
            return true;
        } finally {
            tableState.lock.unlock();
        }
    }

    public boolean completeTableIfReady(int tableNumber) {
        TableState tableState = tableState(tableNumber);
        if (!tableState.lock.tryLock()) {
            return false;
        }
        try {
            if (!tableState.ready || !tableState.pendingOrders.isEmpty()) {
                return false;
            }

            tableState.complete = true;
            tableState.ready = false;
            return true;
        } finally {
            tableState.lock.unlock();
        }
    }

    public long serveTheBill(int tableNumber) {
        TableState tableState = tableState(tableNumber);
        tableState.lock.lock();
        try {
            long gathered = tableState.tableCashFlowCents.getAndSet(0);
            totalCashCents.addAndGet(gathered);
            tableState.pendingOrders = new LinkedHashMap<>();
            tableState.ready = false;
            tableState.complete = false;
            return gathered;
        } finally {
            tableState.lock.unlock();
        }
    }

    public TableStatus getTableStatus(int tableNumber) {
        TableState tableState = tableState(tableNumber);
        tableState.lock.lock();
        try {
            int pendingOrders = tableState.pendingOrders.size();
            return new TableStatus(
                    tableNumber,
                    tableState.ready,
                    tableState.complete,
                    pendingOrders,
                    tableState.ready && pendingOrders == 0
            );
        } finally {
            tableState.lock.unlock();
        }
    }

    public List<TableStatus> getAllTablesStatus() {
        List<TableStatus> statuses = new ArrayList<>();

        for (Map.Entry<Integer, TableState> entry : tableStates.entrySet()) {
            int tableNumber = entry.getKey();
            TableState tableState = entry.getValue();

            tableState.lock.lock();
            try {
                int pendingOrders = tableState.pendingOrders.size();
                statuses.add(new TableStatus(
                        tableNumber,
                        tableState.ready,
                        tableState.complete,
                        pendingOrders,
                        tableState.ready && pendingOrders == 0
                ));
            } finally {
                tableState.lock.unlock();
            }
        }

        Collections.sort(statuses, (left, right) -> Integer.compare(left.getTableNumber(), right.getTableNumber()));
        return statuses;
    }

    public List<ChefTableOrdersView> getAllChefTablesWithOrders() {
        List<ChefTableOrdersView> chefTables = new ArrayList<>();

        for (Map.Entry<Integer, TableState> entry : tableStates.entrySet()) {
            int tableNumber = entry.getKey();
            TableState tableState = entry.getValue();

            tableState.lock.lock();
            try {
                chefTables.add(new ChefTableOrdersView(
                        tableNumber,
                        tableState.ready,
                        new ArrayList<>(tableState.pendingOrders.values())
                ));
            } finally {
                tableState.lock.unlock();
            }
        }

        Collections.sort(chefTables, (left, right) -> Integer.compare(left.getTableNumber(), right.getTableNumber()));
        return chefTables;
    }

    public List<ChefTableOrdersView> getChefTablesWithPendingOrdersOnly() {
        List<ChefTableOrdersView> chefTables = new ArrayList<>();

        for (Map.Entry<Integer, TableState> entry : tableStates.entrySet()) {
            int tableNumber = entry.getKey();
            TableState tableState = entry.getValue();

            tableState.lock.lock();
            try {
                if (!tableState.pendingOrders.isEmpty()) {
                    chefTables.add(new ChefTableOrdersView(
                            tableNumber,
                            tableState.ready,
                            new ArrayList<>(tableState.pendingOrders.values())
                    ));
                }
            } finally {
                tableState.lock.unlock();
            }
        }

        Collections.sort(chefTables, (left, right) -> Integer.compare(left.getTableNumber(), right.getTableNumber()));
        return chefTables;
    }

    public long getTableCashFlowCents(int tableNumber) {
        return tableState(tableNumber).tableCashFlowCents.get();
    }

    public long getTotalCashCents() {
        return totalCashCents.get();
    }
}
