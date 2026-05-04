# COE817 Secure Banking Project

Secure banking system: one bank server and multiple ATM clients with mutual authentication, key derivation (enc + MAC), and encrypted audit logging.

## Build and run

All commands below assume your current directory is the **`Secure_Bank_System-Project`** folder
(`COE817 - Network Security/Secure_Bank_System-Project`).

### One command — PowerShell (recommended)

```powershell
.\run_all.ps1
```

This runs `build.bat`, then starts the bank server and **three** ATM windows (`ATM1`, `ATM2`, `ATM3`) on `localhost:9888`. Close each window when finished.

If execution is blocked, run once:

```powershell
Set-ExecutionPolicy -Scope CurrentUser -ExecutionPolicy RemoteSigned
```

### Screenshots for the report

- PowerShell: `.\capture_screenshots.ps1`
- cmd: `capture_screenshots.bat`

Output: `report\figures\screenshots\`

### Step by step — cmd

1. **Build:** `build.bat`
2. **Server:** `run_server.bat`
3. **ATMs:** `run_atm.bat ATM1`, `run_atm.bat ATM2`, `run_atm.bat ATM3`

### Report PDF (optional)

From `report/` (requires Python + pdflatex):

```powershell
.\build_report.ps1
```

## Demo (per project spec)

1. **Customer 1:** In ATM1 — Register (username + password), then Login. Perform 2–3 actions: e.g. Deposit, Withdraw, Balance. Check results in the ATM result area.
2. **Customer 2:** In ATM2 — Register a different user, Login, then perform 2–3 actions (Deposit, Withdraw, Balance).
3. **Audit log:** Server writes encrypted audit entries to `data/audit.log.enc`. Decryption requires the key in `data/audit.key` (kept on server).

## Report Screenshots

The following screenshots are the same ones referenced in `report/sections/results.tex`:

### ATM Client — Login Screen

![ATM1 login screen on startup — awaiting credentials.](report/figures/screenshots/01_atm_login_empty.png)

![ATM1 login screen with username and password entered.](report/figures/screenshots/02_atm_login_filled.png)

### ATM Client — Dashboard (Customer 1: alice)

![Dashboard immediately after login — balance not yet queried.](report/figures/screenshots/04_atm_dashboard_fresh.png)

![After deposit — amount field cleared automatically, balance updated to $1{,}750.00.](report/figures/screenshots/07_atm_dashboard_after_deposit.png)

### Bank Server — Activity Log

![Bank server console showing all authentication and transaction events for both sessions.](report/figures/screenshots/11_server_active.png)

## Design summary

- **Mutual authentication (Authenticated Key Distribution / AKD):**
  Step 1: client sends `{username, N_C}` (a fresh client nonce).  
  Step 2: server responds with `E(K_shared, N_S || N_C)` (server proves it knows the shared key).  
  Step 3: client sends `E(K_shared, N_S || N_C || pwdHash)` (client authenticates with password hash).  
  Step 4: server sends `E(K_shared, N_C || MasterSecret)` (delivers a fresh session `MasterSecret`).
- **Key derivation (KDF with domain separation labels):**
  From the session `MasterSecret (MS)` we derive:
  - `K_enc = SHA-256(MS || "enc")` (use first 128 bits for AES-128-CBC)
  - `K_mac = SHA-256(MS || "mac")` (full 256 bits for HMAC-SHA-256)
- **Secure transactions (confidentiality + integrity):**
  Each application message is encoded as `IV || C || T`, where:
  - `C = AES-CBC(K_enc, IV, plaintext)`
  - `T = HMAC-SHA-256(K_mac, IV || C)`
  The receiver verifies `T` first (integrity), then decrypts `C`.
- **Encrypted audit logging (server-only key):**
  After each successful transaction, the server appends an encrypted line to `data/audit.log.enc` in the form
  `<CustomerID>|<Action>|<Timestamp>`. The audit encryption key is stored locally in `data/audit.key` and is not transmitted.

## Data

- `data/accounts.txt` — persisted accounts (username:passwordHash:balance).
- `data/audit.log.enc` — encrypted audit log lines.
- `data/audit.key` — server key for audit log encryption (do not share).
