# VaultBank - Bank Management System

![Java](https://img.shields.io/badge/Java-17%2B-blue)
![License](https://img.shields.io/badge/License-MIT-green)
![Tests](https://img.shields.io/badge/Tests-Passing-brightgreen)
![Contributions](https://img.shields.io/badge/Contributions-Welcome-orange)

A robust, enterprise-style **Bank Management System** written in Java, featuring both a modern **Swing Desktop GUI** and an interactive **Terminal CLI**.

---

## 🌟 Features

### 🖥️ 1. Modern Desktop GUI (`BankGUI`)
* **Live Dashboard:** Real-time metrics tracking total bank assets, total customers, active accounts, and transactions, accompanied by a recent activity feed.
* **Customer Management:** Search, view, and register customers with full account associations.
* **Account Management:** Open Savings, Checking, or Fixed Deposit accounts; filter accounts by type or status; close accounts with debt and balance safeguards.
* **Banking Operations:**
  * **Deposit:** Deposit funds with instant ledger updates.
  * **Withdrawal:** Withdraw with overdraft support for checking accounts (up to \$500) and maturity verification for fixed deposits.
  * **Transfer:** Direct account-to-account funds transfers with rollback safety.
* **Statement Generator & Exporter:** Preview formatted statements (Running Balance, Detailed, Simple) and save them directly to `.txt` files via a native file chooser.
* **Administration Tools:** One-click batch interest calculation and full database export to CSV files.

### ⌨️ 2. Terminal CLI (`Main --cli`)
* Full-featured interactive console menu with 17 operational commands.
* Protected against invalid inputs and crashes (`InputMismatchException` safe).
* Auto-detects headless environments to ensure smooth server-side execution.

### 💳 3. Supported Account Types

| Account Type | Interest Rate | Key Rules & Limits |
| :--- | :---: | :--- |
| **Savings Account** | 4.5% p.a. | Minimum \$100 initial deposit, flexible withdrawal down to \$0 for closing. |
| **Checking Account** | 1.0% p.a. | \$500 overdraft limit allowing transactions into negative balances. |
| **Fixed Deposit** | 6.5% p.a. | Minimum \$500 deposit, custom term duration, maturity date lock. |

---

## 📂 Project Structure

```text
BankManagementSystem/
├── src/
│   ├── Main.java               # Application entry point (bridges GUI and CLI)
│   ├── model/                  # Domain models
│   │   ├── Account.java        # Base abstract account class
│   │   ├── SavingsAccount.java # Savings account implementation
│   │   ├── CheckingAccount.java# Checking account with overdraft
│   │   ├── FixedDepositAccount.java # Fixed term deposit account
│   │   ├── Customer.java       # Customer domain model
│   │   ├── Transaction.java    # Ledger transaction model
│   │   └── TransactionType.java# Enum for transaction classifications
│   ├── service/                # Business logic & services
│   │   ├── BankService.java    # Core banking logic, customer & account management
│   │   ├── FileService.java    # Binary serialization (.dat) & CSV exports
│   │   └── StatementPrinter.java # Text statement generation & running balances
│   ├── gui/                    # Graphical User Interface
│   │   └── BankGUI.java        # Modern Swing GUI application
│   └── test/                   # Automated Verification Test Suite
│       └── BankSystemTest.java # Core banking logic and rule tests
├── accounts.csv                # Exported accounts dataset
├── customers.csv               # Exported customers dataset
├── transactions.csv            # Exported transactions dataset
├── run-gui.sh                  # One-click launcher for GUI
├── run-cli.sh                  # One-click launcher for CLI
├── CONTRIBUTING.md             # Contribution guidelines
└── README.md
```

---

## 🚀 Quick Start

### Prerequisites
* **Java Development Kit (JDK) 17** or higher.

### Quick Launch Scripts

Run the GUI with one command:
```bash
./run-gui.sh
```

Run the interactive CLI with one command:
```bash
./run-cli.sh
```

---

## 🧪 Running Automated Tests

Run the built-in test suite to verify all business rules:
```bash
javac -d out/production/BankManagementSystem $(find src -name "*.java")
java -cp out/production/BankManagementSystem test.BankSystemTest
```

Expected output:
```text
=========================================
  RUNNING VAULTBANK VERIFICATION TESTS   
=========================================
  [PASS] Checking account overdraft withdrawal ($300 from $100)
  [PASS] Checking account blocks exceeding overdraft limit
  [PASS] Savings account valid withdrawal
  [PASS] Savings account rejects overdraft
  [PASS] Fixed Deposit blocks ongoing deposits
  [PASS] Fixed Deposit blocks early withdrawal before maturity
  [PASS] Atomic transfer updates balances correctly
  [PASS] Transfer logs exactly one record per account
  [PASS] Closing account with negative balance is blocked
=========================================
  TEST RESULTS: 9 / 9 PASSED
=========================================
```

---

## 🔒 Security & Robustness Highlights
* **Thread-Safe ID Generation:** Unique `AtomicLong` counters prevent ID collisions during concurrent operations.
* **Debt Protection:** Overdrawn accounts cannot be closed until debts are settled.
* **Ledger Integrity:** Atomic transfer operations prevent double-recording and log directional `TRANSFER_IN` and `TRANSFER_OUT` events.
* **Data Persistence:** Automatic binary serialization with CSV export compatibility.

---

## 🤝 Contributing
Contributions, issues, and feature requests are welcome! See [CONTRIBUTING.md](CONTRIBUTING.md) for details.

---

## 📄 License
This project is open-source and available under the [MIT License](LICENSE).
