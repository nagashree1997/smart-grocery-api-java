# Smart Grocery API | Spring Boot Backend

A Core Java and Spring Boot REST API for the **Smart Grocery / FreshBasket** application. It provides a grocery product catalog, product search and category filtering, shopping-cart operations, and stock validation. A separate HTML, CSS, and vanilla JavaScript frontend consumes the API.

> **Documentation note:** This README combines the two supplied backend README files. The original backend README describes the actual architecture and Maven commands; the longer draft adds integration, security, testing, and troubleshooting guidance. Some implementation details have not been independently verified from source code.

## Features

- Browse grocery products, including category, price, and available stock.
- Search products by name and filter by category.
- Add products and quantities to a cart.
- Retrieve cart items and totals, and remove products from the cart.
- Validate stock and cart operations in backend business logic.
- Persist product and cart data in local JSON files for a single-process demo.
- Log application activity and errors using Log4j 2.

## Technology and architecture

- **Backend:** Java, Spring Boot, REST, JSON
- **Build and tests:** Maven
- **Persistence:** Local JSON files, not a relational database
- **Logging:** Log4j 2, configured in `application.properties`
- **Frontend:** Separate FreshBasket browser application using HTML, CSS, and vanilla JavaScript

### Package responsibilities

| Package / path | Responsibility |
| --- | --- |
| `controller` | REST endpoints and HTTP request handling |
| `service` | Service contracts |
| `service/impl` | Business logic, constructor injection, and logging |
| `repository` | Persistence contracts |
| `repository/impl` | JSON file access and error logging |
| `model` | Domain objects |
| `dto` | Request/response data transfer types |
| `exception` | Validation and API error handling |
| `data/products.json` | Local product data |
| `data/cart.json` | Local cart data |
| `application.properties` | Application and Log4j 2 configuration |
| `logs/smart-grocery-api.log` | File log output |

This is a **single-process demonstration application**. JSON file storage is not a transactional, concurrent, multi-user database.

## Run and test

Run commands from the **backend project root**, because the application uses relative `data/` paths.

### Prerequisites

- Java Development Kit compatible with the project's `pom.xml`.
- Maven.

### Commands

```bash
mvn clean test
mvn spring-boot:run
```

Check the application configuration if the server port or context path differs from the examples below.

## API endpoints

The original backend README lists these URLs:

| Method | URL | Purpose |
| --- | --- | --- |
| GET | `http://localhost:8080/api/products` | List products |
| GET | `http://localhost:8080/api/products?search=milk` | Search by product name |
| GET | `http://localhost:8080/api/products?category=Fruits` | Filter by category |
| GET | `http://localhost:8080/api/cart` | Get cart |
| POST | `http://localhost:8080/api/cart` | Add a product |
| DELETE | `http://localhost:8080/api/cart/1` | Remove a product |

### Important: API base URL mismatch

The separate frontend configuration previously shared uses:

```javascript
window.APP_CONFIG = {
  apiBaseUrl: "http://localhost:8080/smart-grocery/api"
};
```

**These paths do not match:** the original backend README says `/api`, while the frontend expects `/smart-grocery/api`. Check your Spring Boot controller mappings and any `server.servlet.context-path` setting. Then set `config/env.js` to the URL the running backend actually serves. Do not assume both paths work.

### Product listing

```http
GET /api/products?search=milk
GET /api/products?category=Fruits
```

The frontend expects a JSON array whose entries provide fields such as `id`, `name`, `category`, `price`, and `stock`.

Illustrative response (example values, not verified records):

```json
[
  {
    "id": 1,
    "name": "Apples",
    "category": "Fruits",
    "price": 120,
    "stock": 10
  }
]
```

### Retrieve cart

```http
GET /api/cart
```

The frontend expects `items` and `total`. Each item should provide `productId`, `name`, `quantity`, `price`, and `subtotal`.

Illustrative response:

```json
{
  "items": [
    {
      "productId": 1,
      "name": "Apples",
      "quantity": 2,
      "price": 120,
      "subtotal": 240
    }
  ],
  "total": 240
}
```

### Add to cart

```http
POST /api/cart
Content-Type: application/json
```

