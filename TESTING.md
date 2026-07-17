# Smart Finance Predictor — Testing Reference

## 1. Prerequisites

- Java 21 and Maven installed
- MySQL running on port 3306 (`smart_finance_db` schema created)
- Application started: `mvn spring-boot:run`
- Postman (or any REST client)

---

## 2. Authentication Tests

### 2.1 Register
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username":  "john_doe",
  "email":     "john@example.com",
  "password":  "Password@123",
  "firstName": "John",
  "lastName":  "Doe",
  "currency":  "USD"
}
Expected: 200 OK  →  { "message": "User registered successfully!", "success": true }
```

### 2.2 Login
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "Password@123"
}
Expected: 200 OK  →  { "token": "eyJ...", "type": "Bearer", ... }
```

> Copy the returned **token** and add it to all subsequent requests as:
> `Authorization: Bearer <token>`

---

## 3. Dashboard Test

```
GET http://localhost:8080/api/dashboard
Authorization: Bearer <token>

Expected: 200 OK  →  { "totalIncome": 0, "healthScore": 50.0, ... }
```

---

## 4. Income Tests

### Add Income
```
POST http://localhost:8080/api/income
Authorization: Bearer <token>
Content-Type: application/json

{
  "title":       "Monthly Salary",
  "amount":      75000.00,
  "category":    "SALARY",
  "incomeDate":  "2026-07-01",
  "description": "July salary"
}
Expected: 200 OK  →  Income object with id
```

### Get All Income (paginated)
```
GET http://localhost:8080/api/income?page=0&size=10
Authorization: Bearer <token>
Expected: 200 OK  →  Page<IncomeResponse>
```

### Search
```
GET http://localhost:8080/api/income/search?title=salary
Authorization: Bearer <token>
```

### Filter by Category
```
GET http://localhost:8080/api/income/filter/category?category=SALARY
Authorization: Bearer <token>
```

### Update Income
```
PUT http://localhost:8080/api/income/{id}
Authorization: Bearer <token>
Content-Type: application/json

{ "title": "Updated Salary", "amount": 80000.00, "category": "SALARY", "incomeDate": "2026-07-01" }
```

### Delete Income
```
DELETE http://localhost:8080/api/income/{id}
Authorization: Bearer <token>
Expected: 200 OK  →  { "message": "Income deleted successfully" }
```

---

## 5. Expense Tests

### Add Expense
```
POST http://localhost:8080/api/expense
Authorization: Bearer <token>
Content-Type: application/json

{
  "title":       "Grocery Shopping",
  "amount":      3500.00,
  "category":    "FOOD",
  "expenseDate": "2026-07-05",
  "description": "Weekly groceries"
}
Expected: 200 OK  →  Expense object with id
```

### Update / Delete work the same as Income above.

---

## 6. Budget Tests

### Create Budget
```
POST http://localhost:8080/api/budget
Authorization: Bearer <token>
Content-Type: application/json

{ "category": "FOOD", "limitAmount": 10000, "month": 7, "year": 2026 }
Expected: 200 OK  →  BudgetResponse with spentAmount & status
```

### Duplicate Budget Check
```
POST the same payload again
Expected: 400 Bad Request  →  "Budget already exists for this category in the specified month."
```

### Get Current Month Budgets
```
GET http://localhost:8080/api/budget/current
Authorization: Bearer <token>
```

---

## 7. Prediction Tests

### Generate Prediction
```
POST http://localhost:8080/api/prediction/generate?targetMonth=8&targetYear=2026
Authorization: Bearer <token>
Expected: 200 OK  →  PredictionResponse with predictedExpense, predictedIncome
```

### View History
```
GET http://localhost:8080/api/prediction/history
Authorization: Bearer <token>
```

---

## 8. Reports Test

### Download PDF
```
GET http://localhost:8080/api/reports/monthly?month=7&year=2026
Authorization: Bearer <token>
Expected: 200 OK  →  application/pdf binary (auto-downloaded from UI)
```

---

## 9. Validation Error Tests

### Missing Required Fields
```
POST http://localhost:8080/api/income
Authorization: Bearer <token>
Content-Type: application/json

{}
Expected: 400 Bad Request  →  { "title": "Title is required", "amount": "Amount is required", ... }
```

### Invalid Expense Category
```
POST http://localhost:8080/api/expense  (with "category": "GAMES")
Expected: 400 Bad Request  →  { "category": "Invalid expense category" }
```

---

## 10. Frontend Smoke Tests

| URL | Expected |
|-----|----------|
| `http://localhost:8080/` | Landing page loads |
| `http://localhost:8080/login.html` | Login form loads |
| `http://localhost:8080/register.html` | Register form loads |
| `http://localhost:8080/dashboard.html` | Redirects to login if no token |
| After login → dashboard | Cards load with real data |
| Add Income → refresh | New row appears in table |
| Add Expense → Budget page | Budget `spentAmount` updates |
| Prediction page → click Predict | Result card appears |
| Reports page → Download PDF | PDF file downloads |
