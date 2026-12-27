# Expense Tracker

Day 6 of the [30-day portfolio challenge](https://github.com/tigerhunyawr-droid) — a production-ready expense tracker in Java 17 + Spring Boot 3, with a React dashboard.

Record what you spend, see where the month's money went, get warned before a category's budget runs out, and export everything as CSV. Built for students keeping track of a monthly budget — food, transport, rent, study — but it works for anyone.

## Features

- **Expenses CRUD** — create, read, update and delete expenses, with amount, description, date, category, payment method (cash, card, bank transfer, online) and notes. Amounts are `BigDecimal`, never floating point, so totals add up exactly.
- **Categories with budgets** — each category has a name, colour and an optional monthly budget. Names are unique; a category that still has expenses cannot be deleted.
- **Monthly summary** — total spent, expense count, average per day, top category, per-category breakdown with percentage of budget used, and a daily spending series (zero-filled, one point per day) for the charts.
- **Budget alerts** — a category is `WARNING` once it reaches 80% of its monthly budget (configurable) and `EXCEEDED` at 100% or more, with the remaining amount and a plain-language message.
- **CSV export** — `GET /api/v1/expenses/export` downloads an RFC 4180 CSV (header + one row per expense) for a month or a custom date range, with proper quoting of commas, quotes and newlines.
- **React dashboard** — month picker, summary cards, spending-by-category pie chart and spending-per-day bar chart (Recharts), add-expense form, budget-alert progress bars, expense list with delete, and CSV export. Dev proxy forwards `/api` to the backend.
- **API-key auth** — every `/api/**` route requires a valid `X-API-Key` header (same pattern as Day 2), compared in constant time. No sessions, no cookies.
- **Rate limiting** — 100 expense writes per IP per minute, 429 in RFC 7807 shape.
- **RFC 7807 errors** — every error is a Problem Detail with `type`, `title`, `status`, `detail`, `instance`; validation errors list the offending fields.
- **Swagger UI** at `/swagger-ui.html`, health at `/actuator/health`.
- **Default categories** — on first start the app seeds Food, Transport, Rent, Study, Entertainment, Health, Shopping and Other with sensible monthly budgets (editable or removable afterwards).

## Quick start

```bash
# Build and test (needs Java 17)
mvn test

# Run (H2 in-memory database)
mvn spring-boot:run
# or: java -jar target/expense-tracker-1.0.0.jar
```

The API listens on `http://localhost:8080`. The dev API key is
`dev-secret-key-change-me` — set `APP_API_KEY` to change it.

### Frontend

```bash
cd frontend
npm install
npm run dev     # dashboard on http://localhost:5173, API proxied to :8080
npm run build   # production build into frontend/dist
```

### Docker (Postgres)

```bash
docker compose up
# App on :8080 with Postgres on :5432
```

### Production

Use the `prod` profile with Postgres:

```bash
APP_API_KEY=<long-random-key> \
DATABASE_URL=jdbc:postgresql://<host>:5432/expense \
DATABASE_USER=expense \
DATABASE_PASSWORD=<secret> \
SPRING_PROFILES_ACTIVE=prod \
java -jar target/expense-tracker-1.0.0.jar
```

## API

All endpoints except docs/health require `X-API-Key: <key>`.

### Categories

```bash
# List (alphabetical) / create
curl http://localhost:8080/api/v1/categories -H "X-API-Key: dev-secret-key-change-me"
curl -X POST http://localhost:8080/api/v1/categories \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{"name":"Food","color":"#e76f51","icon":"food","monthlyBudget":10000}'

# Update / delete (delete fails with 409 while the category has expenses)
curl -X PUT http://localhost:8080/api/v1/categories/<id> \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{"name":"Food","color":"#e76f51","icon":"food","monthlyBudget":12000}'
curl -X DELETE http://localhost:8080/api/v1/categories/<id> \
  -H "X-API-Key: dev-secret-key-change-me"
```

Duplicate names (case-insensitive) → `400`. Bad colour (must be `#rrggbb`) → `400`.

### Expenses

```bash
# Create (201)
curl -X POST http://localhost:8080/api/v1/expenses \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 250.50,
    "description": "Lunch at the mess",
    "date": "2026-12-10",
    "categoryId": "<category-id>",
    "paymentMethod": "CASH",
    "notes": "with friends"
  }'

# Get one / list (newest first; filter by category and/or date range)
curl http://localhost:8080/api/v1/expenses/<id> -H "X-API-Key: dev-secret-key-change-me"
curl "http://localhost:8080/api/v1/expenses?categoryId=<id>&from=2026-12-01&to=2026-12-31" \
  -H "X-API-Key: dev-secret-key-change-me"

# Update / delete
curl -X PUT http://localhost:8080/api/v1/expenses/<id> \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{ "amount": 300, "description": "Lunch", "date": "2026-12-11",
        "categoryId": "<category-id>", "paymentMethod": "ONLINE" }'
curl -X DELETE http://localhost:8080/api/v1/expenses/<id> \
  -H "X-API-Key: dev-secret-key-change-me"
```

Zero or negative amount, a future date, or an unknown category → `400` / `404`.
Missing/invalid API key → `401`.

### Monthly summary

```bash
# Defaults to the current month when year/month are omitted
curl "http://localhost:8080/api/v1/summary/monthly?year=2026&month=12" \
  -H "X-API-Key: dev-secret-key-change-me"
```

```json
{
  "year": 2026,
  "month": 12,
  "totalSpent": 1050.00,
  "expenseCount": 2,
  "averagePerDay": 33.87,
  "topCategory": "Food",
  "byCategory": [
    {
      "categoryId": "...",
      "categoryName": "Food",
      "color": "#e76f51",
      "total": 1050.00,
      "budget": 10000,
      "percentUsed": 10.50,
      "alertLevel": "OK",
      "expenseCount": 2
    }
  ],
  "dailyTotals": [
    { "date": "2026-12-01", "total": 0.00 },
    { "date": "2026-12-02", "total": 0.00 }
  ]
}
```

### Budget alerts

```bash
curl "http://localhost:8080/api/v1/summary/budgets?year=2026&month=12" \
  -H "X-API-Key: dev-secret-key-change-me"
```

```json
[
  {
    "categoryId": "...",
    "categoryName": "Food",
    "budget": 10000,
    "spent": 9000.00,
    "remaining": 1000.00,
    "percentUsed": 90.00,
    "level": "WARNING",
    "message": "Almost at budget for Food: spent 9000.00 of 10000 (90.00% used)."
  }
]
```

### CSV export

```bash
# Whole month, or a custom range with from/to (YYYY-MM-DD)
curl "http://localhost:8080/api/v1/expenses/export?year=2026&month=12" \
  -H "X-API-Key: dev-secret-key-change-me" -o expenses-december.csv
```

Returns `text/csv` with a `Content-Disposition: attachment` header:

```csv
date,description,category,amount,payment_method,notes
2026-12-20,Weekly groceries,Food,800.00,CASH,
2026-12-21,Lunch,Food,250.00,ONLINE,
```

## Configuration

| Property | Default | Meaning |
|---|---|---|
| `APP_API_KEY` | `dev-secret-key-change-me` | API key clients send in `X-API-Key` |
| `EXPENSE_BUDGET_WARNING_PERCENT` | `80` | Budget usage % that triggers WARNING |
| `EXPENSE_RATE_LIMIT_PER_MINUTE` | `100` | Expense writes per IP per minute |
| `EXPENSE_SEED_DEFAULT_CATEGORIES` | `true` | Seed the 8 default categories on first start |

## Project structure

```
src/main/java/com/taimoor/expense/
├── ExpenseApplication.java
├── config/          # properties, default-category seeder, security, OpenAPI
├── security/        # X-API-Key authentication filter
├── filter/          # request-id + rate-limit filters
├── model/           # Expense, Category, PaymentMethod
├── repository/      # Spring Data JPA repositories (incl. monthly aggregates)
├── service/         # expenses, categories, summaries/alerts, CSV export
├── dto/             # request/response records
├── controller/      # REST endpoints
└── exception/       # RFC 7807 global error handling
frontend/
├── src/
│   ├── App.jsx            # dashboard: cards, month picker, CSV export
│   ├── api.js             # API client (X-API-Key header)
│   └── components/        # ExpenseForm, ExpenseList, MonthlyCharts, BudgetAlerts
├── package.json
└── vite.config.js         # dev proxy /api -> localhost:8080
```

## Tests

```bash
mvn test
```

Tests cover expense and category rules (duplicate names, deleting a
category that still has expenses, amount rounding), summary math
(totals, per-category percentages, zero-filled daily series, budget
alert boundaries at 80% and 100%), CSV output (including quoting of
commas and quotes), rate limiting, and every controller (auth,
validation, happy paths) via MockMvc. The frontend build is verified
separately (`cd frontend && npm run build`) and in CI.

## Screenshots

<!-- Add screenshots of the dashboard here after running the frontend:
     - Dashboard overview (summary cards + charts)
     - Budget alerts
     - Add-expense form
-->

## License

MIT — see [LICENSE](LICENSE).
