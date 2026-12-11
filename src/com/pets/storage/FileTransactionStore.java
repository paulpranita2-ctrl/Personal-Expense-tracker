package com.pets.storage;

import com.pets.exception.StorageException;
import com.pets.model.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves transactions in a CSV file:
 * id,type,amount,date,category,description[,paymentMode]
 */
public class FileTransactionStore implements DataStore<Transaction> {
    private final Path file;

    public FileTransactionStore(String path) { this.file = Paths.get(path); }

    @Override
    public List<Transaction> loadAll() throws StorageException {
        List<Transaction> list = new ArrayList<>();
        if (!Files.exists(file)) return list;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("id,")) continue;
                Transaction t = parse(line);
                if (t != null) list.add(t);
            }
        } catch (IOException e) {
            throw new StorageException("Could not read " + file, e);
        }
        return list;
    }

    private Transaction parse(String line) {
        String[] p = line.split(",", -1);
        try {
            int id = Integer.parseInt(p[0]);
            double amount = Double.parseDouble(p[2]);
            LocalDate date = LocalDate.parse(p[3]);
            Category cat = Category.fromText(p[4]);
            String desc = p[5];
            if ("INCOME".equals(p[1])) return new Income(id, amount, date, desc, cat);
            String mode = p.length > 6 ? p[6] : "CASH";
            return new Expense(id, amount, date, desc, cat, mode);
        } catch (RuntimeException e) {
            System.err.println("Skipping bad line: " + line);
            return null;
        }
    }

    @Override
    public void saveAll(List<Transaction> items) throws StorageException {
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(file))) {
                out.println("id,type,amount,date,category,description,paymentMode");
                for (Transaction t : items) {
                    String extra = (t instanceof Expense e) ? "," + e.getPaymentMode() : ",";
                    out.println(t.toCsv() + extra);
                }
            }
        } catch (IOException e) {
            throw new StorageException("Could not write " + file, e);
        }
    }
}
