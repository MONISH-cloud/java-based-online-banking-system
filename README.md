🏦 Secure Banking System (AES-256)
Bank-Grade Security meets Modern Java Architecture.




**
🛡️ The Security Philosophy**
Most student projects store data in plaintext. This one doesn't. This system treats every byte of financial data as sensitive, ensuring that even if the database file is stolen, the contents remain unreadable.
Key Security Features:
*Data at Rest: All account balances and transaction amounts are encrypted using AES-256-CBC with a random Initialization Vector (IV) per entry.

*Identity Protection: Passwords and 6-digit Transaction PINs are hashed using BCrypt with a work factor of 12, providing high resistance to rainbow table and brute-force attacks.

*Account Lockout: Built-in protection against automated attacks; accounts lock automatically after 3 failed login attempts.

*Atomic Transactions: Fund transfers utilize JDBC Transaction Rollbacks—ensuring money is never lost in transit if a system crash occurs.

**🚀 Core Features**
-Multi-Account Management: Users can open and manage up to 3 account types (Savings, Current, Fixed Deposit).

-Atomic Fund Transfers: Move money between accounts or to other users with real-time balance updates.

-PDF Statements: Professional bank statement generation using iText 7, complete with transaction summaries and branding.

-Tamper-Resistant Audit Logs: Every sensitive action (Login, Transfer, PIN Change) is logged with a timestamp for forensic review.

-Modern Dashboard: A clean, sidebar-driven JavaFX UI with responsive account cards and real-time decryption.

**Tech Stack**

Language: Java 17

GUI: JavaFX 21

Database: SQLite (Embedded)

Security: Bouncy Castle (AES), jBCrypt (Hashing)

Reporting: iText 7 (PDF Generation)

Build Tool: Maven



**📐 Architecture**
The project follows a 5-Layer Enterprise Architecture:

View Layer: FXML & CSS for a decoupled UI.

Controller Layer: Event handling and UI logic (extending BaseController).

Service Layer: Business logic (Auth, Transfers, PDF Export).

DAO Layer: Data Access Objects isolating SQL logic from the app.

Security Layer: Stateless utilities for AES and BCrypt operations.





**Installation**
Clone the repository:

Bash
git clone https://github.com/your-username/secure-banking-java.git
Build the project:

Bash
mvn clean install
Run the application:

Bash
mvn javafx:run
