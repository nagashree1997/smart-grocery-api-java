# Smart Grocery API Java
Core Java (Spring Boot) REST API backend for the **Smart Grocery** suite. Acts as the gateway for product catalog management, cart operations, and stock validation.

## Architecture
- `controller`: REST endpoints
- `service`: service contracts
- `service/impl`: business logic with constructor injection and Log4j 2
- `repository`: persistence contracts
- `repository/impl`: JSON file access with error logging
- `model`, `dto`, `exception`: domain types, validation, and API errors
- `data/products.json`, `data/cart.json`: local JSON persistence

## Run and test
From the project root (important for relative `data/` paths):

```bash
mvn clean test
mvn spring-boot:run
```

## Endpoints
- `GET http://localhost:8080/api/products`
- `GET http://localhost:8080/api/products?search=milk`
- `GET http://localhost:8080/api/products?category=Fruits`
- `GET http://localhost:8080/api/cart`
- `POST http://localhost:8080/api/cart` with JSON `{"productId":1,"quantity":2}`
- `DELETE http://localhost:8080/api/cart/1`

Log4j 2 is configured through `application.properties` for basic console and file logging. No `log4j2-spring.xml` is required. Logs go to `logs/smart-grocery-api.log`.

This is a single-process demo: JSON storage is not a transactional multi-user database. A separately hosted browser UI will need CORS configured when connected.
