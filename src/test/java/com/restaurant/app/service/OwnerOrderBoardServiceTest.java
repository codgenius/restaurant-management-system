package com.restaurant.app.service;

import com.restaurant.app.model.Dish;
import com.restaurant.app.model.DishCategory;
import com.restaurant.app.model.Order;
import com.restaurant.app.model.OrderDraft;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class OwnerOrderBoardServiceTest {

    @Test
    public void addOrderShouldSetTableNotReadyAndTrackCash() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        Order order = sampleOrder(1, 1, 1000);

        boardService.addToTable(order);

        TableStatus status = boardService.getTableStatus(1);
        Assert.assertFalse(status.isReady());
        Assert.assertFalse(status.isComplete());
        Assert.assertEquals(1, status.getPendingOrdersCount());
        Assert.assertEquals(1000L, boardService.getTableCashFlowCents(1));
    }

    @Test
    public void chefReadyShouldClearPendingOrdersAndSetReadyTrue() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        boardService.addToTable(sampleOrder(1, 1, 800));
        boardService.addToTable(sampleOrder(2, 1, 1200));

        boolean updated = boardService.markTableReady(1);

        Assert.assertTrue(updated);
        TableStatus status = boardService.getTableStatus(1);
        Assert.assertTrue(status.isReady());
        Assert.assertEquals(0, status.getPendingOrdersCount());
        Assert.assertTrue(status.isCanComplete());
    }

    @Test
    public void waiterCompleteShouldFailIfTableNotReady() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        boardService.addToTable(sampleOrder(1, 3, 1100));

        boolean completed = boardService.completeTableIfReady(3);

        Assert.assertFalse(completed);
        Assert.assertFalse(boardService.getTableStatus(3).isComplete());
    }

    @Test
    public void waiterCompleteShouldSucceedWhenReadyAndPendingEmpty() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        boardService.addToTable(sampleOrder(1, 4, 1100));
        boardService.markTableReady(4);

        boolean completed = boardService.completeTableIfReady(4);

        Assert.assertTrue(completed);
        TableStatus status = boardService.getTableStatus(4);
        Assert.assertTrue(status.isComplete());
        Assert.assertFalse(status.isReady());
    }

    @Test
    public void serveBillShouldMoveTableCashToRestaurantTotalAndResetTable() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        boardService.addToTable(sampleOrder(1, 7, 2200));
        boardService.addToTable(sampleOrder(2, 7, 300));

        long paid = boardService.serveTheBill(7);

        Assert.assertEquals(2500L, paid);
        Assert.assertEquals(2500L, boardService.getTotalCashCents());
        Assert.assertEquals(0L, boardService.getTableCashFlowCents(7));
        Assert.assertEquals(0, boardService.getTableStatus(7).getPendingOrdersCount());
    }

    @Test
    public void chefPendingFilterShouldReturnOnlyTablesWithPendingOrders() {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        boardService.addToTable(sampleOrder(1, 1, 500));
        boardService.addToTable(sampleOrder(2, 2, 600));
        boardService.markTableReady(2);

        List<ChefTableOrdersView> pendingOnly = boardService.getChefTablesWithPendingOrdersOnly();

        Assert.assertEquals(1, pendingOnly.size());
        Assert.assertEquals(1, pendingOnly.get(0).getTableNumber());
        Assert.assertEquals(1, pendingOnly.get(0).getPendingOrders().size());
    }

    @Test
    public void concurrentAddToSameTableStressShouldKeepConsistentCountAndCash() throws Exception {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        int threads = 40;
        int tableNumber = 9;
        long pricePerOrder = 100;

        ExecutorService executorService = Executors.newFixedThreadPool(threads);
        CountDownLatch readyToStart = new CountDownLatch(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            final int worker = i;
            executorService.submit(() -> {
                try {
                    readyToStart.countDown();
                    startGate.await();
                    boardService.addToTable(sampleOrder(1000 + worker, tableNumber, pricePerOrder));
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(interruptedException);
                } finally {
                    finished.countDown();
                }
            });
        }

        Assert.assertTrue(readyToStart.await(3, TimeUnit.SECONDS));
        startGate.countDown();
        Assert.assertTrue(finished.await(5, TimeUnit.SECONDS));
        executorService.shutdownNow();

        TableStatus status = boardService.getTableStatus(tableNumber);
        Assert.assertEquals(threads, status.getPendingOrdersCount());
        Assert.assertFalse(status.isReady());
        Assert.assertEquals(threads * pricePerOrder, boardService.getTableCashFlowCents(tableNumber));
    }

    @Test
    public void concurrentCompleteAttemptsShouldAllowAtMostOneSuccess() throws Exception {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        int tableNumber = 11;
        boardService.addToTable(sampleOrder(1, tableNumber, 500));
        boardService.markTableReady(tableNumber);

        int threads = 30;
        ExecutorService executorService = Executors.newFixedThreadPool(threads);
        CountDownLatch readyToStart = new CountDownLatch(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(threads);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < threads; i++) {
            executorService.submit(() -> {
                try {
                    readyToStart.countDown();
                    startGate.await();
                    if (boardService.completeTableIfReady(tableNumber)) {
                        successCount.incrementAndGet();
                    }
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(interruptedException);
                } finally {
                    finished.countDown();
                }
            });
        }

        Assert.assertTrue(readyToStart.await(3, TimeUnit.SECONDS));
        startGate.countDown();
        Assert.assertTrue(finished.await(5, TimeUnit.SECONDS));
        executorService.shutdownNow();

        Assert.assertEquals(1, successCount.get());
        Assert.assertTrue(boardService.getTableStatus(tableNumber).isComplete());
    }

    @Test
    public void mixedConcurrentOperationsStressShouldPreserveCashAndStateInvariants() throws Exception {
        OwnerOrderBoardService boardService = new OwnerOrderBoardService();
        int tableNumber = 13;
        int threads = 24;
        int iterationsPerThread = 200;
        long pricePerOrder = 50;

        ExecutorService executorService = Executors.newFixedThreadPool(threads);
        CountDownLatch readyToStart = new CountDownLatch(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(threads);
        AtomicInteger addedOrders = new AtomicInteger(0);
        AtomicLong nextOrderId = new AtomicLong(10_000);

        for (int threadIndex = 0; threadIndex < threads; threadIndex++) {
            final int worker = threadIndex;
            executorService.submit(() -> {
                try {
                    readyToStart.countDown();
                    startGate.await();

                    for (int iteration = 0; iteration < iterationsPerThread; iteration++) {
                        int op = (worker + iteration) % 4;
                        if (op == 0) {
                            long orderId = nextOrderId.getAndIncrement();
                            boardService.addToTable(sampleOrder(orderId, tableNumber, pricePerOrder));
                            addedOrders.incrementAndGet();
                        } else if (op == 1) {
                            boardService.markTableReady(tableNumber);
                        } else if (op == 2) {
                            boardService.completeTableIfReady(tableNumber);
                        } else {
                            boardService.serveTheBill(tableNumber);
                        }
                    }
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(interruptedException);
                } finally {
                    finished.countDown();
                }
            });
        }

        Assert.assertTrue(readyToStart.await(3, TimeUnit.SECONDS));
        startGate.countDown();
        Assert.assertTrue(finished.await(10, TimeUnit.SECONDS));
        executorService.shutdownNow();

        long expectedMoney = addedOrders.get() * pricePerOrder;
        long actualMoney = boardService.getTotalCashCents() + boardService.getTableCashFlowCents(tableNumber);
        Assert.assertEquals(expectedMoney, actualMoney);

        TableStatus status = boardService.getTableStatus(tableNumber);
        Assert.assertFalse(status.isReady() && status.getPendingOrdersCount() > 0);
    }

    private Order sampleOrder(long dishId, int tableNumber, long priceCents) {
        Dish dish = new Dish(dishId, "Dish-" + dishId, priceCents, 10, DishCategory.MEAT);
        OrderDraft draft = new OrderDraft();
        draft.addDish(dish);
        return new Order(dishId, tableNumber, draft.getDishesSnapshot(), draft.getTotalSumCents(), "");
    }
}
