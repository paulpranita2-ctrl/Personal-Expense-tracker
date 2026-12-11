# Personal Expense Tracking System (PETS)

Java Swing desktop app to record income and expenses, search them, see monthly reports and set category budgets. Data is stored in `data/transactions.csv`.

## Requirements
- JDK 17 or newer

## Run the ready-made jar
    java -jar PETS.jar

## Build from source
    javac -d out $(find src -name "*.java")
    jar cfe PETS.jar com.pets.Main -C out .
    java -jar PETS.jar

On Windows (Command Prompt) compile with:
    dir /s /b src\*.java > sources.txt
    javac -d out @sources.txt

## Packages
- com.pets.model      Transaction (abstract), Expense, Income, Budget, Category, Reportable
- com.pets.exception  InvalidTransactionException, StorageException
- com.pets.storage    DataStore (interface), FileTransactionStore (CSV file handling)
- com.pets.service    ExpenseManager (business logic, collections)
- com.pets.util       Validator (input validation)
- com.pets.ui         MainFrame (Swing GUI)
