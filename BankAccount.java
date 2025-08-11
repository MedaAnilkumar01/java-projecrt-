package ATMsystem;

import java.io.Serializable;
import java.util.Date;
import java.util.LinkedList;

class BankAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String accountNumber;
    private final String ownerName;
    private int pin; // stored as integer (simple)
    private double balance;
    private final LinkedList<String> transactions = new LinkedList<>();
    private static final int MAX_TRANSACTIONS = 10;

    public BankAccount(String accountNumber, String ownerName, int pin, double initial) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.pin = pin;
        this.balance = initial;
        addTransaction(String.format("Account created with ₹%.2f", initial));
    }

    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName() { return ownerName; }
    public double getBalance() { return balance; }

    public boolean checkPin(String pinStr) {
        return pinStr.matches("\\d{1,9}") && Integer.parseInt(pinStr) == pin;
    }

    public void deposit(double amt) {
        balance += amt;
        addTransaction(String.format("Deposit: +₹%.2f, Bal: ₹%.2f", amt, balance));
    }

    public boolean withdraw(double amt) {
        if (amt <= balance) {
            balance -= amt;
            addTransaction(String.format("Withdraw: -₹%.2f, Bal: ₹%.2f", amt, balance));
            return true;
        }
        return false;
    }

    public void addTransaction(String text) {
        transactions.addFirst(String.format("[%s] %s", new Date(), text));
        while (transactions.size() > MAX_TRANSACTIONS) transactions.removeLast();
    }

    public void printMiniStatement() {
        System.out.println("\n-- Mini Statement (recent) --");
        for (String t : transactions) System.out.println(t);
        System.out.printf("Current balance: ₹%.2f%n", balance);
    }

    // For demo only: never expose PIN in real apps
    @Override
    public String toString() {
        return String.format("Acct:%s | Owner:%s | Bal:₹%.2f", accountNumber, ownerName, balance);
    }
}