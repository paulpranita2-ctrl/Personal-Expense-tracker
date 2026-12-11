package com.pets.ui;

import com.pets.exception.InvalidTransactionException;
import com.pets.exception.StorageException;
import com.pets.model.*;
import com.pets.service.ExpenseManager;
import com.pets.util.Validator;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Swing window with three tabs: Transactions, Reports, Budgets. */
public class MainFrame extends JFrame {
    private final ExpenseManager manager;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Date", "Type", "Category", "Amount", "Description"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel balanceLabel = new JLabel();

    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"EXPENSE", "INCOME"});
    private final JTextField amountField = new JTextField(8);
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 9);
    private final JComboBox<Category> categoryBox = new JComboBox<>(Category.values());
    private final JComboBox<String> modeBox = new JComboBox<>(new String[]{"CASH", "UPI", "CARD", "NET BANKING"});
    private final JTextField descField = new JTextField(16);
    private final JTextField searchField = new JTextField(12);

    private final JTextField monthField = new JTextField(YearMonth.now().toString(), 7);
    private final JTextArea reportArea = new JTextArea(20, 60);
    private final JTextArea budgetArea = new JTextArea(10, 40);

    public MainFrame(ExpenseManager manager) {
        super("Personal Expense Tracking System");
        this.manager = manager;
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Transactions", buildTransactionsTab());
        tabs.addTab("Reports", buildReportsTab());
        tabs.addTab("Budgets", buildBudgetTab());
        add(tabs);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        refreshTable(manager.getAll());
    }

    private JPanel buildTransactionsTab() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Add transaction"));
        form.add(typeBox);
        form.add(new JLabel("Amount")); form.add(amountField);
        form.add(new JLabel("Date")); form.add(dateField);
        form.add(categoryBox); form.add(modeBox);
        form.add(new JLabel("Description")); form.add(descField);
        JButton add = new JButton("Add");
        add.addActionListener(e -> onAdd());
        form.add(add);
        typeBox.addActionListener(e -> modeBox.setEnabled("EXPENSE".equals(typeBox.getSelectedItem())));

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tools.add(new JLabel("Search")); tools.add(searchField);
        JButton find = new JButton("Find");
        find.addActionListener(e -> refreshTable(manager.search(searchField.getText())));
        JButton filterCat = new JButton("Filter by category");
        filterCat.addActionListener(e -> refreshTable(manager.search((Category) categoryBox.getSelectedItem())));
        JButton showAll = new JButton("Show all");
        showAll.addActionListener(e -> refreshTable(manager.getAll()));
        JButton delete = new JButton("Delete selected");
        delete.addActionListener(e -> onDelete());
        tools.add(find); tools.add(filterCat); tools.add(showAll); tools.add(delete);
        tools.add(Box.createHorizontalStrut(20)); tools.add(balanceLabel);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(form); top.add(tools);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReportsTab() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel("Month (YYYY-MM)")); bar.add(monthField);
        JButton gen = new JButton("Generate report");
        gen.addActionListener(e -> onReport());
        bar.add(gen);
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(bar, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBudgetTab() {
        JComboBox<Category> cat = new JComboBox<>(Category.values());
        JTextField limit = new JTextField(8);
        JButton set = new JButton("Set budget");
        set.addActionListener(e -> {
            try {
                manager.setBudget((Category) cat.getSelectedItem(), Validator.parseAmount(limit.getText()));
                showBudgets();
            } catch (InvalidTransactionException ex) {
                error(ex.getMessage());
            }
        });
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(cat); bar.add(new JLabel("Monthly limit")); bar.add(limit); bar.add(set);
        budgetArea.setEditable(false);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(bar, BorderLayout.NORTH);
        panel.add(new JScrollPane(budgetArea), BorderLayout.CENTER);
        return panel;
    }

    private void onAdd() {
        try {
            double amount = Validator.parseAmount(amountField.getText());
            LocalDate date = Validator.parseDate(dateField.getText());
            String desc = Validator.checkDescription(descField.getText());
            Category cat = (Category) categoryBox.getSelectedItem();
            if ("EXPENSE".equals(typeBox.getSelectedItem())) {
                manager.addExpense(amount, date, desc, cat, (String) modeBox.getSelectedItem());
                List<String> warn = manager.budgetWarnings(YearMonth.from(date));
                if (!warn.isEmpty()) JOptionPane.showMessageDialog(this, "Budget exceeded!\n" + String.join("\n", warn),
                        "Warning", JOptionPane.WARNING_MESSAGE);
            } else {
                manager.addIncome(amount, date, desc, cat);
            }
            amountField.setText(""); descField.setText("");
            refreshTable(manager.getAll());
        } catch (InvalidTransactionException ex) {
            error(ex.getMessage());
        } catch (StorageException ex) {
            error("Saving failed: " + ex.getMessage());
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a row first."); return; }
        int id = (Integer) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete transaction " + id + "?") != JOptionPane.YES_OPTION) return;
        try {
            manager.delete(id);
            refreshTable(manager.getAll());
        } catch (StorageException ex) {
            error("Delete failed: " + ex.getMessage());
        }
    }

    private void onReport() {
        try {
            reportArea.setText(manager.monthlyReport(YearMonth.parse(monthField.getText().trim())));
        } catch (DateTimeParseException ex) {
            error("Month must be in YYYY-MM format.");
        }
    }

    private void showBudgets() {
        YearMonth now = YearMonth.now();
        Map<Category, Double> spent = manager.expenseByCategory(now);
        StringBuilder sb = new StringBuilder("Budgets for " + now + "\n\n");
        for (Budget b : manager.getBudgets()) {
            double s = spent.getOrDefault(b.getCategory(), 0.0);
            sb.append(String.format("%-14s limit %10.2f  spent %10.2f  %s%n", b.getCategory(), b.getLimit(), s,
                    b.isExceeded(s) ? "EXCEEDED" : "OK"));
        }
        budgetArea.setText(sb.toString());
    }

    private void refreshTable(List<Transaction> list) {
        tableModel.setRowCount(0);
        for (Transaction t : list) {
            tableModel.addRow(new Object[]{t.getId(), t.getDate(), t.getType(), t.getCategory(),
                    String.format("%.2f", t.getAmount()), t.getDescription()});
        }
        balanceLabel.setText(String.format("Balance: %.2f", manager.balance()));
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
