package ATMsystem;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

class Bank implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Map<String, BankAccount> accounts = new HashMap<>();
    private int nextAccountNumber = 100100; // starting account number

    public BankAccount createAccount(String ownerName, int pin, double initial) {
        String acct = String.valueOf(nextAccountNumber++);
        BankAccount account = new BankAccount(acct, ownerName, pin, initial);
        accounts.put(acct, account);
        return account;
    }

    public BankAccount authenticate(String acctNum, String pinStr) {
        BankAccount acct = accounts.get(acctNum);
        if (acct != null && acct.checkPin(pinStr)) return acct;
        return null;
    }

    public boolean transfer(String fromAcct, String toAcct, double amount) {
        BankAccount a1 = accounts.get(fromAcct);
        BankAccount a2 = accounts.get(toAcct);
        if (a1 == null || a2 == null) return false;
        if (a1.withdraw(amount)) {
            a2.deposit(amount);
            a1.addTransaction(String.format("Transfer out ₹%.2f to %s", amount, toAcct));
            a2.addTransaction(String.format("Transfer in  ₹%.2f from %s", amount, fromAcct));
            return true;
        }
        return false;
    }

    public void printAllAccountsSummary() {
        System.out.println("\n-- All Accounts --");
        accounts.values().forEach(a -> System.out.println(a));
    }

    // Persistence
    public void saveToFile(String filename) {
    	
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(this);
        } catch (IOException e) {
            System.out.println("Failed to save bank data: " + e.getMessage());
        }
    }
    public static Bank loadFromFile(String filename) {
        File f = new File(filename);
        if (!f.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (Bank) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Failed to load bank data: " + e.getMessage());
            return null;
        }
}

}
