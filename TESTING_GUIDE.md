# Banking Simulator - Testing & Verification Guide

## 🚀 Quick Start

### Prerequisites
- Java 17+ installed
- Maven 3.8+ installed
- Node.js 18+ and npm installed
- MySQL running (or using H2 in-memory database)

### Start Backend (Spring Boot)
```bash
cd banking-simulator
mvn spring-boot:run
# Backend runs on http://localhost:8080
```

### Start Frontend (Vite)
```bash
cd banking-simulator/frontend
npm run dev
# Frontend runs on http://localhost:5173
```

---

## 📋 Test Scenarios

### 1. Authentication Flow
**Purpose:** Verify user registration and login

**Steps:**
1. Open http://localhost:5173 (auto-redirects to /login)
2. Click "Don't have an account? Register"
3. Complete registration form:
   - Username: `testuser` (min 3 chars)
   - Email: `test@example.com` (valid email format)
   - Password: `password123` (min 6 chars)
   - Confirm Password: `password123` (must match)
4. Click "Create Account"
5. Expected: Success toast, redirect to login page
6. Login with credentials:
   - Username: `testuser`
   - Password: `password123`
7. Expected: Success, redirect to dashboard

**Validation Points:**
- ✓ Form validation works (email regex, password match, min lengths)
- ✓ Error messages display for invalid inputs
- ✓ Loading spinner shows while submitting
- ✓ Successful registration redirects to login
- ✓ JWT token stored in localStorage
- ✓ User object stored in localStorage

---

### 2. Dashboard Functionality
**Purpose:** Verify dashboard displays account statistics

**Steps:**
1. After login, verify dashboard loads
2. Check that:
   - Account selector shows available accounts
   - Statistics cards display:
     - Total Transactions
     - Total Deposits (₹)
     - Total Withdrawals (₹)
     - Failed Transactions (count)
   - Recent transactions table shows transactions with:
     - Type (DEPOSIT/WITHDRAWAL)
     - Amount (formatted with ₹)
     - Status (with color coding: green=SUCCESS, red=FAILED, yellow=PENDING)
     - Timestamp (formatted date)
3. Select different accounts from dropdown
4. Verify stats update for selected account

**Validation Points:**
- ✓ Account selector loads all user accounts
- ✓ Statistics cards display correct aggregated data
- ✓ Recent transactions table shows properly formatted data
- ✓ Status colors are correctly applied
- ✓ Changing account refreshes dashboard data

---

### 3. Transactions (Deposit/Withdraw)
**Purpose:** Verify transaction operations and history

**Steps:**
1. Click "Transactions" in sidebar
2. Select an account from dropdown
3. Verify account balance shows at top
4. **Test Deposit:**
   - Click "Deposit" tab
   - Enter amount (e.g., 1000)
   - Enter description (optional, e.g., "Salary")
   - Click submit
   - Expected: Success toast, balance updates, transaction appears in history
5. **Test Withdraw:**
   - Click "Withdraw" tab
   - Enter amount (less than current balance)
   - Enter description (optional)
   - Click submit
   - Expected: Success toast, balance updates
6. **Test Quick Presets:**
   - Click preset amount buttons (₹100, ₹500, ₹1000, ₹5000)
   - Verify amount field updates
7. **Test Validation:**
   - Try to withdraw more than balance
   - Expected: Error message displays
8. Verify transaction history sidebar shows:
   - Latest transactions first
   - Amount with +/- prefix
   - Status badge
   - Description and time

**Validation Points:**
- ✓ Deposit increases balance
- ✓ Withdraw decreases balance
- ✓ Balance validation prevents over-withdrawal
- ✓ Quick presets populate amount field
- ✓ Transaction history updates in real-time
- ✓ Status badges show correct color coding
- ✓ Toast notifications confirm actions

---

### 4. Alerts System (Real-time Polling)
**Purpose:** Verify alert display and real-time updates

**Steps:**
1. Click "Alerts" in sidebar
2. Verify page loads with:
   - Statistics cards (Total Alerts, Unread, Read)
   - Filter buttons (All, Unread, Read)
   - List of alerts with:
     - Dynamic icon (red=low balance, yellow=large transaction, blue=other)
     - Left border color (blue=read, red=unread)
     - Message text
     - Formatted timestamp
     - "Mark as Read" button (only for unread)
     - "Remove" button

3. **Test Filtering:**
   - Click "Unread" filter
   - Verify only unread alerts show
   - Click "Read" filter
   - Verify only read alerts show
   - Click "All" filter
   - Verify all alerts show

4. **Test Mark as Read:**
   - Click "Mark as Read" on unread alert
   - Expected: Alert moves to read, button disappears
   - Statistics update

5. **Test Polling:**
   - Perform a transaction (deposit/withdraw)
   - Wait up to 15 seconds
   - Expected: New alert appears automatically without page refresh
   - Statistics card counts update

6. **Test Delete:**
   - Click "Remove" button on alert
   - Expected: Alert disappears, count decreases

