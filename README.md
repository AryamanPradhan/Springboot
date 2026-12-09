# E-Commerce Backend: Spring Boot

A REST API for a basic online store, built as a set of Spring Boot learning tasks. It covers user registration and JWT login, role-based access, a product and category catalogue, a per-user shopping cart, and checkout into orders.

## Summary of work

| Area | What was built | Concepts practised |
|---|---|---|
| Architecture | Controller → Service → Repository layers, request and response DTOs | Layered design, separation of concerns |
| Persistence | JPA entities: User, Product, Category, Cart, CartItems, Order, OrderItem | Entity relationships, Spring Data repositories, derived queries |
| Validation and errors | Bean Validation on request DTOs, `GlobalExceptionHandler` | Consistent 400 / 404 / 409 responses |
| Security | BCrypt passwords, JWT login, stateless filter, USER / ADMIN roles | Spring Security filter chain, role-based authorisation |
| Catalogue | Product CRUD with filtering and pagination, categories | Query params, `Pageable` |
| Cart | Add, update, remove and clear items for the logged-in user | Getting the user from the token, `@Transactional` |
| Orders | Checkout from the cart, order history, order details | Transactional checkout, stock checks, price snapshot |

## Tech stack

Java 25 · Spring Boot 4.2 · Spring Web MVC · Spring Data JPA / Hibernate · PostgreSQL · Spring Security · JWT (jjwt 0.12.6) · Bean Validation · Lombok · Maven

## Project structure

```
com.ecommerce.ecom
├── controller   Auth, User, Product, Category, Cart, Order
├── service      business logic and JwtService
├── repository   Spring Data JPA repositories
├── entity       JPA entities and enums (Role, OrderStatus)
├── dto          request and response records/classes
├── exception    custom exceptions and GlobalExceptionHandler
├── security     SecurityConfig, JwtAuthFilter, PasswordConfig
└── config       DataInitializer (creates the default admin)
```

## Database tables

Hibernate generates these PostgreSQL tables from the JPA entities. Every table has an auto-increment `id` primary key.

**users**

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK |
| name | VARCHAR(100) | not null |
| email | VARCHAR(255) | not null, unique |
| password | VARCHAR(255) | not null (BCrypt hash) |
| role | VARCHAR | not null, `USER` or `ADMIN`, default `USER` |

**categories**

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK |
| name | VARCHAR(255) | not null, unique |

**products**

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK |
| name | VARCHAR(100) | not null |
| price | NUMERIC(12,2) | not null |
| stock | INT | not negative (checked by validation) |
| category_id | BIGINT | FK → categories.id, optional |

**carts**

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK |
| user_id | BIGINT | FK → users.id, not null, unique (one cart per user) |

**cart_items**

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK |
| cart_id | BIGINT | FK → carts.id, not null |
| product_id | BIGINT | FK → products.id, not null |
| quantity | INT | not null |

**orders**

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK |
| usser_id | BIGINT | FK → users.id, not null |
| status | VARCHAR | not null, `PENDING` / `PAID` / `SHIPPED` / `DELIVERED` / `CANCELLED`, default `PENDING` |
| total | NUMERIC | not null |
| created_at | TIMESTAMP | set when the order is created |

**order_items**

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK |
| order_id | BIGINT | FK → orders.id, not null |
| product_id | BIGINT | FK → products.id, not null |
| quantity | INT | not null |
| price_at_purchase | NUMERIC | not null |

**Relationships**

- User 1 : 1 Cart
- Cart 1 : N CartItems, and each item N : 1 Product
- User 1 : N Orders
- Order 1 : N OrderItems, and each item N : 1 Product
- Category 1 : N Products

Cart items and order items are removed with their parent (`cascade = ALL`, `orphanRemoval = true`).

## API endpoints

Base URL: `http://localhost:8081`. A protected endpoint needs `Authorization: Bearer <token>`.

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/users` | Public | Register a user |
| POST | `/auth/login` | Public | Log in and get a JWT |
| GET | `/users/{id}` | Authenticated | Get a user |
| GET | `/products` | Public | List products (filters + paging) |
| GET | `/products/{id}` | Public | Get a product |
| POST | `/products` | Admin | Create a product |
| PUT | `/products/{id}` | Admin | Update a product |
| DELETE | `/products/{id}` | Admin | Delete a product |
| GET | `/categories` | Public | List categories |
| GET | `/categories/{id}` | Public | Get a category |
| POST | `/categories` | Admin | Create a category |
| GET | `/api/cart` | Authenticated | View my cart and total |
| POST | `/api/cart/items` | Authenticated | Add a product to my cart |
| PUT | `/api/cart/items` | Authenticated | Change an item's quantity |
| DELETE | `/api/cart/items/{productId}` | Authenticated | Remove an item |
| DELETE | `/api/cart` | Authenticated | Empty my cart |
| POST | `/api/orders/checkout` | Authenticated | Place an order from my cart |
| GET | `/api/orders` | Authenticated | List my orders |
| GET | `/api/orders/{id}` | Authenticated | Get one of my orders |

Product filters: `GET /products?categoryId=1&minPrice=100&maxPrice=5000&page=0&size=5&sort=price,asc`

Error responses: `400` validation, malformed JSON, empty cart or not enough stock · `401` missing or invalid token · `403` not an admin · `404` not found · `409` duplicate (for example an email that is already registered).

## Running locally

**Prerequisites:** JDK 25 and PostgreSQL.

1. Create a database named `ecommerce_db`.
2. In `src/main/resources/application.properties`, set `spring.datasource.password` to your PostgreSQL password and `jwt.secret` to a random string of at least 32 characters.
3. Start the app with `./mvnw spring-boot:run` (on Windows, `mvnw.cmd spring-boot:run`).
4. The API runs at `http://localhost:8081`. Hibernate creates the tables on startup (`ddl-auto=update`).

On first start, a default admin account is created: `admin@ecom.com` / `admin123`.

## Testing

Use Postman, or open `api-tester/index.html`, a single-page tester with no build step. See [api-tester/README.md](api-tester/README.md).

## Design decisions

- **DTOs at the API boundary.** Controllers never return entities. This keeps the JSON shape stable and avoids exposing fields such as password hashes or lazy relations.
- **Stateless JWT authentication.** No server sessions. `JwtAuthFilter` validates the token on each request, and tokens expire after 1 hour.
- **Authorisation in one place.** All URL and role rules are in `SecurityConfig`. Catalogue reads are public, catalogue writes are admin-only, and cart and orders need a logged-in user.
- **The user is taken from the token.** Cart and order endpoints never accept a user ID, so a user can only see their own cart and orders.
- **Transactional checkout.** Checkout runs in one transaction that validates stock, creates the order, reduces stock and clears the cart. If any step fails, nothing is saved.
- **Price snapshot.** `OrderItem` stores `priceAtPurchase`, so later price changes do not alter past orders.
- **Centralised error handling.** `GlobalExceptionHandler` maps exceptions to consistent status codes and messages.

## Status and next steps

**Done and pushed:** auth and roles, users, product CRUD with filtering and paging, categories (create and read), cart, checkout and order history.

**In progress (local, not pushed yet):**
- Filter orders by status: `GET /api/orders?status=PENDING`
- Admin endpoint to update an order's status: `PUT /api/orders/{id}/status`

**Planned:**
- Update and delete for categories
- Unit and integration tests
- Swagger / OpenAPI documentation
- Load the DB password and JWT secret from environment variables
- Deployment