```json
{
  "productId": 1,
  "quantity": 2
}
```

Validate product existence, quantities, and available stock on the server. Confirm exact response codes and error bodies against the controller implementation.

### Remove from cart

```http
DELETE /api/cart/1
```

The frontend encodes the product ID as a URL component before making the DELETE request.

## Frontend integration

The FreshBasket frontend calls the API through these modules:

- `js/api/apiClient.js`: shared `fetch()` helper, JSON parsing, and API error handling.
- `js/api/productApi.js`: product list, search, and category filters.
- `js/api/cartApi.js`: get cart, add item, and remove item.
- `js/main.js`: displays product cards, cart rows, and notifications.
- `config/env.js`: defines the backend base URL.

When serving the frontend from another origin, configure CORS on the backend for the **actual frontend origin**.

## CORS configuration

Review the Spring Boot CORS configuration to allow only intended origins, methods, and headers. The frontend uses GET, POST, DELETE, and JSON requests. Enable cross-origin credentials only if your authentication/session design requires them.

For example, a frontend served at `http://localhost:5500` is a different origin from a backend at `http://localhost:8080`.

**CORS does not sanitize HTML, prevent XSS, or replace authentication and authorization.** The backend CORS source has not been provided for verification.

## Logging

Log4j 2 is configured through `application.properties` for console and file logging. The original backend README identifies the log file as:

```text
logs/smart-grocery-api.log
```

A separate `log4j2-spring.xml` file is not required by the documented configuration. Avoid writing credentials or other sensitive information into logs.

## Security considerations

### Server-side validation

Validate product IDs, quantities, search/filter parameters, and stock limits on the server. Do not rely on frontend checks alone.

### HTML rendering and XSS

The reviewed frontend displays product and cart data with `textContent` and DOM node creation rather than inserting API strings with `innerHTML`. This is safe text rendering for those paths, **not HTML sanitization**. If another client renders rich HTML, it must use context-appropriate escaping or an appropriate sanitizer.

### JSON file persistence

Because persistence uses local JSON files, review file-path handling, permissions, write failures, and concurrent access. Do not treat this demo persistence layer as a transactional database.

### Errors and access control

- Return useful client errors without exposing stack traces or internal paths.
- If carts are associated with users, enforce ownership and authorization on the backend.
- Keep secrets out of frontend JavaScript and source control.
- Use HTTPS for deployed environments.

## Testing checklist

- [ ] `mvn clean test` passes.
- [ ] Product listing returns the fields required by the frontend.
- [ ] Search and category filters work, including empty and unusual input.
- [ ] Add-to-cart validates product existence, quantity, and stock.
- [ ] Remove-from-cart handles missing products appropriately.
- [ ] Cart totals are calculated correctly.
- [ ] JSON persistence survives expected application restarts.
- [ ] Invalid inputs produce safe error responses.
- [ ] Log files are created at the configured path.
- [ ] CORS permits the intended frontend origin.
- [ ] Actual backend URL matches `config/env.js`.

## Troubleshooting

| Symptom | Check |
| --- | --- |
| Frontend API calls return 404 | Verify `/api` versus `/smart-grocery/api`, controller mappings, and context path |
| Browser shows a CORS error | Allowed origin, methods, and headers in backend configuration |
| Products do not display | Product JSON structure and `/products` response |
| Cart does not update | Cart endpoint response, validation, and server logs |
| Data file cannot be found | Start from the backend project root; verify relative `data/` paths |
| Tests fail | Maven output, Java version, and required data files |
| Logs are missing | `application.properties` logging configuration and file permissions |

## Items to verify against backend source

- Exact Java and Spring Boot versions.
- Actual controller mappings and servlet context path.
- CORS configuration and allowed origins.
- DTO fields and error response format.
- JSON storage behavior for concurrent requests.
- Authentication or cart ownership, if any.

## Related application

**Frontend:** `smart-grocery-ai-ui`, the FreshBasket HTML/CSS/JavaScript user interface.

## Project status

Spring Boot single-process grocery API with JSON-file persistence, designed to work with the separate FreshBasket frontend. Review the actual backend source and runtime configuration before treating this documentation as a production deployment guide.