**Validation Points:**
- ✓ Alerts display without manual page refresh
- ✓ Real-time polling updates every 15 seconds
- ✓ Filter buttons work correctly
- ✓ Mark as read button toggles alert state
- ✓ Delete removes alert
- ✓ Statistics cards show correct totals
- ✓ Icon classification matches alert type

---

### 5. Reports & Analytics
**Purpose:** Verify financial reports and charts

**Steps:**
1. Click "Reports" in sidebar
2. Verify page loads with:
   - Filter panel (Account, From Date, To Date, Type)
   - Generate Report button
   - Statistics cards (Total Transactions, Total Deposits, Withdrawals, Net Amount)

3. **Test Filtering:**
   - Select an account from dropdown
   - Set date range (From Date and To Date)
   - Select transaction type (All/Deposit/Withdraw)
   - Click "Generate Report"
   - Expected: Report data loads, charts update

4. **Verify Charts:**
   - **Bar Chart (Deposit vs Withdrawal):**
     - Shows two bars: Deposits (green) and Withdrawals (red)
     - Y-axis shows amount
     - Hover shows exact values
   
   - **Pie Chart (Transaction Status):**
     - Shows Success (green) and Failed (red) slices
     - Labels show counts
     - Hover shows exact values

5. **Verify Transaction Table:**
   - Shows all filtered transactions with:
     - ID, Type, Amount, Status, Date columns
     - Amount color-coded (green for deposits, red for withdrawals)
     - Status badge (Success/Failed/Pending)
     - Formatted date and time

6. **Test CSV Export (UI Ready):**
   - Click "Export CSV" button
   - UI button visible and clickable

**Validation Points:**
- ✓ Charts render correctly with Recharts
- ✓ Filter options work independently and combined
- ✓ Report updates when filters change
- ✓ Statistics calculate correctly for filtered data
- ✓ Table displays detailed transactions
- ✓ Amount formatting includes ₹ symbol
- ✓ Date formatting uses Indian locale

---

### 6. Navigation & Layout
**Purpose:** Verify responsive layout and navigation

**Steps:**
1. **Test Navbar:**
   - User name displays in top right
   - Notification bell icon visible
   - Click user dropdown menu
   - Logout option visible and clickable
   - Click logout
   - Expected: Redirect to login, localStorage cleared

2. **Test Sidebar (Desktop):**
   - Sidebar visible on desktop
   - All menu items visible:
     - Dashboard
     - Transactions
     - Reports
     - Alerts
   - Active route highlighted (blue gradient)
   - Click each menu item
   - Verify correct page loads

3. **Test Sidebar (Mobile):**
   - Resize browser to mobile size (<768px)
   - Hamburger menu appears
   - Click hamburger
   - Sidebar slides out with overlay
   - Click menu item
   - Sidebar closes automatically
   - Page content loaded

4. **Test Responsive Design:**
   - Test on different screen sizes:
     - Mobile: 375px
     - Tablet: 768px
     - Desktop: 1920px
   - Verify layouts adapt properly
   - No horizontal scrolling
   - Touch-friendly buttons

**Validation Points:**
- ✓ Navbar displays user info
- ✓ Logout works and clears tokens
- ✓ Sidebar navigation loads correct pages
- ✓ Active route highlighting works
- ✓ Mobile hamburger menu appears and functions
- ✓ Responsive layout adapts to screen size
- ✓ All pages display correctly on mobile

---

### 7. Error Handling & Edge Cases
**Purpose:** Verify application handles errors gracefully

**Steps:**
1. **Test 401 Unauthorized:**
   - Manually clear token from localStorage
   - Refresh page or navigate
   - Expected: Auto-redirect to login

2. **Test Network Error:**
   - Close backend server
   - Try to perform action (e.g., deposit)
   - Expected: Error toast displays

3. **Test Empty States:**
   - Go to Reports with no transactions
   - Expected: "No transactions to display" message
   - Go to Alerts on new account
   - Expected: Empty state message

4. **Test Form Validation:**
   - Enter invalid email on register
   - Expected: Error message appears
   - Passwords don't match
   - Expected: "Passwords do not match" error
   - Insufficient balance
   - Expected: "Insufficient balance" error message

5. **Test Loading States:**
   - Perform any async action (login, transaction, filter report)
   - Expected: Loading spinner shows during operation
   - Button disabled while loading

**Validation Points:**
- ✓ 401 errors trigger auto-logout
- ✓ Network errors show user-friendly messages
- ✓ Empty states display helpful messages
- ✓ Form validation prevents invalid submissions
- ✓ Loading states prevent duplicate submissions
- ✓ Error toasts display clearly

---

## 🔍 API Testing (Backend)

### Using Postman or cURL

**1. Register User**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123",
    "email": "test@example.com"
  }'

