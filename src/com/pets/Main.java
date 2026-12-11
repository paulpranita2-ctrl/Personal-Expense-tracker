package com.pets;

import com.pets.exception.StorageException;
import com.pets.service.ExpenseManager;
import com.pets.storage.FileTransactionStore;
import com.pets.ui.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ExpenseManager manager = new ExpenseManager(new FileTransactionStore("data/transactions.csv"));
                new MainFrame(manager).setVisible(true);
            } catch (StorageException e) {
                JOptionPane.showMessageDialog(null, "Could not load data: " + e.getMessage());
            }
        });
    }
}
