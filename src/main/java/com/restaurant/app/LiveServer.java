package com.restaurant.app;

import com.restaurant.app.model.Dish;
import com.restaurant.app.model.DishCategory;
import com.restaurant.app.model.Order;
import com.restaurant.app.model.OrderDraft;
import com.restaurant.app.service.CartService;
import com.restaurant.app.service.ChefService;
import com.restaurant.app.service.ChefTableOrdersView;
import com.restaurant.app.service.OwnerControlPage;
import com.restaurant.app.service.OwnerOrderBoardService;
import com.restaurant.app.service.TableCartService;
import com.restaurant.app.service.TableCartSnapshot;
import com.restaurant.app.service.TableStatus;
import com.restaurant.app.service.WaiterService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLEncoder;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

public class LiveServer {
    private static final AppState APP = new AppState();

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", LiveServer::handleHome);
        server.createContext("/menu", LiveServer::handleMenu);
        server.createContext("/cart", LiveServer::handleCart);
        server.createContext("/cart/add", LiveServer::handleCartAdd);
        server.createContext("/cart/remove", LiveServer::handleCartRemove);
        server.createContext("/cart/comment", LiveServer::handleCartComment);
        server.createContext("/cart/submit", LiveServer::handleCartSubmit);

        server.createContext("/owner", LiveServer::handleOwner);
        server.createContext("/owner/add-dish", LiveServer::handleOwnerAddDish);
        server.createContext("/owner/edit-dish", LiveServer::handleOwnerEditDish);
        server.createContext("/owner/delete-dish", LiveServer::handleOwnerDeleteDish);
        server.createContext("/owner/table", LiveServer::handleOwnerTableOrders);
        server.createContext("/owner/bill", LiveServer::handleOwnerServeBill);

        server.createContext("/chef", LiveServer::handleChef);
        server.createContext("/chef/ready", LiveServer::handleChefReady);

