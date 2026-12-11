package com.pets.service;

import com.pets.exception.InvalidTransactionException;
import com.pets.exception.StorageException;
import com.pets.model.*;
import com.pets.storage.DataStore;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/** Business logic: keeps transactions in memory and saves them through a DataStore. */
public class ExpenseManager {
    private final List<Transaction> transactions = new ArrayList<>();
    private final Map<Category, Budget> budgets = new EnumMap<>(Category.class);
    private final DataStore<Transaction> store;
    private int nextId = 1;

    public ExpenseManager(DataStore<Transaction> store) throws StorageException {
        this.store = store;
        transactions.addAll(store.loadAll());
        for (Transaction t : transactions) nextId = Math.max(nextId, t.getId() + 1);
    }

    // ---- overloaded add methods ----
    public Expense addExpense(double amount, LocalDate date, String desc, Category cat) throws InvalidTransactionException, StorageException {
        return addExpense(amount, date, desc, cat, "CASH");
    }

    public Expense addExpense(double amount, LocalDate date, String desc, Category cat, String mode) throws InvalidTransactionException, StorageException {
        check(amount, desc);
        Expense e = new Expense(nextId++, amount, date, desc, cat, mode);
        transactions.add(e);
        store.saveAll(transactions);
        return e;
    }

    public Income addIncome(double amount, LocalDate date, String desc, Category cat) throws InvalidTransactionException, StorageException {
        check(amount, desc);
        Income i = new Income(nextId++, amount, date, desc, cat);
        transactions.add(i);
        store.saveAll(transactions);
        return i;
    }

    private void check(double amount, String desc) throws InvalidTransactionException {
        if (amount <= 0) throw new InvalidTransactionException("Amount must be greater than zero.");
        if (desc == null || desc.isBlank()) throw new InvalidTransactionException("Description is required.");
    }

    public boolean delete(int id) throws StorageException {
        boolean removed = transactions.removeIf(t -> t.getId() == id);
        if (removed) store.saveAll(transactions);
        return removed;
    }

    public List<Transaction> getAll() {
        List<Transaction> copy = new ArrayList<>(transactions);
        Collections.sort(copy);
        return copy;
    }

    // ---- overloaded search ----
    public List<Transaction> search(Category cat) {
        return getAll().stream().filter(t -> t.getCategory() == cat).collect(Collectors.toList());
    }

    public List<Transaction> search(YearMonth month) {
        return getAll().stream().filter(t -> YearMonth.from(t.getDate()).equals(month)).collect(Collectors.toList());
    }

    public List<Transaction> search(String keyword) {
        String k = keyword.toLowerCase();
        return getAll().stream().filter(t -> t.getDescription().toLowerCase().contains(k)).collect(Collectors.toList());
    }

    public double totalIncome(YearMonth m) {
        return search(m).stream().filter(t -> t instanceof Income).mapToDouble(Transaction::getAmount).sum();
    }

    public double totalExpense(YearMonth m) {
        return search(m).stream().filter(t -> t instanceof Expense).mapToDouble(Transaction::getAmount).sum();
    }

    public double balance() {
        return transactions.stream().mapToDouble(Transaction::getSignedAmount).sum();
    }

    /** Spending per category for one month (TreeMap keeps it sorted). */
    public Map<Category, Double> expenseByCategory(YearMonth m) {
        Map<Category, Double> map = new TreeMap<>();
        for (Transaction t : search(m)) {
            if (t instanceof Expense) map.merge(t.getCategory(), t.getAmount(), Double::sum);
        }
        return map;
    }

    public void setBudget(Category cat, double limit) throws InvalidTransactionException {
        if (limit <= 0) throw new InvalidTransactionException("Budget must be greater than zero.");
        budgets.put(cat, new Budget(cat, limit));
    }

    public Collection<Budget> getBudgets() { return budgets.values(); }

    /** Categories whose spending this month is above the set budget. */
    public List<String> budgetWarnings(YearMonth m) {
        Map<Category, Double> spent = expenseByCategory(m);
        List<String> warnings = new ArrayList<>();
        for (Budget b : budgets.values()) {
            double s = spent.getOrDefault(b.getCategory(), 0.0);
            if (b.isExceeded(s)) {
                warnings.add(String.format("%s: spent %.2f of %.2f", b.getCategory(), s, b.getLimit()));
            }
        }
        return warnings;
    }

    public String monthlyReport(YearMonth m) {
        StringBuilder sb = new StringBuilder();
        sb.append("Monthly report for ").append(m).append("\n\n");
        for (Transaction t : search(m)) sb.append(t.toReportLine()).append('\n');
        sb.append(String.format("%nTotal income : %.2f%nTotal expense: %.2f%nSaved        : %.2f%n",
                totalIncome(m), totalExpense(m), totalIncome(m) - totalExpense(m)));
        sb.append("\nSpending by category:\n");
        expenseByCategory(m).forEach((c, v) -> sb.append(String.format("  %-14s %10.2f%n", c, v)));
        return sb.toString();
    }
}
