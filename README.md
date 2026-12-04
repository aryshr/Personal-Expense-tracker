# Personal Expense Tracker 

A lightweight command-line Personal Expense Tracker written in Java with local CSV persistence (`expenses.csv`).
https://roadmap.sh/projects/expense-tracker

## Features

- **Add expenses** with description, amount, and category (auto-generates ID and date).
- **List expenses** in a formatted, aligned console table.
- **Update expenses** partially or completely by ID while preserving the original ID and date.
- **Delete expenses** by ID.
- **View summaries** of total spending overall, by month (current year), or by category.
- **Local persistence** using a plain `expenses.csv` file in the project root.

## Prerequisites

- **Java JDK 17+** (`java` and `javac` available on your `PATH`)

## Project Structure

```text
Personal Expense tracker/
├── src/
│   ├── App.java             # CLI entry point and command dispatcher
│   ├── Methods.java         # Command parsing, validation, and business logic
│   ├── Expense.java         # Expense model, CSV serialization, and table formatting
│   ├── ExpenseStorage.java  # CSV file read/write operations (expenses.csv)
│   └── StorageTest.java     # Simple test runner for loading expenses from storage
├── bin/                     # Compiled .class files
├── lib/                     # External libraries (if any)
├── .vscode/
│   └── settings.json        # VS Code Java project configuration
├── expenses.csv             # Auto-generated CSV storage file
└── README.md
```

## Getting Started

### 1. Compile

From the project root directory, compile all Java source files into `bin/`:

```powershell
javac -d bin src/*.java
```

### 2. Run

Execute the application by specifying `bin` on the classpath (`-cp bin`):

```powershell
java -cp bin App <command> [options]
```

## Commands & Usage

### Add an Expense

All three flags (`--description`, `--amount`, `--category`) are required and can be passed in any order. Amount must be greater than `0`.

```powershell
java -cp bin App add --description "Lunch" --amount 20 --category Food
```

Output:
```text
Expense saved successfully! (ID : 1)
```

### List All Expenses

```powershell
java -cp bin App list
```

Output:
```text
ID    Date         Description          Category        Amount
1     2026-11-09   Lunch                Food            $20
2     2026-11-09   Dinner               Food            $10
```

### Update an Expense

`--id` is mandatory. Provide at least one optional field (`--description`, `--amount`, or `--category`) in any order.

```powershell
java -cp bin App update --id 1 --description "Team Lunch" --amount 25.50
```

Output:
```text
Expense updated successfully! (ID: 1)
```

### Delete an Expense

```powershell
java -cp bin App delete --id 1
```

Output:
```text
Expense deleted successfully
```

### View Expense Summary

- **Total expenses:**
  ```powershell
  java -cp bin App summary
  ```
- **Total expenses for a specific month (current year, `1`–`12`):**
  ```powershell
  java -cp bin App summary --month 11
  ```
- **Total expenses for a specific category:**
  ```powershell
  java -cp bin App summary --category Food
  ```

## Data Storage Format

Expenses are stored in `expenses.csv` without a header row in the following comma-separated format:

```text
id,date,description,amount,category
```

Example:
```csv
1,2026-11-09,Lunch,20,Food
2,2026-11-09,Dinner,10,Food
```
