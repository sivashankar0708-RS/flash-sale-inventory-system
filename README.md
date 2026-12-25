# Flash-Sale Ready Inventory & Order Management System

A concurrency-safe e-commerce backend built with **Java 17** and **Spring Boot 3**, designed to prevent inventory overselling during high-traffic flash sales using **Pessimistic Locking (`SELECT ... FOR UPDATE`)** and transactional integrity.

## Tech Stack
- **Language:** Java 17
- **Framework:** Spring Boot 3.3.5 (Web, Data JPA)
- **Database:** H2 In-Memory Database (ready to run out-of-the-box; easily switchable to MySQL/PostgreSQL)
- **Testing:** JUnit 5, `ExecutorService`, `CountDownLatch`

## Key Features
- **Zero Overselling:** Uses JPA `@Lock(LockModeType.PESSIMISTIC_WRITE)` inside `@Transactional` order placement to serialize concurrent stock updates on the same product row.
- **High-Concurrency Stress Test:** Includes an automated JUnit 5 concurrency test (`FlashSaleConcurrencyTest`) that fires **100 concurrent user threads** at the exact same millisecond against a product with **10 units in stock**, asserting exactly 10 confirmed orders, 90 failed requests, and 0 remaining stock.
- **RESTful APIs:** Clean endpoints for product management and order placement.

## How to Run

### 1. Run the Concurrency Test
```bash
mvn test
```
Expected result: `FlashSaleConcurrencyTest` passes with:
- Successful Orders: `10`
- Failed Orders: `90`
- Remaining Stock: `0`

### 2. Start the Application
```bash
mvn spring-boot:run
```
The server starts on `http://localhost:8080`.

## API Endpoints

### Create a Product
`POST http://localhost:8080/api/products`
```json
{
  "name": "iPhone 16 Flash Deal",
  "price": 79999.00,
  "stockQuantity": 5
}
```

### List All Products
`GET http://localhost:8080/api/products`

### Place an Order
`POST http://localhost:8080/api/orders?userId=1&productId=1&quantity=1`

### List All Orders
`GET http://localhost:8080/api/orders`

## Switching to MySQL
1. Uncomment `mysql-connector-j` in `pom.xml`.
2. Update `spring.datasource.*` properties in `src/main/resources/application.properties` with your MySQL credentials.
