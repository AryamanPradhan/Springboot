# E-commerce Backend

A REST API for products and categories, built with Spring Boot, Spring Data JPA and PostgreSQL.

## Tech stack
- Java 21
- Spring Boot 4.2
- Spring Web, Spring Data JPA, Hibernate
- PostgreSQL
- Bean Validation and Lombok

## Features
- Create, read, update and delete products
- Create and list categories
- Link products to a category
- Filter products by category and price range
- Pagination and sorting
- Validation errors and "not found" responses in one JSON format

## Setup

### 1. Create the database
```sql
CREATE DATABASE ecommerce_db;
```

### 2. Set environment variables
| Variable | Example |
|---|---|
| `DB_PASSWORD` | your PostgreSQL password |

### 3. Run
```
./mvnw spring-boot:run
```
The app starts on port 8081 (set in `application.properties`).

## Endpoints

| Method | URL | Description | Success |
|---|---|---|---|
| GET | /products | List products (filters, paging, sort) | 200 |
| GET | /products/{id} | Get one product | 200 |
| POST | /products | Create a product | 201 |
| PUT | /products/{id} | Update a product | 200 |
| DELETE | /products/{id} | Delete a product | 204 |
| GET | /categories | List categories | 200 |
| POST | /categories | Create a category | 201 |

### Query examples
```
GET /products?categoryId=1&minPrice=500&maxPrice=3000&page=0&size=5&sort=price,desc
```

### Sample request
```json
POST /products
{
  "name": "Keyboard",
  "price": 1499.99,
  "stock": 10,
  "categoryId": 1
}
```

## Error format
```json
{
  "timestamp": "2026-12-04T10:00:00",
  "status": 404,
  "message": "Product not found with id 99"
}
```