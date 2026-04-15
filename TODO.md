# Banking Simulator Full-Stack Enhancement TODO
Current Working Directory: c:/Users/Kanneboyina Sreeja/OneDrive/Desktop/banking-simulator (5)

## Priority: Backend First → API Test → Frontend

### ✅ Phase 1: Backend Enhancements & MySQL (Spring Boot)
- [x] **Step 1.1:** Update MySQL config (DB: smart_banking, user:root, pass:root, ddl=update, profile=mysql)
  - Edit `application-mysql.properties`: url=`jdbc:mysql://localhost:3306/smart_banking?...`, username=root, password=root
  - Edit `application.properties`: `spring.profiles.active=mysql`
- [x] **Step 1.2:** Add User-Account relation (ManyToOne User → List<Account>)
  - Edit Account.java: Add `@ManyToOne User user;`
  - Update AccountService/Controller: Filter accounts by logged user
- [x] **Step 1.3:** Create Alert Entity/Repo/Service/Controller (entity/repo done, service/controller next)
  - New: Alert.java (id, account_id FK, message, is_read, created_at)
  - APIs: GET /api/alerts, PUT /api/alerts/{id}/read
  - Integrate triggers in TransactionService (low bal <₹1000, large tx >₹10000)
  - Store in DB (not just email)
- [ ] **Step 1.4:** Enhance Reports (JSON/CSV export)
  - Add OpenCSV dep to pom.xml if needed
  - Expand ReportController: GET /api/reports?fromDate=&toDate=&type= → JSON + CSV download
- [ ] **Step 1.5:** Secure APIs (JWT)
  - Edit SecurityConfig.java: Permit /api/auth/**, authenticated /api/**
- [ ] **Step 1.6:** Email (Gmail SMTP)
  - Update application-mysql.properties: valid Gmail creds/app password
  - Test email on deposit/withdraw/low bal
- [ ] **Step 1.7:** MySQL Setup & Test Backend
  - `execute_command`: MySQL create DB if needed
  - `mvn clean install`
  - `mvn spring-boot:run -Dspring.profiles.active=mysql`
  - Postman: Test all APIs (auth → token → accounts/txns/alerts/reports)

### ⏳ Phase 2: Frontend (Vite + React)
- [ ] **Step 2.1:** Create frontend/
  - `npm create vite@latest frontend -- --template react`
  - `cd frontend && npm i && npm i -D tailwindcss postcss autoprefixer @types/react @types/react-dom`
  - `npx tailwindcss init -p`
- [ ] **Step 2.2:** Install deps: axios react-router-dom react-hook-form @hookform/resolvers lucide-react recharts react-hot-toast date-fns
- [ ] **Step 2.3:** Build UI
  | Component | Features |
  |-----------|----------|
  | Layout | Sidebar/navbar, responsive Tailwind |
  | Auth | Login/Register forms, validation |
  | Dashboard | Balance/charts (Recharts), summary |
  | Transactions | History table, deposit/withdraw forms |
  | Reports | Filters/charts/CSV export |
  | Alerts | List (polling 10s), mark read |
  - JWT axios interceptor (localStorage), toasts/spinners/error handler
- [ ] **Step 2.4:** Proxy backend: vite.config.js `proxy: { '/api': 'http://localhost:8080' }`
- [ ] **Step 2.5:** `cd frontend && npm run dev` → Test full flow

### 🔍 Phase 3: Testing & Polish
- [ ] Create postman-collection.json (all APIs + tests)
- [ ] Real-time: Polling alerts/txns (useInterval 10s)
- [ ] Edge cases: Low balance fail, double-click prevent, no-data states
- [ ] Update README.md: Setup/run instructions, screenshots
- [ ] attempt_completion

**Progress: 0/XX complete. Backend first!**

