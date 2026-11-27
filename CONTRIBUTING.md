# Contributing to VaultBank

Thank you for your interest in contributing to VaultBank! Here are guidelines to help you get started.

---

## How to Contribute

1. **Fork the Repository**  
   Click the "Fork" button at the top right of the GitHub page.

2. **Clone your Fork**  
   ```bash
   git clone https://github.com/<your-username>/Bank-Managment-system-with-GUI.git
   cd Bank-Managment-system-with-GUI
   ```

3. **Create a Feature Branch**  
   ```bash
   git checkout -b feature/your-feature-name
   ```

4. **Make Your Changes**  
   - Follow clean Java coding standards.
   - Keep GUI components responsive and separated from service logic.
   - Run tests before committing.

5. **Run Verification Tests**  
   ```bash
   javac -d out/production/BankManagementSystem $(find src -name "*.java")
   java -cp out/production/BankManagementSystem test.BankSystemTest
   ```

6. **Submit a Pull Request**  
   Push your branch to your fork and submit a Pull Request describing your changes.

---

## Code of Conduct
Please be respectful and constructive in all project interactions and pull request reviews.
