# Quick Start Guide - Banking Simulator

## ⚡ 5-Minute Setup

### Prerequisites
```bash
# Check Java version (need 17+)
java -version

# Check Maven version (need 3.8+)
mvn -version

# Check Node/npm version (need 18+)
node -version
npm -version
```

### Start Backend
```bash
cd "c:\Users\Kanneboyina Sreeja\OneDrive\Desktop\banking-simulator (5)\banking-simulator"

# Option 1: With H2 (in-memory, no MySQL needed)
mvn spring-boot:run

# Option 2: With MySQL (if database running)
mvn spring-boot:run -Dspring.profiles.active=mysql

# Server runs on http://localhost:8080
# API base: http://localhost:8080/api
```

### Start Frontend
```bash
cd "c:\Users\Kanneboyina Sreeja\OneDrive\Desktop\banking-simulator (5)\banking-simulator\frontend"

npm run dev

# Server runs on http://localhost:5173
```

**Then:** Open http://localhost:5173 in browser

---

## 🔐 Default Test Account

After first startup, use these credentials:

**Username:** `user1`
**Password:** `password`

Or register a new account directly in the app.

---

## 🎯 Key Pages

| URL | Purpose | Notes |
|-----|---------|-------|
| `/` | Root → Redirects to dashboard | Protected |
| `/login` | User login | Public |
| `/register` | User registration | Public |
| `/dashboard` | Account overview & stats | Protected |
| `/transactions` | Deposit/Withdraw & history | Protected |
| `/alerts` | Real-time notifications | Protected, auto-polls every 15s |
| `/reports` | Financial analytics & charts | Protected |

---

## 🧪 Common Test Flows

### Test Deposit
1. Go to Transactions page
2. Select account from dropdown
3. Click "Deposit" tab
4. Enter amount: `1000`
5. Click Submit
6. ✓ Balance increases
7. ✓ Transaction appears in history

### Test Withdrawal
1. Go to Transactions page
2. Click "Withdraw" tab
3. Enter amount: `500` (less than balance)
4. Click Submit
5. ✓ Balance decreases
6. ✓ Transaction appears in history

### Test Alerts
1. Go to Alerts page
2. Perform a transaction (deposit/withdraw)
3. Wait up to 15 seconds
4. ✓ New alert appears automatically
5. Click "Mark as Read"
6. ✓ Alert status changes

### Test Reports
1. Go to Reports page
2. Select account from dropdown
3. Click "Generate Report"
4. ✓ Charts display deposit vs withdrawal
5. ✓ Transaction table shows data
6. ✓ Statistics cards calculate totals

---

## 🔧 Troubleshooting

### Backend won't start
```bash
# Check if port 8080 is in use
netstat -tulpn | grep 8080

# If Java process stuck, kill it
taskkill /F /IM java.exe

# Try with debug output
mvn spring-boot:run -X
```

### Frontend shows blank page
```bash
# Clear Vite cache
rm -rf node_modules/.vite

# Reinstall dependencies
npm install

# Restart dev server
npm run dev
```

### "Network Error" in frontend
```bash
# Check backend is running on correct port
curl http://localhost:8080/api/auth/validate

# Check .env.local has correct API URL
cat .env.local
# Should have: VITE_API_BASE_URL=http://localhost:8080
```

### Form validation errors
- Check console (F12 → Console tab)
- Backend logs for server errors
- Network tab for API responses

---

## 📊 API Examples (with cURL)

### Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password","email":"test@example.com"}'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password"}'

# Saves token from response
TOKEN="eyJhbGc..."
```

### Get Accounts
```bash
curl -X GET http://localhost:8080/api/accounts \
  -H "Authorization: Bearer $TOKEN"
```

### Deposit
```bash
curl -X POST http://localhost:8080/api/accounts/1/deposit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"amount":1000,"description":"Monthly deposit"}'
```

---

## 📁 Important Files

### Backend Key Files
- `src/main/java/com/banking/BankingSimulatorApplication.java` - Main app
- `src/main/java/com/banking/controller/*` - API endpoints
- `src/main/resources/application.properties` - Configuration
- `pom.xml` - Maven dependencies

### Frontend Key Files
- `frontend/src/App.jsx` - Main app routing
- `frontend/src/pages/*` - Feature pages
- `frontend/src/api/*` - API client services
- `frontend/src/components/*` - Layout components
- `frontend/.env.local` - Environment variables
- `frontend/package.json` - Dependencies

---

## 🚀 Build for Production

### Backend
```bash
cd banking-simulator
mvn clean install
java -jar target/banking-simulator-*.jar
```

### Frontend
```bash
cd frontend
npm run build
# Outputs to frontend/dist/
# Deploy dist/ folder to web server
```

---

## 📊 Database (MySQL)

### Create Database
```bash
mysql -u root -p

CREATE DATABASE smart_banking;
CREATE USER 'banking_user'@'localhost' IDENTIFIED BY 'banking_pass';
GRANT ALL PRIVILEGES ON smart_banking.* TO 'banking_user'@'localhost';
FLUSH PRIVILEGES;
```

### Switch to MySQL Profile
```bash
# Edit application.properties
spring.profiles.active=mysql

# Or run with profile
mvn spring-boot:run -Dspring.profiles.active=mysql
```

---

## 🔐 JWT Token Info

- **Format:** Bearer token in Authorization header
- **Expiration:** 24 hours (configurable in JwtUtil)
- **Storage:** localStorage in browser
- **Auto-logout:** On token expiration (401 response)
- **Key:** Stored in JwtUtil class

---

## 📈 Performance Tips

1. **Clear browser cache** if styles not updating:
   - DevTools → Application → Clear storage

2. **Disable hot reload** if compilation slow:
   - Vite config: `hmr: false`

3. **Use dev tools** for debugging:
   - React DevTools extension
   - Redux DevTools for state (when added)
   - Network tab for API calls

4. **Monitor backend logs:**
   - Terminal where `mvn spring-boot:run` is running
   - Check for INFO, WARN, ERROR messages

---

## 📚 Documentation

- **PROJECT_SUMMARY.md** - Complete project overview
- **COMPLETION_STATUS.md** - Feature checklist
- **TESTING_GUIDE.md** - Detailed testing procedures
- **This file** - Quick reference guide

---

## 🆘 Need Help?

1. Check browser console (F12 → Console)
2. Check terminal/server logs
3. Verify backend running: `curl http://localhost:8080`
4. Verify frontend running: Open http://localhost:5173
5. Check Network tab in DevTools for API errors
6. Review log files in project root

---

## ✅ Checklist Before Deployment

- [ ] Backend compiles: `mvn compile`
- [ ] Backend runs: `mvn spring-boot:run`
- [ ] Frontend installs: `npm install`
- [ ] Frontend runs: `npm run dev`
- [ ] Can register new account
- [ ] Can login with credentials
- [ ] Can perform transactions
- [ ] Alerts update in real-time
- [ ] Reports show with charts
- [ ] All pages responsive on mobile
- [ ] No console errors (F12)
- [ ] No network errors (DevTools Network tab)

---

**Last Updated:** April 3, 2026
**Status:** Ready to continue or deploy
