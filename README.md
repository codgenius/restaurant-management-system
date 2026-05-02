# Restaurant Concurrent Order Backend (MVP)

Implements your class diagram with thread-safe behavior:

- `DishCategory` enum: `STARTER`, `MEAT`, `FISH`, `DESSERT`
- `Dish`: name, price, preparation time
- `UserMenuView`: array-style category storage with `addToOrderDraft`
- `OrderDraft`: list of dishes + atomic total + comments
- `CartService`: creates order from draft
- `OwnerOrderBoardService`: shared main table array concept with per-table locks
- `OwnerControlPage`: owner-facing API (orders menu, dishes menu, cash flow, serve bill)
- `ChefService`: marks whole table ready (`tableNumber`)
- `ChefPageView`: chef page by IP showing tables with their pending orders and updating specific table ready
	- `showTablesWithPendingOrdersOnly()` for chef pending-only list
- `WaiterPageView` + `WaiterService`: waiter page by IP showing table IDs/status and completing by table

## Concurrency model

- Every table has its own `ReentrantLock` (fine-grained lock).
- Total restaurant cash is `AtomicLong`.
- Per-table cash flow is also `AtomicLong`.
- Adding new order to a table forces `ready=false` inside the same table lock.
- Chef `tableReady(tableNum)` runs under table lock and clears that table pending orders list.
- Waiter completion uses `tryLock` and succeeds only when `ready=true` and pending orders list is empty.
- If two orders come at the same time for the same table, table lock guarantees consistency.

## Build & run

```bash
mvn compile
mvn -q exec:java -Dexec.mainClass=com.restaurant.app.Main
```

(If `exec:java` is unavailable in your Maven setup, run from IDE using `Main`.)

## Run tests

```bash
mvn test
```

## Live frontend (menu / owner / chef / waiter)

Start server:

```bash
mvn compile
java -cp target/classes com.restaurant.app.LiveServer
```

Open in browser:

- `http://localhost:8080/` (home links)
- `http://localhost:8080/menu?table=1`
- `http://localhost:8080/cart?table=1`
- `http://localhost:8080/owner`
- `http://localhost:8080/chef`
- `http://localhost:8080/waiter`

Live testing flow:

1. Open menu page, click **Add to Cart** per dish.
2. Open cart page, remove items if needed, edit special comments.
3. Click **Add to Order** (this is when order is sent to owner/chef board).
4. Chef page sees pending table and marks table ready.
5. Waiter page marks table complete.
6. Owner can serve bill and track total cash.
