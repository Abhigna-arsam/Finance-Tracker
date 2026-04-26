# 💰 FinTrack — Personal Finance Tracker

A full-stack personal finance management application built with **React** (frontend) and **Spring Boot** (backend), using **MySQL** for persistence, **JWT** for secure authentication, and **Google Gemini AI** for intelligent financial insights.

---

## 📸 Features

### Core Features
- 🔐 Secure signup & login with JWT + BCrypt
- 🔑 Forgot Password with OTP verification flow
- 📊 Dashboard with balance, income & expense summaries
- 💵 Income management with source tracking
- 💸 Expense management with category-based tracking
- 📈 Interactive charts — Bar, Pie, and Line
- 📥 Excel export for income & expense reports
- 🎨 Dark-mode UI, fully responsive
- 🗂️ Category filter on Expenses page
- 🗑️ Hover-to-reveal delete UX

### 🤖 AI & Query System
- **Hybrid Query Processing** — Automatic routing between:
  - **Deterministic Mode**: Rule-based calculations for precise spending/income queries
  - **AI Mode**: Google Gemini AI for personalized financial advice
- **Smart Intent Classification** — Natural language understanding with fallback logic
- **Financial Data Fetching** — Automatic income/expense summaries for AI context
- **Configurable AI** — Enable/disable Gemini API with fallback responses
- **OTP Verification** — Secure password reset flow

---

## 🗂️ Project Structure

```
finance-tracker/
├── backend/                         # Spring Boot application
│   └── src/main/java/com/financetracker/
│       ├── config/                  # Security config, CORS, CurrentUserResolver
│       ├── controller/              # REST controllers (Auth, Income, Expense, Dashboard, Query, Report)
│       ├── dto/                     # Request/Response DTOs, ApiResponse wrapper, QueryDto
│       ├── entity/                  # JPA entities (User, Income, Expense)
│       ├── exception/               # Custom exceptions + GlobalExceptionHandler
│       ├── repository/              # Spring Data JPA repositories
│       ├── security/                # JWT utils, AuthTokenFilter, UserDetailsServiceImpl
│       └── service/                 # Business logic services
│           ├── QueryService         # Hybrid query routing (deterministic + AI)
│           ├── QueryClassifier      # Intent parsing & category detection
│           ├── AiService            # Gemini API integration with fallback
│           ├── AuthService          # JWT + password management
│           ├── IncomeService        # Income CRUD operations
│           ├── ExpenseService       # Expense CRUD operations
│           └── ReportService        # Excel export
│
├── frontend/                        # React application
│   └── src/
│       ├── components/
│       │   ├── ai/                  # FinanceQueryBox (AI query interface)
│       │   ├── charts/              # BarChart, PieChart, LineChart (Recharts)
│       │   ├── common/              # StatCard, ProtectedRoute, Modal, Button
│       │   └── layout/              # Sidebar, Header
│       ├── context/                 # AuthContext (global auth state)
│       ├── pages/                   # LoginPage, SignupPage, ForgotPasswordPage, DashboardPage, IncomePage, ExpensePage
│       ├── services/                # Axios API calls (authService, financeService)
│       └── utils/                   # formatters, constants
│
└── docs/
    ├── schema.sql                   # MySQL DDL
    ├── API_DOCS.md                  # Full REST API reference
    └── README.md                    # This file
```

---

## ⚙️ Prerequisites

| Tool        | Version     |
|-------------|-------------|
| Java        | 17+         |
| Maven       | 3.8+        |
| Node.js     | 18+         |
| npm         | 9+          |
| MySQL       | 8.0+        |

### Optional
- **Google Gemini API Key** — For AI-powered financial insights (free tier available)
- **SMTP Configuration** — For forgot password OTP emails

---

## 🚀 Setup & Run

### Step 1 — MySQL Setup

```sql
-- Option A: Let Spring Boot auto-create (recommended)
-- Just create the database:
CREATE DATABASE finance_tracker;

-- Option B: Run the full schema manually
-- source docs/schema.sql
```

### Step 2 — Backend (Spring Boot)

```bash
cd backend

# Configure credentials in application.properties:
#   spring.datasource.username=root
#   spring.datasource.password=yourpassword

# Build and run
mvn clean install -DskipTests
mvn spring-boot:run

# Backend starts at http://localhost:9090
```

> **Note:** On first run `ddl-auto=update` auto-creates all tables. No manual migration needed.

### Step 3 — Frontend (React)

```bash
cd frontend

# Install dependencies
npm install

# (Optional) Override API base URL in .env:
# REACT_APP_API_BASE_URL=http://localhost:9090/api

# Start development server
npm start

# Frontend starts at http://localhost:3000
```

### Step 4 — Open the App

Visit `http://localhost:3000` → Create an account → Start tracking!

---

## 🔑 Configuration

### Backend (`application.properties`)

#### Database
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finance_tracker
spring.datasource.username=root
spring.datasource.password=Abhigna@123
```

#### JWT
```properties
app.jwt.secret=QHZ9fvHxbdXR/LuPki5M9PwKd/Yp97LFJlqkBZXuNx0=
app.jwt.expiration=86400000  # 24 hours in milliseconds
```

#### CORS
```properties
app.cors.allowed-origins=http://localhost:3000
```

#### AI Configuration (Gemini)
```properties
# Enable/disable AI mode (fallback always available)
gemini.api.enabled=false

# Your Google Gemini API key (free tier available)
gemini.api.key=YOUR_GEMINI_API_KEY

