# E-Commerce Backend (Spring Boot)

This is a backend for an e-commerce app that I built while learning Spring Boot. It has products, categories and users, with login using JWT.

## What it does

- Add, view, update and delete products and categories
- Filter products by category and price, with pagination
- Register users (passwords are hashed with BCrypt)
- Login and get a JWT token
- Two roles: USER and ADMIN. Anyone can view products, but only an ADMIN can add, edit or delete them

## Tech used

- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL
- Spring Security + JWT
- Maven

## Project structure

```
com.ecommerce.ecom
├── controller   - handles the API requests
├── service      - business logic
├── repository   - talks to the database
├── entity       - database tables (Product, Category, User)
├── dto          - request and response objects
├── exception    - error handling
├── security     - security config and JWT filter
└── config       - other config
```

The flow is: Controller -> Service -> Repository -> Database

## API endpoints

| Method | URL | Who can use it |
|---|---|---|
| POST | /users | anyone (register) |
| POST | /auth/login | anyone (returns token) |
| GET | /products | anyone |
| GET | /products/{id} | anyone |
| POST | /products | admin only |
| PUT | /products/{id} | admin only |
| DELETE | /products/{id} | admin only |
| GET | /categories | anyone |
| POST / PUT / DELETE | /categories | admin only |

Products can be filtered like this:
`/products?categoryId=1&minPrice=100&maxPrice=5000&page=0&size=5`

## How login works

1. Register with `POST /users`
2. Login with `POST /auth/login` and you get a token back
3. Send the token with your requests in the header:
   `Authorization: Bearer <token>`

If there is no token you get 401. If you are a normal user trying an admin action you get 403.

## How to run it

1. Install JDK 21 and PostgreSQL
2. Create a database called `ecommerce_db`
3. Set these two environment variables:
   - `DB_PASSWORD` - your PostgreSQL password
   - `JWT_SECRET` - any random string, at least 32 characters
4. Run the app:
   ```
   ./mvnw spring-boot:run
   ```
5. It runs on http://localhost:8081

## What I learned

- How the controller, service and repository layers work together
- Using JPA and Hibernate with PostgreSQL
- Validation and global error handling
- Password hashing and JWT authentication
- Role based access with Spring Security

## Things I want to add next

- Cart and orders
- Swagger docs
- Tests
- Deploy it online