        server.createContext("/waiter", LiveServer::handleWaiter);
        server.createContext("/waiter/complete", LiveServer::handleWaiterComplete);

        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("Live server running at http://localhost:" + port);
    }

    private static void handleHome(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        String html = "<html><head><style>"
                + "body{font-family:'Segoe UI',Tahoma,sans-serif;margin:0;padding:0;background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);min-height:100vh;display:flex;align-items:center;justify-content:center;}"
                + ".container{background:#fff;border-radius:20px;box-shadow:0 20px 60px rgba(0,0,0,0.3);padding:40px 50px;max-width:600px;width:90%;}"
                + "h1{color:#2d3748;font-size:36px;margin:0 0 30px 0;text-align:center;font-weight:700;}"
                + ".nav-grid{display:grid;grid-template-columns:1fr 1fr;gap:16px;}"
                + ".nav-card{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);color:#fff;padding:20px;border-radius:12px;text-decoration:none;text-align:center;font-size:18px;font-weight:600;transition:transform 0.2s,box-shadow 0.2s;box-shadow:0 4px 15px rgba(102,126,234,0.4);}"
                + ".nav-card:hover{transform:translateY(-4px);box-shadow:0 8px 25px rgba(102,126,234,0.6);}"
                + ".nav-card.user{background:linear-gradient(135deg,#f093fb 0%,#f5576c 100%);box-shadow:0 4px 15px rgba(245,87,108,0.4);}"
                + ".nav-card.user:hover{box-shadow:0 8px 25px rgba(245,87,108,0.6);}"
                + ".nav-card.staff{background:linear-gradient(135deg,#4facfe 0%,#00f2fe 100%);box-shadow:0 4px 15px rgba(79,172,254,0.4);}"
                + ".nav-card.staff:hover{box-shadow:0 8px 25px rgba(79,172,254,0.6);}"
                + ".subtitle{color:#718096;font-size:14px;margin-top:6px;font-weight:400;}"
                + "</style></head><body>"
                + "<div class='container'>"
                + "<h1>🍽️ Restaurant System</h1>"
                + "<div class='nav-grid'>"
                + "<a href='/menu?table=1' class='nav-card user'><div>Table 1</div><div class='subtitle'>Customer Menu</div></a>"
                + "<a href='/menu?table=2' class='nav-card user'><div>Table 2</div><div class='subtitle'>Customer Menu</div></a>"
                + "<a href='/owner' class='nav-card'><div>Owner</div><div class='subtitle'>Control Dashboard</div></a>"
                + "<a href='/chef' class='nav-card staff'><div>Chef</div><div class='subtitle'>Kitchen View</div></a>"
                + "<a href='/waiter' class='nav-card staff'><div>Waiter</div><div class='subtitle'>Service View</div></a>"
                + "</div>"
                + "</div>"
                + "</body></html>";

        sendHtml(exchange, html);
    }

    private static void handleMenu(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> query = parseQuery(exchange.getRequestURI().getRawQuery());
        int table = parseInt(getFirst(query, "table"), 1);
        String message = safe(getFirst(query, "msg"));

        StringBuilder categories = new StringBuilder();
        for (DishCategory category : DishCategory.values()) {
            List<Dish> dishes = APP.getDishesByCategory(category);
            if (dishes.isEmpty()) {
                continue;
            }

            categories.append("<section class='category-block'>")
                    .append("<h2 class='category-title ").append(category.name().toLowerCase()).append("'>")
                    .append(escape(categoryTitle(category)))
                    .append("</h2>")
                    .append("<div class='dish-row'>");

            for (Dish dish : dishes) {
                categories.append("<div class='dish-card'>")
                        .append("<div class='dish-name'>").append(escape(dish.getName())).append("</div>")
                        .append("<div class='dish-price'>Price: ").append(dish.getPriceCents()).append("</div>")
                        .append("<div class='dish-prep'>Prep: ").append(dish.getPreparationTimeMinutes()).append(" min</div>")
                        .append("<form method='post' action='/cart/add'>")
                        .append("<input type='hidden' name='table' value='").append(table).append("'>")
                        .append("<input type='hidden' name='dishId' value='").append(dish.getId()).append("'>")
                        .append("<button type='submit'>Add to Cart</button>")
                        .append("</form>")
                        .append("</div>");
            }

            categories.append("</div></section>");
        }

        int cartCount = APP.tableCartService.getItemsCount(table);

        String html = "<html><head><style>"
                + "body{font-family:'Segoe UI',Tahoma,sans-serif;margin:0;padding:20px;background:linear-gradient(to bottom,#f7fafc,#edf2f7);color:#2d3748;min-height:100vh;}"
                + ".header{background:#fff;padding:20px 30px;border-radius:15px;box-shadow:0 4px 20px rgba(0,0,0,0.08);margin-bottom:24px;display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;}"
                + "h1{margin:0;font-size:32px;color:#2d3748;font-weight:700;}"
                + ".cart-link{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);color:#fff;padding:12px 24px;border-radius:25px;text-decoration:none;font-weight:600;box-shadow:0 4px 15px rgba(102,126,234,0.4);transition:transform 0.2s;}"
                + ".cart-link:hover{transform:scale(1.05);}"
                + ".msg{background:#d1fae5;border-left:4px solid #10b981;padding:12px 16px;border-radius:8px;margin-bottom:16px;}"
                + ".category-block{margin-bottom:32px;}"
                + ".category-title{font-size:28px;margin:0 0 16px 0;letter-spacing:0.5px;font-weight:700;padding-bottom:8px;border-bottom:3px solid currentColor;display:inline-block;}"
                + ".starter{color:#0891b2;} .meat{color:#dc2626;} .fish{color:#2563eb;} .dessert{color:#9333ea;}"
                + ".dish-row{display:flex;gap:16px;overflow-x:auto;padding-bottom:12px;}"
                + ".dish-card{min-width:240px;background:#fff;border:2px solid #e2e8f0;border-radius:15px;padding:18px;box-shadow:0 4px 15px rgba(0,0,0,0.06);transition:transform 0.2s,box-shadow 0.2s;}"
                + ".dish-card:hover{transform:translateY(-4px);box-shadow:0 8px 25px rgba(0,0,0,0.12);}"
                + ".dish-name{font-size:20px;font-weight:700;margin-bottom:10px;color:#1a202c;}"
                + ".dish-price,.dish-prep{font-size:14px;margin-bottom:6px;color:#4a5568;}"
                + ".dish-price::before{content:'💰 ';}"
                + ".dish-prep::before{content:'⏱️ ';}"
                + "button{background:linear-gradient(135deg,#10b981 0%,#059669 100%);color:#fff;border:none;border-radius:8px;padding:10px 18px;cursor:pointer;font-weight:600;width:100%;margin-top:8px;transition:transform 0.2s;}"
                + "button:hover{transform:scale(1.05);}"
                + ".footer{margin-top:32px;text-align:center;}"
                + ".footer a{color:#667eea;text-decoration:none;font-weight:600;}"
                + "</style></head><body>"
                + "<div class='header'><h1>🍽️ Menu - Table " + table + "</h1>"
                + "<a class='cart-link' href='/cart?table=" + table + "'>🛒 Cart (" + cartCount + ")</a></div>"
                + (message.isEmpty() ? "" : "<div class='msg'>" + escape(message) + "</div>")
                + categories
                + "<div class='footer'><a href='/'>← Back to Home</a></div>"
                + "</body></html>";

        sendHtml(exchange, html);
    }

    private static void handleCart(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> query = parseQuery(exchange.getRequestURI().getRawQuery());
        int table = parseInt(getFirst(query, "table"), 1);
        String message = safe(getFirst(query, "msg"));

        TableCartSnapshot snapshot = APP.tableCartService.getSnapshot(table);
        StringBuilder items = new StringBuilder();
        List<Dish> dishes = snapshot.getDishes();
        for (int i = 0; i < dishes.size(); i++) {
            Dish dish = dishes.get(i);
            items.append("<div class='item-card'>")
                    .append("<div class='item-info'>")
                    .append("<div class='item-name'>").append(escape(dish.getName())).append("</div>")
                    .append("<div class='item-price'>").append(dish.getPriceCents()).append(" cents</div>")
                    .append("</div>")
                    .append("<form method='post' action='/cart/remove' style='margin:0;'>")
                    .append("<input type='hidden' name='table' value='").append(table).append("'>")
                    .append("<input type='hidden' name='index' value='").append(i).append("'>")
                    .append("<button type='submit'>Remove</button>")
                    .append("</form>")
                    .append("</div>");
        }

        String html = "<html><head><style>"
                + "body{font-family:'Segoe UI',Tahoma,sans-serif;margin:0;padding:20px;background:linear-gradient(to bottom,#f7fafc,#edf2f7);color:#2d3748;min-height:100vh;}"
                + ".container{max-width:800px;margin:0 auto;}"
                + "h1{background:#fff;padding:20px 30px;border-radius:15px;box-shadow:0 4px 20px rgba(0,0,0,0.08);margin:0 0 24px 0;font-size:32px;color:#2d3748;font-weight:700;}"
                + ".msg{background:#d1fae5;border-left:4px solid #10b981;padding:12px 16px;border-radius:8px;margin-bottom:16px;}"
                + ".section{background:#fff;padding:24px;border-radius:15px;box-shadow:0 4px 20px rgba(0,0,0,0.08);margin-bottom:20px;}"
                + "h3{margin:0 0 16px 0;font-size:22px;color:#1a202c;font-weight:700;}"
                + ".item-card{background:linear-gradient(to right,#f8fafc,#fff);border:2px solid #e2e8f0;padding:16px;border-radius:12px;margin-bottom:12px;display:flex;justify-content:space-between;align-items:center;}"
                + ".item-info{flex:1;}"
                + ".item-name{font-size:18px;font-weight:700;color:#1a202c;margin-bottom:6px;}"
                + ".item-price{color:#4a5568;font-size:14px;}"
                + ".item-price::before{content:'💰 ';}"
                + "button{background:linear-gradient(135deg,#ef4444 0%,#dc2626 100%);color:#fff;border:none;border-radius:8px;padding:10px 18px;cursor:pointer;font-weight:600;transition:transform 0.2s;}"
                + "button:hover{transform:scale(1.05);}"
                + "button.primary{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);}"
                + "button.success{background:linear-gradient(135deg,#10b981 0%,#059669 100%);}"
                + ".total{font-size:24px;font-weight:700;color:#059669;padding:16px;background:#d1fae5;border-radius:10px;text-align:center;margin:16px 0;}"
                + ".total::before{content:'💵 Total: ';}"
                + "input[type=text]{padding:12px;width:100%;max-width:100%;border:2px solid #e2e8f0;border-radius:8px;font-size:16px;box-sizing:border-box;}"
                + "input[type=text]:focus{outline:none;border-color:#667eea;}"
                + "form{margin-top:12px;}"
                + ".empty-cart{text-align:center;padding:40px;color:#718096;}"
                + ".footer{margin-top:24px;text-align:center;}"
                + ".footer a{color:#667eea;text-decoration:none;font-weight:600;}"
                + "</style></head><body>"
                + "<div class='container'>"
                + "<h1>🛒 Cart - Table " + table + "</h1>"
                + (message.isEmpty() ? "" : "<div class='msg'>" + escape(message) + "</div>")
                + "<div class='section'><h3>Items (" + dishes.size() + ")</h3>"
                + (dishes.isEmpty() ? "<div class='empty-cart'>🛍️ Your cart is empty</div>" : items.toString())
                + (dishes.isEmpty() ? "" : "<div class='total'>" + snapshot.getTotalCents() + " cents</div>")
                + "</div>"
                + "<div class='section'><h3>💬 Special Comments</h3>"
                + "<form method='post' action='/cart/comment'>"
                + "<input type='hidden' name='table' value='" + table + "'>"
                + "<input type='text' name='comment' value='" + escapeAttr(snapshot.getSpecialComments()) + "' placeholder='Add any special requests...'>"
                + "<button type='submit' class='primary' style='width:auto;margin-top:12px;'>Save Comment</button>"
                + "</form></div>"
                + "<div class='section'><h3>✅ Submit Order</h3>"
                + "<form method='post' action='/cart/submit'>"
                + "<input type='hidden' name='table' value='" + table + "'>"
                + "<button type='submit' class='success' style='width:100%;padding:14px;font-size:18px;'"
                + (dishes.isEmpty() ? " disabled style='background:#9ca3af;cursor:not-allowed;'" : "") + ">📋 Submit Order to Kitchen</button>"
                + "</form></div>"
                + "<div class='footer'><a href='/menu?table=" + table + "'>← Back to Menu</a></div></div>"
                + "</body></html>";

        sendHtml(exchange, html);
    }

    private static void handleCartAdd(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> form = parseForm(exchange);
        int table = parseInt(getFirst(form, "table"), 1);

        long dishId = parseLong(getFirst(form, "dishId"), -1);
        Dish dish = APP.getDish(dishId);
        if (dish == null) {
            redirect(exchange, "/menu?table=" + table + "&msg=" + encode("Dish not found"));
            return;
        }

        APP.tableCartService.addDish(table, dish);
        redirect(exchange, "/menu?table=" + table + "&msg=" + encode(dish.getName() + " added to cart"));
    }

    private static void handleCartRemove(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> form = parseForm(exchange);
        int table = parseInt(getFirst(form, "table"), 1);
        int index = parseInt(getFirst(form, "index"), -1);

        boolean removed = APP.tableCartService.removeDishAt(table, index);
        redirect(exchange, "/cart?table=" + table + "&msg=" + encode(removed ? "Item removed" : "Cannot remove item"));
    }

    private static void handleCartComment(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> form = parseForm(exchange);
        int table = parseInt(getFirst(form, "table"), 1);
        String comment = safe(getFirst(form, "comment"));

        APP.tableCartService.updateComments(table, comment);
        redirect(exchange, "/cart?table=" + table + "&msg=" + encode("Comment updated"));
    }

    private static void handleCartSubmit(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> form = parseForm(exchange);
        int table = parseInt(getFirst(form, "table"), 1);

        OrderDraft draft = APP.tableCartService.checkoutDraft(table);
        if (draft == null) {
            redirect(exchange, "/cart?table=" + table + "&msg=" + encode("Cart is empty"));
            return;
        }

        Order order = APP.cartService.createOrder(table, draft);
        APP.ownerControlPage.addOrder(order);
        redirect(exchange, "/cart?table=" + table + "&msg=" + encode("Order requested successfully"));
    }

    private static void handleOwner(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> query = parseQuery(exchange.getRequestURI().getRawQuery());
        String message = safe(getFirst(query, "msg"));

        StringBuilder tables = new StringBuilder();
        for (TableStatus status : APP.ownerOrderBoardService.getAllTablesStatus()) {
            tables.append("<tr>")
                    .append("<td>").append(status.getTableNumber()).append("</td>")
                    .append("<td>").append(status.isReady()).append("</td>")
                    .append("<td>").append(status.isComplete()).append("</td>")
                    .append("<td>").append(status.getPendingOrdersCount()).append("</td>")
                    .append("<td>").append(APP.ownerOrderBoardService.getTableCashFlowCents(status.getTableNumber())).append("</td>")
                    .append("<td><a href='/owner/table?table=").append(status.getTableNumber()).append("'>orders</a></td>")
                    .append("</tr>");
        }

                StringBuilder dishesRows = new StringBuilder();
                for (Dish dish : APP.getAllDishes()) {
                    dishesRows.append("<tr>")
                            .append("<td>").append(dish.getId()).append("</td>")
                            .append("<td colspan='4'>")
                            .append("<form method='post' action='/owner/edit-dish' style='display:flex;gap:8px;flex-wrap:wrap;align-items:center;margin:0;'>")
                            .append("<input type='hidden' name='id' value='").append(dish.getId()).append("'>")
                            .append("<input name='name' value='").append(escapeAttr(dish.getName())).append("' required style='width:160px;'>")
                            .append("<select name='category' style='width:120px;'>")
                            .append(categoryOption(DishCategory.STARTER, dish.getCategory()))
                            .append(categoryOption(DishCategory.MEAT, dish.getCategory()))
                            .append(categoryOption(DishCategory.FISH, dish.getCategory()))
                            .append(categoryOption(DishCategory.DESSERT, dish.getCategory()))
                            .append("</select>")
                            .append("<input name='priceCents' type='number' min='1' value='").append(dish.getPriceCents()).append("' required style='width:110px;'>")
                            .append("<input name='prepMin' type='number' min='1' value='").append(dish.getPreparationTimeMinutes()).append("' required style='width:110px;'>")
                            .append("<button type='submit'>Update</button>")
                            .append("</form>")
                            .append("</td>")
                            .append("<td>")
                            .append("<form method='post' action='/owner/delete-dish' style='margin:0;'>")
                            .append("<input type='hidden' name='id' value='").append(dish.getId()).append("'>")
                            .append("<button type='submit' style='background:#dc2626;'>Delete</button>")
                            .append("</form>")
                            .append("</td>")
                        .append("</tr>");
                }

        String html = "<html><head><style>"
            + "body{font-family:'Segoe UI',Tahoma,sans-serif;margin:0;padding:20px;background:linear-gradient(to bottom,#f7fafc,#edf2f7);color:#2d3748;}"
            + "h1{background:#fff;padding:20px 30px;border-radius:15px;box-shadow:0 4px 20px rgba(0,0,0,0.08);margin:0 0 24px 0;font-size:32px;color:#2d3748;font-weight:700;}"
            + ".msg{background:#d1fae5;border-left:4px solid #10b981;padding:12px 16px;border-radius:8px;font-weight:600;max-width:560px;margin-bottom:20px;}"
            + ".grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(300px,1fr));gap:18px;margin-bottom:24px;}"
            + ".card{background:#fff;border:2px solid #e2e8f0;border-radius:15px;padding:20px;box-shadow:0 4px 15px rgba(0,0,0,0.06);}"
            + ".card h2{margin:0 0 16px 0;font-size:22px;color:#1a202c;font-weight:700;border-bottom:3px solid #667eea;display:inline-block;padding-bottom:4px;}"
            + "input,select{padding:10px;margin-top:6px;margin-bottom:12px;width:100%;max-width:100%;border:2px solid #e2e8f0;border-radius:8px;box-sizing:border-box;font-size:14px;}"
            + "input:focus,select:focus{outline:none;border-color:#667eea;}"
            + "button{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);color:#fff;border:none;border-radius:8px;padding:10px 16px;cursor:pointer;font-weight:600;transition:transform 0.2s;}"
            + "button:hover{transform:scale(1.05);}"
            + "table{width:100%;border-collapse:collapse;background:#fff;border:2px solid #e2e8f0;border-radius:12px;overflow:hidden;box-shadow:0 4px 15px rgba(0,0,0,0.06);}"
            + "th,td{padding:12px;text-align:left;}"
            + "th{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);color:#fff;font-weight:700;font-size:14px;}"
            + "td{border-bottom:1px solid #e2e8f0;}"
            + "tr:last-child td{border-bottom:none;}"
            + "tr:hover{background:#f7fafc;}"
            + "a{color:#667eea;text-decoration:none;font-weight:600;}"
            + "a:hover{text-decoration:underline;}"
            + ".cash-flow{font-size:28px;font-weight:700;color:#059669;}"
            + "</style></head><body>"
                + "<h1>👔 Owner Control Page</h1>"
            + (message.isEmpty() ? "" : "<div class='msg'>" + escape(message) + "</div>")
            + "<div class='grid'>"
            + "<div class='card'><h2>💰 Cash Flow</h2><div class='cash-flow'>" + APP.ownerControlPage.cashFlowCents() + " cents</div></div>"
            + "<div class='card'><h2>➕ Add Dish</h2>"
            + "<form method='post' action='/owner/add-dish'>"
            + "<div><label>Name<br><input name='name' required></label></div>"
            + "<div><label>Price cents<br><input name='priceCents' type='number' min='1' required></label></div>"
            + "<div><label>Preparation min<br><input name='prepMin' type='number' min='1' required></label></div>"
            + "<div><label>Category<br><select name='category'>"
            + "<option>STARTER</option><option>MEAT</option><option>FISH</option><option>DESSERT</option>"
            + "</select></label></div>"
            + "<button type='submit'>Add Dish to Menus</button>"
            + "</form></div>"
            + "<div class='card'><h2>🧾 Serve Bill</h2>"
            + "<form method='post' action='/owner/bill'>"
            + "<label>Table number<br><input name='table' type='number' min='1' required></label><br>"
            + "<button type='submit'>Serve Bill</button>"
            + "</form></div>"
            + "</div>"
                + "<h2 style='margin:24px 0 12px 0;font-size:24px;'>🍽️ Tables</h2>"
            + "<table><tr><th>Table</th><th>Ready</th><th>Complete</th><th>Pending Orders</th><th>Table Cash</th><th>Orders</th></tr>"
                + tables
                + "</table>"
                + "<h2 style='margin:24px 0 12px 0;font-size:24px;'>🍴 Existing Dishes</h2>"
                + "<table><tr><th>ID</th><th colspan='4'>Edit Dish</th><th>Delete</th></tr>"
                + dishesRows
                + "</table>"
                + "<p style='margin-top:24px;text-align:center;'><a href='/'>← Back to Home</a></p>"
                + "</body></html>";

        sendHtml(exchange, html);
    }

    private static void handleOwnerAddDish(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> form = parseForm(exchange);
        String name = safe(getFirst(form, "name"));
        long priceCents = parseLong(getFirst(form, "priceCents"), 0);
        int prepMin = parseInt(getFirst(form, "prepMin"), 0);
        DishCategory category;
        try {
            category = DishCategory.valueOf(safe(getFirst(form, "category")));
        } catch (Exception ignored) {
            redirect(exchange, "/owner?msg=" + encode("Invalid category"));
            return;
        }

        if (name.isEmpty() || priceCents <= 0 || prepMin <= 0) {
            redirect(exchange, "/owner?msg=" + encode("Invalid dish data"));
            return;
        }

        APP.addDish(name, priceCents, prepMin, category);
        redirect(exchange, "/owner?msg=" + encode("Dish added"));
    }

    private static void handleOwnerEditDish(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> form = parseForm(exchange);
        long id = parseLong(getFirst(form, "id"), -1);
        String name = safe(getFirst(form, "name"));
        long priceCents = parseLong(getFirst(form, "priceCents"), 0);
        int prepMin = parseInt(getFirst(form, "prepMin"), 0);
        DishCategory category;
        try {
            category = DishCategory.valueOf(safe(getFirst(form, "category")));
        } catch (Exception ignored) {
            redirect(exchange, "/owner?msg=" + encode("Invalid category"));
            return;
        }

        if (id <= 0 || name.isEmpty() || priceCents <= 0 || prepMin <= 0) {
            redirect(exchange, "/owner?msg=" + encode("Invalid dish update data"));
            return;
        }

        boolean updated = APP.updateDish(id, name, priceCents, prepMin, category);
        redirect(exchange, "/owner?msg=" + encode(updated ? "Dish updated" : "Dish not found"));
    }

    private static void handleOwnerDeleteDish(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> form = parseForm(exchange);
        long id = parseLong(getFirst(form, "id"), -1);
        if (id <= 0) {
            redirect(exchange, "/owner?msg=" + encode("Invalid dish id"));
            return;
        }

        boolean deleted = APP.deleteDish(id);
        redirect(exchange, "/owner?msg=" + encode(deleted ? "Dish deleted" : "Dish not found"));
    }

    private static void handleOwnerTableOrders(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> query = parseQuery(exchange.getRequestURI().getRawQuery());
        int table = parseInt(getFirst(query, "table"), 1);
        List<Order> orders = APP.ownerControlPage.ordersMenu(table);

        StringBuilder list = new StringBuilder();
        for (Order order : orders) {
            list.append("<li>")
                    .append("orderId=").append(order.getOrderId())
                    .append(", totalCents=").append(order.getTotalSumCents())
                    .append(", comments=").append(escape(order.getSpecialComments()))
                    .append("</li>");
        }

        String html = "<html><body>"
                + "<h1>Owner Orders - Table " + table + "</h1>"
                + "<ul>" + list + "</ul>"
                + "<p><a href='/owner'>Back to Owner</a></p>"
                + "</body></html>";

        sendHtml(exchange, html);
    }

    private static void handleOwnerServeBill(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> form = parseForm(exchange);
        int table = parseInt(getFirst(form, "table"), 1);
        long paid = APP.ownerControlPage.serveTheBill(table);
        redirect(exchange, "/owner?msg=" + encode("Table " + table + " billed: " + paid + " cents"));
    }

    private static void handleChef(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> query = parseQuery(exchange.getRequestURI().getRawQuery());
        String message = safe(getFirst(query, "msg"));

        List<ChefTableOrdersView> tables = APP.chefService.showTablesWithPendingOrdersOnly();

        StringBuilder content = new StringBuilder();
        if (tables.isEmpty()) {
            content.append("<p class='empty'>No pending tables.</p>");
        } else {
            for (ChefTableOrdersView table : tables) {
                content.append("<div class='table-card'>")
                        .append("<div class='table-head'><b>Table ").append(table.getTableNumber()).append("</b></div>")
                        .append("<div class='orders'>");

                List<Order> pendingOrders = table.getPendingOrders();
                for (int index = 0; index < pendingOrders.size(); index++) {
                    Order order = pendingOrders.get(index);
                    content.append("<div class='order-card'>")
                            .append("<div class='order-title'>Order ").append(index + 1).append("</div>")
                            .append("<ul class='dish-list'>");

                    for (Dish dish : order.getDishes()) {
                        content.append("<li>").append(escape(dish.getName())).append("</li>");
                    }

                    content.append("</ul>");

                    if (!safe(order.getSpecialComments()).isEmpty()) {
                        content.append("<div class='order-comment'>Note: ").append(escape(order.getSpecialComments())).append("</div>");
                    }

                    content.append("</div>");
                }

                content.append("</div>")
                        .append("<form method='post' action='/chef/ready'>")
                        .append("<input type='hidden' name='table' value='").append(table.getTableNumber()).append("'>")
                        .append("<button type='submit'>Mark Table Ready</button>")
                        .append("</form>")
                        .append("</div>");
            }
        }

        String html = "<html><head><style>"
            + "body{font-family:'Segoe UI',Tahoma,sans-serif;margin:0;padding:20px;background:linear-gradient(to bottom,#f0fdf4,#dcfce7);color:#2d3748;}"
            + "h1{background:#fff;padding:20px 30px;border-radius:15px;box-shadow:0 4px 20px rgba(0,0,0,0.08);margin:0 0 24px 0;font-size:32px;color:#2d3748;font-weight:700;}"
            + ".msg{background:#d1fae5;border-left:4px solid #10b981;padding:12px 16px;border-radius:8px;font-weight:600;max-width:560px;margin-bottom:20px;}"
                + ".empty{background:#fff;border:2px dashed #9ca3af;border-radius:12px;padding:20px;text-align:center;color:#6b7280;font-size:18px;max-width:420px;}"
                + ".table-card{background:#fff;border:2px solid #e2e8f0;border-radius:15px;padding:20px;margin-bottom:20px;box-shadow:0 4px 20px rgba(0,0,0,0.08);transition:transform 0.2s;}"
                + ".table-card:hover{transform:translateY(-2px);}"
                + ".table-head{font-size:24px;color:#059669;margin-bottom:14px;font-weight:700;}"
                + ".table-head::before{content:'🍽️ ';}"
                + ".orders{display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:14px;margin:12px 0 16px 0;}"
                + ".order-card{background:linear-gradient(to bottom right,#f0fdf4,#dcfce7);border:2px solid #bbf7d0;border-radius:12px;padding:14px;}"
                + ".order-title{font-size:18px;font-weight:700;color:#065f46;margin-bottom:8px;}"
                + ".order-title::before{content:'📋 ';}"
                + ".dish-list{margin:0;padding-left:20px;}"
                + ".dish-list li{margin-bottom:6px;font-size:15px;color:#1f2937;}"
                + ".order-comment{margin-top:10px;font-size:13px;color:#065f46;background:#d1fae5;padding:8px;border-radius:8px;font-weight:600;}"
                + ".order-comment::before{content:'💬 ';}"
                + "button{background:linear-gradient(135deg,#10b981 0%,#059669 100%);color:#fff;border:none;border-radius:10px;padding:12px 20px;cursor:pointer;font-weight:700;font-size:16px;transition:transform 0.2s;box-shadow:0 4px 15px rgba(16,185,129,0.3);}"
                + "button:hover{transform:scale(1.05);}"
                + ".footer{text-align:center;margin-top:24px;}"
                + ".footer a{color:#059669;text-decoration:none;font-weight:600;}"
            + "</style></head><body>"
                + "<h1>👨‍🍳 Chef Page</h1>"
            + (message.isEmpty() ? "" : "<div class='msg'>" + escape(message) + "</div>")
                + content
                + "<div class='footer'><a href='/'>← Back to Home</a></div>"
                + "</body></html>";

        sendHtml(exchange, html);
    }

    private static void handleChefReady(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> form = parseForm(exchange);
        int table = parseInt(getFirst(form, "table"), -1);
        boolean ok = APP.chefService.tableReady(table);
        redirect(exchange, "/chef?msg=" + encode(ok ? "Table ready updated" : "Table has no pending orders"));
    }

    private static void handleWaiter(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> query = parseQuery(exchange.getRequestURI().getRawQuery());
        String message = safe(getFirst(query, "msg"));

        List<TableStatus> statuses = new ArrayList<>(APP.waiterService.showTables());
        statuses.sort(Comparator.comparingInt(TableStatus::getTableNumber));

        StringBuilder rows = new StringBuilder();
        for (TableStatus status : statuses) {
            rows.append("<tr>")
                    .append("<td>").append(status.getTableNumber()).append("</td>")
                    .append("<td>").append(status.isReady()).append("</td>")
                    .append("<td>").append(status.isComplete()).append("</td>")
                    .append("<td>").append(status.getPendingOrdersCount()).append("</td>")
                    .append("<td>")
                    .append("<form method='post' action='/waiter/complete'>")
                    .append("<input type='hidden' name='table' value='").append(status.getTableNumber()).append("'>")
                    .append("<button type='submit' ")
                    .append(status.isCanComplete() ? "" : "disabled")
                    .append(">Order Complete</button></form>")
                    .append("</td>")
                    .append("</tr>");
        }

        String html = "<html><head><meta http-equiv='refresh' content='2'><style>"
            + "body{font-family:'Segoe UI',Tahoma,sans-serif;margin:0;padding:20px;background:linear-gradient(to bottom,#eff6ff,#dbeafe);color:#2d3748;}"
            + "h1{background:#fff;padding:20px 30px;border-radius:15px;box-shadow:0 4px 20px rgba(0,0,0,0.08);margin:0 0 24px 0;font-size:32px;color:#2d3748;font-weight:700;}"
            + ".msg{background:#d1fae5;border-left:4px solid #10b981;padding:12px 16px;border-radius:8px;font-weight:600;max-width:560px;margin-bottom:20px;}"
            + "table{width:100%;border-collapse:collapse;background:#fff;border:2px solid #e2e8f0;border-radius:12px;overflow:hidden;box-shadow:0 4px 20px rgba(0,0,0,0.08);}"
            + "th,td{padding:14px;text-align:left;}"
            + "th{background:linear-gradient(135deg,#3b82f6 0%,#2563eb 100%);color:#fff;font-weight:700;font-size:15px;}"
            + "td{border-bottom:1px solid #e2e8f0;}"
            + "tr:last-child td{border-bottom:none;}"
            + "tr:hover{background:#f0f9ff;}"
            + "button{background:linear-gradient(135deg,#3b82f6 0%,#2563eb 100%);color:#fff;border:none;border-radius:8px;padding:10px 16px;cursor:pointer;font-weight:600;transition:transform 0.2s;}"
            + "button:hover{transform:scale(1.05);}"
            + "button[disabled]{background:#9ca3af;cursor:not-allowed;transform:none;}"
            + ".footer{text-align:center;margin-top:24px;}"
            + ".footer a{color:#2563eb;text-decoration:none;font-weight:600;}"
            + "</style></head><body>"
                + "<h1>👨‍💼 Waiter Page</h1>"
            + (message.isEmpty() ? "" : "<div class='msg'>" + escape(message) + "</div>")
            + "<table><tr><th>Table</th><th>Ready</th><th>Complete</th><th>Pending Orders</th><th>Action</th></tr>"
                + rows
                + "</table>"
                + "<div class='footer'><a href='/'>← Back to Home</a></div>"
                + "</body></html>";

        sendHtml(exchange, html);
    }

    private static void handleWaiterComplete(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        Map<String, List<String>> form = parseForm(exchange);
        int table = parseInt(getFirst(form, "table"), -1);
        boolean ok = APP.waiterService.orderComplete(table);
        redirect(exchange, "/waiter?msg=" + encode(ok ? "Table completed" : "Cannot complete table now"));
    }

    private static void sendHtml(HttpExchange exchange, String html) throws IOException {
        byte[] response = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, response.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(response);
        }
    }

    private static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().add("Location", location);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    private static void methodNotAllowed(HttpExchange exchange) throws IOException {
        byte[] response = "Method Not Allowed".getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(405, response.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(response);
        }
    }

    private static Map<String, List<String>> parseForm(HttpExchange exchange) throws IOException {
        String body = readBody(exchange.getRequestBody());
        return parseQuery(body);
    }

    private static String readBody(InputStream inputStream) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }
        return new String(outputStream.toByteArray(), StandardCharsets.UTF_8);
    }

    private static Map<String, List<String>> parseQuery(String query) {
        Map<String, List<String>> values = new LinkedHashMap<>();
        if (query == null || query.trim().isEmpty()) {
            return values;
        }

        String[] pairs = query.split("&");
        for (String pair : pairs) {
            if (pair.isEmpty()) {
                continue;
            }

            int index = pair.indexOf('=');
            String key = index >= 0 ? pair.substring(0, index) : pair;
            String value = index >= 0 ? pair.substring(index + 1) : "";

            key = decode(key);
            value = decode(value);

            values.computeIfAbsent(key, ignored -> new ArrayList<>()).add(value);
        }

        return values;
    }

    private static String getFirst(Map<String, List<String>> params, String key) {
        List<String> values = params.get(key);
        if (values == null || values.isEmpty()) {
            return "";
        }
        return values.get(0);
    }

    private static int parseInt(String input, int fallback) {
        try {
            return Integer.parseInt(input);
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private static long parseLong(String input, long fallback) {
        try {
            return Long.parseLong(input);
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (Exception ignored) {
            return value;
        }
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value == null ? "" : value, "UTF-8");
        } catch (Exception ignored) {
            return "";
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String escape(String value) {
        String v = safe(value);
        return v.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String escapeAttr(String value) {
        return escape(value);
    }

    private static String categoryTitle(DishCategory category) {
        if (category == DishCategory.STARTER) {
            return "Starters";
        }
        if (category == DishCategory.MEAT) {
            return "Meat";
        }
        if (category == DishCategory.FISH) {
            return "Fish";
        }
        if (category == DishCategory.DESSERT) {
            return "Dessert";
        }
        return category.name();
    }

    private static String categoryOption(DishCategory option, DishCategory selected) {
        return "<option value='" + option.name() + "' " + (option == selected ? "selected" : "") + ">" + option.name() + "</option>";
    }

    private static class AppState {
        private final OwnerOrderBoardService ownerOrderBoardService = new OwnerOrderBoardService();
        private final OwnerControlPage ownerControlPage = new OwnerControlPage("192.168.1.10", ownerOrderBoardService);
        private final CartService cartService = new CartService();
        private final TableCartService tableCartService = new TableCartService();
        private final ChefService chefService = new ChefService("192.168.1.20", ownerOrderBoardService);
        private final WaiterService waiterService = new WaiterService("192.168.1.30", ownerOrderBoardService);

        private final AtomicLong dishIdGenerator = new AtomicLong(1);
        private final ConcurrentHashMap<Long, Dish> dishes = new ConcurrentHashMap<>();

        private AppState() {
            addDish("Steak", 2500, 18, DishCategory.MEAT);
            addDish("Soup", 900, 7, DishCategory.STARTER);
            addDish("Grilled Fish", 2100, 15, DishCategory.FISH);
            addDish("Chocolate Cake", 1200, 5, DishCategory.DESSERT);
        }

        private void addDish(String name, long priceCents, int prepMinutes, DishCategory category) {
            long id = dishIdGenerator.getAndIncrement();
            Dish dish = new Dish(id, name, priceCents, prepMinutes, category);
            dishes.put(id, dish);
            ownerControlPage.addDishToUsersMenu(dish);
        }

        private boolean updateDish(long id, String name, long priceCents, int prepMinutes, DishCategory category) {
            Dish existing = dishes.get(id);
            if (existing == null) {
                return false;
            }

            Dish updated = new Dish(id, name, priceCents, prepMinutes, category);
            dishes.put(id, updated);
            return true;
        }

        private boolean deleteDish(long id) {
            return dishes.remove(id) != null;
        }

        private Dish getDish(long id) {
            return dishes.get(id);
        }

        private List<Dish> getAllDishes() {
            List<Dish> all = new ArrayList<>(dishes.values());
            all.sort(Comparator.comparingLong(Dish::getId));
            return all;
        }

        private List<Dish> getDishesByCategory(DishCategory category) {
            List<Dish> all = getAllDishes();
            List<Dish> filtered = new ArrayList<>();
            for (Dish dish : all) {
                if (dish.getCategory() == category) {
                    filtered.add(dish);
                }
            }
            return filtered;
        }
    }
}
