# Banking Management System

A desktop-based Banking Management System developed using Java 21 and JavaFX. The application allows customers to create accounts, securely log in, manage deposits and withdrawals, view account balances, and track transaction history.

## Features

### Account Management
- Customer registration with account number generation
- Login authentication using account number and PIN
- PIN hashing using PBKDF2 with a random salt

### Banking Operations
- Deposit money into an account
- Withdraw money with balance validation
- Real-time balance updates
- Transaction validation and error handling

### Transaction Management
- Automatic transaction record generation
- Transaction history with amount, type, date, and description
- Persistent transaction records

### Data Persistence
- Local file-based data storage using Java serialization
- Account and transaction data retained between application sessions
- Safer file replacement using temporary files

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core application logic |
| JavaFX | Desktop user interface |
| FXML | UI layout and screen structure |
| CSS | Interface styling |
| Maven | Dependency and build management |
| Java Serialization | Local data persistence |

## Project Structure

```text
banking-management-system/
│
├── pom.xml
├── data/
│
└── src/
    └── main/
        ├── java/
        │   └── com/banking/
        │       ├── App.java
        │       ├── Account.java
        │       ├── Transaction.java
        │       ├── BankService.java
        │       ├── FileManager.java
        │       │
        │       └── controller/
        │           ├── LoginController.java
        │           ├── RegistrationController.java
        │           ├── DashboardController.java
        │           ├── TransactionController.java
        │           └── TransactionHistoryController.java
        │
        └── resources/
            ├── fxml/
            │   ├── login.fxml
            │   ├── registration.fxml
            │   ├── dashboard.fxml
            │   ├── transactions.fxml
            │   └── transaction-history.fxml
            │
            └── css/
                └── style.css
```

## Prerequisites

Install the following before running the application:

- JDK 21
- Apache Maven 3.10.2 or compatible version
- Visual Studio Code or another Java IDE

## How to Run

1. Clone the repository:

```bash
git clone https://github.com/l-m-neeraja/banking-management-system.git
```

2. Navigate to the project directory:

```bash
cd banking-management-system
```

3. Compile the application:

```bash
mvn compile
```

4. Run the application:

```bash
mvn javafx:run
```

## Application Architecture

The application follows a separation-of-concerns approach:

- **Model Layer:** `Account.java` and `Transaction.java` represent account and transaction data.
- **Service Layer:** `BankService.java` handles registration, authentication, deposits, withdrawals, and transaction retrieval.
- **Persistence Layer:** `FileManager.java` manages saving and loading account data.
- **Controller Layer:** JavaFX controllers handle user interactions and connect the interface with application logic.
- **View Layer:** FXML files define the application screens, while CSS handles visual styling.

## Future Improvements

- Database integration using MySQL or PostgreSQL
- Account statements and downloadable transaction reports
- Improved account security and session management
- Search and filtering in transaction history
- Automated unit and integration testing

## Disclaimer

This project is an educational banking application developed to demonstrate Java programming, object-oriented design, JavaFX, and file-based persistence.

It is not intended for real banking operations or production financial transactions. Local Java serialization is used for learning purposes and is not a production-grade financial data storage solution.
