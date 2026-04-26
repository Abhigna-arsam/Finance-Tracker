# FinTrack — REST API Documentation

Base URL: `http://localhost:8080/api`

All protected endpoints require:
```
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

All responses follow this envelope:
```json
{
  "success": true | false,
  "message": "Optional message",
  "data": { ... },
  "timestamp": "2024-01-15T10:30:00"
}
```

---

## 🔐 Auth Endpoints

### POST /auth/signup
Register a new user.

**Request body:**
```json
{
  "fullName": "John Doe",
  "email": "john@example.com",
  "password": "secret123"
}
```

**Response 201:**
```json
{
  "success": true,
  "message": "Account created successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "email": "john@example.com",
    "fullName": "John Doe",
    "userId": 1
  }
}
```

**Errors:**
- `400` — Email already registered / Validation failure

---

### POST /auth/login
Authenticate and obtain a JWT.

**Request body:**
```json
{
  "email": "john@example.com",
  "password": "secret123"
}
```

**Response 200:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "email": "john@example.com",
    "fullName": "John Doe",
    "userId": 1
  }
}
```

**Errors:**
- `401` — Invalid email or password

---

## 📊 Dashboard

### GET /dashboard
Returns aggregated financial summary for the authenticated user.

**Response 200:**
```json
{
  "success": true,
  "data": {
    "totalBalance": 45000.00,
    "totalIncome": 80000.00,
    "totalExpense": 35000.00,
    "recentIncomes": [
      { "id": 3, "amount": 50000.00, "source": "Salary", "date": "2024-01-01", "description": "January salary", "createdAt": "..." }
    ],
    "recentExpenses": [
      { "id": 7, "amount": 1200.00, "category": "Food & Dining", "date": "2024-01-10", "description": "Lunch", "createdAt": "..." }
    ],
    "expenseByCategory": {
      "Food & Dining": 8500.00,
      "Transportation": 4200.00,
      "Shopping": 6300.00
    },
    "monthlyData": [
      { "month": "Aug 2024", "income": 50000.00, "expense": 18000.00 },
      { "month": "Sep 2024", "income": 52000.00, "expense": 21000.00 }
    ]
  }
}
```

---

## 💵 Income Endpoints

### GET /incomes
List all incomes for the current user, sorted by date descending.

**Response 200:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "amount": 50000.00,
      "source": "Salary",
      "date": "2024-01-01",
      "description": "Monthly salary",
      "createdAt": "2024-01-01T09:00:00"
    }
  ]
}
```

---

### POST /incomes
Add a new income record.

**Request body:**
```json
{
  "amount": 50000.00,
  "source": "Salary",
  "date": "2024-01-01",
  "description": "January salary"
}
```

**Field rules:**
| Field       | Type    | Required | Constraints        |
|-------------|---------|----------|--------------------|
| amount      | decimal | ✅       | Must be > 0        |
| source      | string  | ✅       | Non-blank          |
| date        | string  | ✅       | ISO 8601 (YYYY-MM-DD) |
| description | string  | ❌       | Max 500 chars      |

**Response 201:**
```json
{
  "success": true,
  "message": "Income added successfully",
  "data": { "id": 5, "amount": 50000.00, "source": "Salary", ... }
}
```

**Errors:**
- `400` — Validation failure (field-level errors in `data` map)

---

### DELETE /incomes/{id}
Delete an income record owned by the current user.

**Response 200:**
```json
{ "success": true, "message": "Income deleted successfully" }
```

**Errors:**
- `401` — Income belongs to a different user

---

## 💸 Expense Endpoints

### GET /expenses
List all expenses for the current user, sorted by date descending.

**Response 200:**
```json
{
  "success": true,
  "data": [
    {
      "id": 2,
      "amount": 1500.00,
      "category": "Food & Dining",
      "date": "2024-01-10",
      "description": "Team lunch",
      "createdAt": "2024-01-10T13:00:00"
    }
  ]
}
```

---

### POST /expenses
Add a new expense record.

**Request body:**
```json
{
  "amount": 1500.00,
  "category": "Food & Dining",
  "date": "2024-01-10",
  "description": "Team lunch"
}
```

**Valid categories:**
Food & Dining, Transportation, Shopping, Entertainment, Healthcare, Education, Utilities, Rent & Housing, Travel, Fitness, Personal Care, Investments, Gifts & Donations, Other

**Response 201:**
```json
{
  "success": true,
  "message": "Expense added successfully",
  "data": { "id": 8, "amount": 1500.00, "category": "Food & Dining", ... }
}
```

---

### DELETE /expenses/{id}
Delete an expense record owned by the current user.

**Response 200:**
```json
{ "success": true, "message": "Expense deleted successfully" }
```

---

## 📁 Report / Export Endpoints

### GET /reports/income/export
Download income data as an Excel (.xlsx) file.

**Response:** Binary file stream
- Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- Content-Disposition: `attachment; filename=income-report.xlsx`

---

### GET /reports/expense/export
Download expense data as an Excel (.xlsx) file.

**Response:** Binary file stream
- Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- Content-Disposition: `attachment; filename=expense-report.xlsx`

---

## ⚠️ Error Response Format

```json
{
  "success": false,
  "message": "Human-readable error description",
  "timestamp": "2024-01-15T10:30:00"
}
```

**Validation error (400):**
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "amount": "Amount must be positive",
    "source": "Source is required"
  }
}
```

**HTTP Status codes used:**
| Code | Meaning                        |
|------|-------------------------------|
| 200  | OK                            |
| 201  | Created                       |
| 400  | Bad Request / Validation      |
| 401  | Unauthorized / JWT invalid    |
| 404  | Resource not found            |
| 500  | Internal server error         |