# Gemini API endpoint
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent
```

#### SMTP (for forgot password OTP)
```properties
# Email configuration for OTP delivery
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

### Frontend (`.env`)
```env
REACT_APP_API_BASE_URL=http://localhost:9090/api
```

---

## 🤖 AI & Query System

### How It Works

1. **User submits query** → "How much did I spend on education this month?"

2. **QueryService routes to two paths:**
   - **Deterministic Path**: If intent is expense/income/category-based → Rule-based calculation
   - **AI Path**: If intent is advice/suggestions → Gemini AI with financial context

3. **AI Mode includes:**
   - User's total income & expenses (this period)
   - Category breakdown (highest spending category)
   - Personalized financial advice

4. **Fallback Logic:**
   - If AI is disabled → Returns data-driven fallback response
   - If API fails → Returns fallback response with category insights

### Example Responses

**Deterministic (Precise Calculation)**
```
"You spent ₹4400.00 on Education this month."
```

**AI Mode (Personalized Advice)**
```
"You're spending ₹8000 while earning ₹10000. Your highest expense is Education (₹4000). Try reducing this by 10% to save ₹400/month."
```

**Fallback (No API)**
```
"Your expenses exceed income. Your highest spending is Education. Consider reducing this category."
```

---

## 🔑 Forgot Password Flow

### 3-Step OTP Verification

1. **Email Entry** → User enters email address
2. **OTP Verification** → 6-digit OTP sent to email with 60s resend timer
3. **Password Reset** → New password confirmation with validation

**Features:**
- ✅ Secure OTP delivery via SMTP
- ✅ 60-second countdown before resend
- ✅ Auto-focus between OTP fields
- ✅ Password strength validation
- ✅ Success redirect to login

---

## 🏗️ Production Build

### Backend JAR

```bash
cd backend

# Build with all tests
mvn clean package

# Run with production config
java -jar target/finance-tracker-1.0.0.jar \
  --server.port=8080 \
  --spring.datasource.url=jdbc:mysql://prod-host:3306/finance_tracker \
  --spring.datasource.username=$DB_USER \
  --spring.datasource.password=$DB_PASS \
  --app.jwt.secret=$JWT_SECRET \
  --gemini.api.enabled=true \
  --gemini.api.key=$GEMINI_KEY
```

### Frontend Static Build

```bash
cd frontend

# Production build
REACT_APP_API_BASE_URL=https://your-api-domain.com/api npm run build

# Deploy the /build folder to:
# - Netlify (recommended)
# - AWS S3 + CloudFront
# - Vercel
# - Any static hosting
```

---

## 🔒 Security Notes

- Passwords are hashed with **BCrypt** (strength 10)
- JWT tokens expire after **24 hours** (configurable)
- CORS locked to `http://localhost:3000` — update for production
- OTP tokens have **5-minute expiry** (configurable)
- All `/api/**` endpoints require Bearer token (except `/api/auth/**`)
- Users only access/delete their own records (enforced at service layer)
- AI API key never exposed to frontend

---

## 📊 Tech Stack

| Layer       | Technology                              |
|-------------|----------------------------------------|
| Frontend    | React 18, React Router 6, Axios        |
| Charts      | Recharts                               |
| Styling     | Custom CSS Variables (dark theme)      |
| Backend     | Spring Boot 3.2, Spring Security 6     |
| ORM         | Spring Data JPA / Hibernate            |
| Database    | MySQL 8                                |
| Auth        | JWT (jjwt 0.11.5) + BCrypt            |
| AI          | Google Gemini API                      |
| Excel       | Apache POI 5.2                         |
| Testing     | JUnit 5, Mockito                       |
| Build       | Maven (backend), Create React App (frontend) |

---

## 🧪 Test Credentials

After initial setup:

| Field    | Value              |
|----------|--------------------|
| Email    | demo@fintrack.com  |
| Password | password123        |

---

## 🐛 Troubleshooting

**CORS errors in browser**
→ Ensure `app.cors.allowed-origins=http://localhost:3000` in `application.properties`
→ Ensure backend is running on port 9090

**JWT 401 after page refresh**
→ Token is stored in `localStorage` — clearing browser storage will log you out

**MySQL connection refused**
→ Check MySQL is running: `mysql -u root -p` to verify credentials

**Port conflicts**
→ Backend: change `server.port=8081` in `application.properties`
→ Frontend: `PORT=3001 npm start`

**AI mode returns 404**
→ Check `gemini.api.enabled=false` in `application.properties`
→ Fallback response will be used instead
→ To enable: set `gemini.api.enabled=true` and add valid `gemini.api.key`

**Forgot password OTP not received**
→ Verify SMTP configuration in `application.properties`
→ Check email spam folder
→ For Gmail: use app-specific password (not regular password)

---

## 📈 Performance Optimization Tips

- Use database indexes on `user_id`, `category`, `date` columns
- Enable Redis caching for category summaries
- Implement query result caching (5-min TTL)
- Use database connection pooling (HikariCP)
- Compress API responses with gzip

---

## 📝 API Endpoints

See [API_DOCS.md](API_DOCS.md) for complete REST API reference including:
- Authentication endpoints
- Query (AI) endpoints
- Income/Expense CRUD
- Dashboard summaries
- Report generation

---

## 📧 Support & Issues

For bugs or questions, please check:
1. Browser console for error messages
2. Backend logs: `target/logs/` or console output
3. MySQL connection & user creation
4. Firewall/Port access

---

## 📄 License

This project is open source and available under the MIT License.

---

**Built with ❤️ using React, Spring Boot & MySQL**