# Expected Response:
{
  "status": "success",
  "code": 201,
  "message": "User registered successfully",
  "data": { "id": 1, "username": "testuser", "email": "test@example.com" },
  "timestamp": "2026-04-03T10:00:00"
}
```

**2. Login**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'

# Expected Response:
{
  "status": "success",
  "code": 200,
  "message": "Login successful",
  "data": { "token": "eyJhbGc..." },
  "timestamp": "2026-04-03T10:00:00"
}
```

**3. Get Accounts (with JWT)**
```bash
curl -X GET http://localhost:8080/api/accounts \
  -H "Authorization: Bearer <token>"

# Expected Response:
{
  "status": "success",
  "code": 200,
  "message": "Accounts retrieved",
  "data": [
    { "id": 1, "accountNumber": "ACC001", "balance": 5000, "holderName": "Test User" }
  ]
}
```

**4. Deposit**
```bash
curl -X POST http://localhost:8080/api/accounts/<accountId>/deposit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{ "amount": 1000, "description": "Monthly deposit" }'

# Expected Response:
{
  "status": "success",
  "code": 200,
  "message": "Deposit successful",
  "data": { "id": 1, "type": "DEPOSIT", "amount": 1000, "status": "SUCCESS" }
}
```

**5. Withdraw**
```bash
curl -X POST http://localhost:8080/api/accounts/<accountId>/withdraw \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{ "amount": 500, "description": "Cash withdrawal" }'

# Expected Response:
{
  "status": "success",
  "code": 200,
  "message": "Withdrawal successful",
  "data": { "id": 2, "type": "WITHDRAWAL", "amount": 500, "status": "SUCCESS" }
}
```

**6. Get Alerts**
```bash
curl -X GET http://localhost:8080/api/alerts \
  -H "Authorization: Bearer <token>"

# Expected Response:
{
  "status": "success",
  "code": 200,
  "message": "Alerts retrieved",
  "data": [
    { "id": 1, "message": "Deposit successful", "is_read": false, "created_at": "..." }
  ]
}
```

**7. Get Reports**
```bash
curl -X GET "http://localhost:8080/api/reports/dashboard?accountNumber=ACC001" \
  -H "Authorization: Bearer <token>"

# Expected Response:
{
  "status": "success",
  "code": 200,
  "message": "Report generated",
  "data": {
    "totalTransactions": 5,
    "totalDeposits": 5000,
    "totalWithdrawals": 2000,
    "failedTransactions": 0,
    "recentTransactions": [...]
  }
}
```

---

## ✅ Verification Checklist

### Backend
- [ ] Maven compiles without errors
- [ ] Application starts on port 8080
- [ ] Database connection successful
- [ ] All API endpoints respond with ApiResponse format
- [ ] JWT authentication working
- [ ] CORS enabled for frontend communication
- [ ] Error handling returns proper error codes

### Frontend
- [ ] npm install succeeds without critical vulnerabilities
- [ ] Vite dev server starts on port 5173
- [ ] Login page loads and accepts input
- [ ] Register page validates form correctly
- [ ] Dashboard displays account data
- [ ] Transactions page processes deposits/withdrawals
- [ ] Alerts display and update automatically
- [ ] Reports render charts correctly
- [ ] Navigation sidebar works on mobile and desktop
- [ ] All pages are responsive
- [ ] Toast notifications appear for actions
- [ ] Loading spinners display during async operations
- [ ] Error messages display for failures
- [ ] Logout clears tokens and redirects to login

### Integration
- [ ] Frontend communicates with backend
- [ ] JWT tokens are properly exchanged
- [ ] Real-time updates work (alert polling)
- [ ] Transactions appear in account history
- [ ] Balance updates after transactions
- [ ] Protected routes redirect to login when not authenticated
- [ ] Form validation matches backend requirements

---

## 🐛 Common Issues & Solutions

### Backend Issues

1. **"Failed to delete target directory" on mvn clean**
   ```bash
   # Solution: Manually remove target directory
   rm -r target
   mvn compile
   ```

2. **"Connection refused: localhost:3306"**
   ```bash
   # MySQL not running. Check:
   - MySQL service is running
   - Or use H2 with: spring.profiles.active=h2
   ```

3. **"Token validation failed"**
   - Verify JWT secret in JwtUtil matches
   - Check token expiration time (default 24 hours)
   - Ensure Bearer token format: `Authorization: Bearer <token>`

### Frontend Issues

1. **"Network error" after login**
   - Verify backend running on port 8080
   - Check CORS configuration in backend
   - Check axios baseURL: should be `http://localhost:8080/api`

2. **"Blank page or errors in console"**
   - Clear browser cache: DevTools > Application > Clear storage
   - Check console for JavaScript errors
   - Verify all npm packages installed: `npm install`

3. **"Responsive design not working"**
   - Verify Tailwind CSS included in App component
   - Check all files import the main CSS file
   - Clear Vite cache: `rm -rf node_modules/.vite`

---

## 📞 Support

For issues or questions, check:
1. Browser DevTools Console for JavaScript errors
2. Backend logs in terminal for Spring Boot errors
3. Network tab in DevTools for HTTP responses
4. Database for data integrity verification
