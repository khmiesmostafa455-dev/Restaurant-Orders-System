# Restaurant Orders System

Project structure:
- `backend/` Spring Boot REST API + Spring Security + JPA/MySQL
- `frontend/` Angular 14 management interface

## Backend setup
1. Install JDK 17+, Maven, and MySQL Server.
2. Open `backend` as a Maven project in IntelliJ.
3. In `backend/src/main/resources/application.properties`, set `spring.datasource.username` and `spring.datasource.password` to your local MySQL credentials. The configured database name is `restaurant_orders`; MySQL will create it automatically if the account has permission.
4. Run `com.bua.firstdemo.FirstdemoApplication`.
5. Hibernate creates/updates the four tables: `users`, `menu_items`, `orders`, `order_items`.

## Frontend setup
1. Install Node.js compatible with Angular 14 (Node 16 is a safe choice).
2. Open a terminal in `frontend`.
3. Run `npm install`, then `npm start`.
4. Open `http://localhost:4200`.

## Demo HTTP Basic users (from the Security lecture)
- Admin: `admin` / `admin123`
- User: `user` / `user123`

The frontend login form sends HTTP Basic credentials with each API request. These are classroom demo credentials; change them before any real deployment. In-memory Security users are separate from customer records stored in MySQL. The USER role can view menu and orders and create orders. ADMIN can manage customers and menu and update/delete orders.

## Main endpoints
- `GET/POST /users`, `GET/PUT/DELETE /users/{id}`
- `GET/POST /menu`, `GET/PUT/DELETE /menu/{id}`, `GET /menu/search?name=...`
- `GET /orders?page=0&size=10`, `POST /orders`, `GET /orders/{id}`, `GET /orders/user/{userId}`, `PUT /orders/{id}`, `PATCH /orders/{id}/status`, `DELETE /orders/{id}`

Create order JSON example:
```json
{
  "userId": 1,
  "items": [
    { "menuItemId": 1, "quantity": 2 }
  ]
}
```

Order item prices are snapshotted at order creation, and totals are calculated by the backend. Valid statuses: `PENDING`, `PREPARING`, `DELIVERED`, `CANCELLED`.

## Important notes
- MySQL is required for the configured local run; it has not been installed or tested on your computer by this generated project.
- Backend and Angular build/runtime verification must be completed on your machine after dependencies are installed.
- HTTP Basic is intentionally used instead of JWT/database login because this follows the supplied Security lecture scope.
- This is a classroom project configuration, not a production security setup.
