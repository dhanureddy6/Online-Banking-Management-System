# BlueBank Online Banking Transaction System

An educational Java Swing and MySQL/JDBC banking simulation.

## Requirements

- JDK 25
- Maven
- MySQL 8.x

## Database setup

1. Start MySQL.
2. Run `src/main/resources/schema.sql` in MySQL Workbench or the MySQL CLI.
3. Update `src/main/resources/db.properties` with your local MySQL username and password.

Example MySQL CLI command:

```powershell
mysql -u root -p < src/main/resources/schema.sql
```

Do not use real banking credentials or payment services.

## Run

Open this folder in VS Code and run:

```powershell
mvn clean compile exec:java
```

Or use the VS Code Java extension to run `com.onlinebank.MainApp`.

## Demo usage

- Register through the registration page. Registration creates a 10-digit demo account with an initial balance of Rs 10,000.
- To test fund transfer, register a second user and copy that user's 10-digit account number.
- Login and use Deposit, Withdraw, or Transfer from the dashboard.
