# Restaurant Management System 🍽️

A modern restaurant management system with a beautiful web interface built with Java and HttpServer.

## 📋 Prerequisites

- **Java 8** or higher
- **Maven** (for building)
- A web browser (Chrome, Firefox, Safari, etc.)

## 🚀 Quick Start

### 1. Build the Project

```bash
mvn clean compile
```

### 2. Run the Server

```bash
java -cp target/classes com.restaurant.app.LiveServer
```

Or using Maven:

```bash
mvn exec:java -Dexec.mainClass="com.restaurant.app.LiveServer"
```

### 3. Access the Application

Open your browser and go to:

**http://localhost:8080**

## 🎯 Features & Pages

### 🍽️ Customer Pages (Tables)
- **Table 1**: http://localhost:8080/menu?table=1
- **Table 2**: http://localhost:8080/menu?table=2
- Browse menu by categories (Starters, Meat, Fish, Desserts)
- Add items to cart
- Add special comments
- Submit orders to kitchen

### 👔 Owner Dashboard
- **URL**: http://localhost:8080/owner
- Add new dishes to menu
- Edit/delete existing dishes
- View all table orders
- Track cash flow
- Serve bills to customers

### 👨‍🍳 Chef View
- **URL**: http://localhost:8080/chef
- See all pending orders by table
- View dish details and special comments
- Mark tables as ready when food is prepared

### 👨‍💼 Waiter View
- **URL**: http://localhost:8080/waiter
- Monitor all tables
- Complete orders when served
- Auto-refreshes every 2 seconds

## 📖 How to Use (Demo Flow)

1. **Start as Customer (Table 1)**
   - Go to http://localhost:8080/menu?table=1
   - Add some dishes to your cart
   - Add a special comment (e.g., "No onions please")
   - Submit the order

2. **Switch to Chef**
   - Go to http://localhost:8080/chef
   - You'll see Table 1 with pending orders
   - Review the dishes and comments
   - Click "Mark Table Ready"

3. **Switch to Waiter**
   - Go to http://localhost:8080/waiter
   - You'll see Table 1 is "Ready"
   - Click "Order Complete" to finish serving

4. **Check Owner Dashboard**
   - Go to http://localhost:8080/owner
   - View all tables and their status
   - Check cash flow
   - Serve the bill for Table 1

## 🧪 Running Tests

```bash
mvn test
```

All 56 tests should pass! ✅

## 🏗️ Project Structure

```
src/
├── main/java/com/restaurant/app/
│   ├── LiveServer.java          # Main HTTP server
│   ├── Main.java                # Demo application
│   ├── model/                   # Data models
│   │   ├── Dish.java
│   │   ├── Order.java
│   │   ├── OrderDraft.java
│   │   └── ...
│   └── service/                 # Business logic
│       ├── CartService.java
│       ├── ChefService.java
│       ├── WaiterService.java
│       └── ...
└── test/java/                   # Unit tests
```

## 🎨 Design Features

- Modern gradient backgrounds
- Smooth hover animations
- Responsive layouts
- Color-coded categories
- Real-time updates (waiter page)
- Mobile-friendly design

## 🛑 Stopping the Server

Press `Ctrl+C` in the terminal where the server is running

## ⚠️ Troubleshooting

### Port Already in Use
If you get "Address already in use" error:

```bash
# Find the process using port 8080
lsof -i :8080

# Kill the process (replace PID with actual process ID)
kill -9 PID
```

Or change the port in `LiveServer.java` (line 40):
```java
int port = 8080; // Change to another port like 8081
```

### Build Errors
```bash
# Clean and rebuild
mvn clean compile
```

## 📝 Notes

- The application runs in-memory (data resets when server restarts)
- Default server port: 8080
- Auto-refresh enabled on Waiter page
- All pages are styled with modern CSS

## 👥 Made By

This is a training project demonstrating modern Java web development with clean architecture and beautiful UI design.

Enjoy! 🎉
