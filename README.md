# Bank Transfer Service

REST service for internal money transfers between bank accounts.

---

## Features

- Transfer money between accounts
- Validate business rules:
    - sufficient balance
    - active account status
    - different source and destination accounts
- Save transactions with status `SUCCESS` / `FAILED`
- Get account statement
- Filter statement by date range
- Pagination support
- PostgreSQL integration
- Docker support

---

## Technologies

- Java 17
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Docker / Docker Compose

---

## Run with Docker

```bash
docker compose up --build
```

Application will start on:

```
http://localhost:8080
```

---

## API Endpoints

### Transfer money

```
POST /api/transfers
```

Example request:

```json
{
  "fromAccount": "ACC1001",
  "toAccount": "ACC1002",
  "amount": 100.00
}
```

---

### Get account statement

```
GET /api/accounts/{accountNumber}/statement
```

Example:

```
/api/accounts/ACC1001/statement?from=2026-03-01&to=2026-03-31&page=0&size=10
```

---

## Test data

Initial accounts are inserted automatically from `data.sql`.

Available accounts:

```
ACC1001
ACC1002
ACC1003
ACC1004
```

---

## SQL tasks

SQL queries are provided in:

```
queries.sql
```