# bff

The BFF (Backend For Frontend) pattern in a Spring Boot app: one call from the frontend, three calls behind it.

One application plays both roles to keep the demo small: `backends` stands for three separate services, `web` is the BFF.

| Endpoint | What it does |
|---|---|
| `GET /api/products/{id}`, `/api/stock/{id}`, `/api/reviews/{id}` | The backends. They take 300, 200 and 500 ms. |
| `GET /bff/one-by-one/{id}` | The BFF calls them one after another, about 1 s. |
| `GET /bff/products/{id}` | The BFF calls them in parallel on virtual threads, about 0.5 s. |
| `POST /api/{products\|stock\|reviews}/toggle` | Turns a backend off and on. |

Without reviews the page still loads. Without the product or the stock it answers 502.

Requires Java 25.

```
mvn spring-boot:run
```

The calls are in `requests.http`.
