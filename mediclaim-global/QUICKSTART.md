# MediClaim Global - Quick Start Guide

## Prerequisites
- **Java 21+** installed and in PATH
- **Maven 3.9+** installed and in PATH
- **Node.js & npm** installed (for Hardhat blockchain)
- **PowerShell** or **cmd** terminal

---

## 🚀 Quick Start (3 Steps)

### Step 1: Start Local Blockchain Node

Open a new terminal and run:

```powershell
cd .\blockchain
npx hardhat node
```

**You should see:**
- ✅ "Started HTTP and WebSocket JSON-RPC server at http://127.0.0.1:8545/"
- ✅ List of 20 pre-funded accounts (Account #0 to #19, each with 10000 ETH)
- Keep this terminal running

**Copy Account #0's private key for Step 2:**
```
Private Key: 0xac0974bec39a17e36ba4a6b4d238ff944bacb478cbed5efcae784d7bf4f2ff80
```

---

### Step 2: Build & Start Spring Boot App

Open a **NEW terminal** in the project root and run:

```powershell
# Build the project (first time only, or after code changes)
mvn -DskipTests clean package

# Start the app with local Hardhat node
java -Dweb3j.node=http://127.0.0.1:8545 `
     -Dweb3j.private-key=0xac0974bec39a17e36ba4a6b4d238ff944bacb478cbed5efcae784d7bf4f2ff80 `
     -jar target/global-1.0.0.jar
```

**You should see:**
- ✅ "Started MediClaimApplication in X seconds"
- ✅ "Tomcat started on port 8081"
- ✅ "ADMIN USER CREATED FORCED! USERNAME: admin@mediclaim.com PASSWORD: admin123"
- Keep this terminal running

---

### Step 3: Access the UI

**In your browser, open:**

```
http://localhost:8081
```

**Login with:**
- **Username:** `admin@mediclaim.com`
- **Password:** `admin123`

**Dashboard features:**
- View all insurance claims
- Submit new claims → automatically writes to blockchain
- Verify claims with blockchain proof
- Download claim PDFs

---

## 📋 What Each Component Does

| Component | Port | Purpose |
|-----------|------|---------|
| **Hardhat Node** | 8545 | Local Ethereum blockchain with pre-funded test accounts |
| **Spring Boot App** | 8081 | Web server (UI + REST API) |
| **H2 Database** | — | In-memory SQL database for claims/users |

---

## 🔐 User Accounts

**Admin Account (Auto-created):**
- Username: `admin@mediclaim.com`
- Password: `admin123`
- Role: ADMIN

**Other pre-loaded users (optional):**
- Username: `doctor@mediclaim.com` (Doctor role)
- Username: `insurance@mediclaim.com` (Insurance company role)

---

## 💻 Command Reference

### Full Rebuild (if code changed)
```powershell
mvn clean package
```

### Start App (after first build)
```powershell
java -Dweb3j.node=http://127.0.0.1:8545 `
     -Dweb3j.private-key=0xac0974bec39a17e36ba4a6b4d238ff944bacb478cbed5efcae784d7bf4f2ff80 `
     -jar target/global-1.0.0.jar
```

### Stop App
- Press `Ctrl+C` in the Spring Boot terminal
- Or kill Java process: `taskkill /IM java.exe`

### View H2 Database Console
```
http://localhost:8081/h2-console
JDBC URL: jdbc:h2:mem:mediclaim
User: SA
Password: (leave blank)
```

---

## 🧪 Test the App (Manual)

### 1. **Login**
- Go to http://localhost:8081
- Click "Login"
- Enter: `admin@mediclaim.com` / `admin123`

### 2. **Submit a Claim**
- Click "New Claim"
- Fill in the form:
  - Patient Name: "John Doe"
  - Hospital: "City Hospital"
  - Treatment Date: "2025-11-27"
  - Amount: "5000.00"
  - Diagnosis: "Heart Surgery"
  - Doctor: "Dr. Smith"
- Click "Submit"

### 3. **View Claim**
- Check admin dashboard
- See the claim with a blockchain TX hash
- Click the TX hash to view blockchain details (links to Hardhat)

---

## ⚙️ Troubleshooting

### "Failed to connect to /127.0.0.1:8545"
- ❌ Hardhat node not running
- ✅ Solution: Start Hardhat first (Step 1)

### "Port 8081 already in use"
- ❌ Another Spring app is running
- ✅ Solution: Kill old process or use different port:
  ```powershell
  java -Dserver.port=8082 ... -jar target/global-1.0.0.jar
  ```

### "Port 8545 already in use"
- ❌ Another Hardhat node is running
- ✅ Solution: Kill Hardhat and restart, or use different port:
  ```powershell
  npx hardhat node --port 9545
  # Then use: -Dweb3j.node=http://127.0.0.1:9545
  ```

### Maven build fails
- ❌ Java process holding `target/global-1.0.0.jar`
- ✅ Solution: Stop the Spring app, then rebuild

---

## 📚 Project Structure

```
mediclaim-global/
├── src/main/java/com/mediclaim/global/
│   ├── MediClaimApplication.java       (Main entry point)
│   ├── config/
│   │   ├── AdminUserConfig.java        (Auto-create admin user)
│   │   └── SecurityConfig.java         (Login/auth setup)
│   ├── controller/
│   │   ├── AuthController.java         (Login/logout)
│   │   ├── ClaimController.java        (Submit/view claims)
│   │   └── VerifyController.java       (Blockchain verification)
│   ├── model/
│   │   ├── AppUser.java                (User entity)
│   │   └── Treatment.java              (Claim/insurance entity)
│   ├── service/
│   │   ├── BlockchainService.java      (Send TX to Hardhat)
│   │   └── PDFService.java             (Generate PDFs)
│   └── repository/
│       ├── AppUserRepository.java       (User DB queries)
│       └── TreatmentRepository.java     (Claim DB queries)
├── src/main/resources/
│   ├── application.properties           (Spring config)
│   ├── templates/
│   │   ├── login.html                  (Login page)
│   │   ├── admin-dashboard.html        (Admin view)
│   │   ├── claim-form.html             (Submit claim)
│   │   └── verify.html                 (Verify claim)
│   └── static/css/
│       └── style.css                   (UI styling)
├── blockchain/
│   ├── hardhat.config.js               (Hardhat config)
│   ├── contracts/
│   │   └── ClaimVerifier.sol           (Smart contract)
│   └── scripts/
│       └── deploy.js                   (Deploy contract)
├── pom.xml                             (Maven dependencies)
└── README.md                           (Full documentation)
```

---

## 🔗 Key URLs

| Page | URL |
|------|-----|
| Login | http://localhost:8081/login |
| Admin Dashboard | http://localhost:8081/admin/dashboard |
| New Claim | http://localhost:8081/claim/new |
| Claim List | http://localhost:8081/claim/list |
| H2 Console | http://localhost:8081/h2-console |

---

## ✨ Key Features

✅ **User Authentication** - Secure login with roles (Admin, Doctor, Insurance)
✅ **Insurance Claims** - Submit and track medical claims
✅ **Blockchain Integration** - All claims stored on local Hardhat blockchain
✅ **PDF Generation** - Download claims as PDF documents
✅ **QR Codes** - Generate QR codes for claims
✅ **Database** - H2 in-memory database (auto-initializes)

---

## 💡 Development Tips

### Want to test blockchain transactions?
- Use the local Hardhat node (included)
- Pre-funded accounts make testing instant (no waiting for faucets)
- Each claim automatically creates a blockchain transaction

### Want to inspect the database?
- Navigate to: http://localhost:8081/h2-console
- JDBC URL: `jdbc:h2:mem:mediclaim`
- Query the `app_user` and `treatment` tables

### Want to modify the code?
1. Edit Java files in `src/main/java/`
2. Edit HTML templates in `src/main/resources/templates/`
3. Edit CSS in `src/main/resources/static/css/`
4. Rebuild: `mvn clean package`
5. Restart the app

---

**That's it! You're ready to use MediClaim Global! 🎉**

If you have any questions, check the terminal output for error messages.
