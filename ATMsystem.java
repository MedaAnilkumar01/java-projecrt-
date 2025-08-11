package ATMsystem;

import java.util.Scanner;

public class ATMsystem {
   
    public static void main(String[] args) {
        Bank bank = Bank.loadFromFile("accounts.db");
        if (bank == null) bank = new Bank();

        Scanner sc = new Scanner(System.in);
        System.out.println("=== Welcome to Console ATM ===");

        boolean exit = false;
        while (!exit) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Create account");
            System.out.println("2. Login");
            System.out.println("3. List accounts (for demo)");
            System.out.println("4. Save & Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> createAccount(bank, sc);
                case "2" -> loginMenu(bank, sc);
                case "3" -> bank.printAllAccountsSummary();
                case "4" -> {
                    bank.saveToFile("accounts.db");
                    System.out.println("Saved. Goodbye!");
                    exit = true;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
        sc.close();
    }
    
    private static void createAccount(Bank bank, Scanner sc) {
        System.out.println("\n-- Create Account --");
        System.out.print("Enter name: ");
        String name = sc.nextLine().trim();
        int pin = -1;
        while (pin < 0) {
            System.out.print("Set 4-digit PIN: ");
            String pinStr = sc.nextLine().trim();
            if (pinStr.matches("\\d{4}")) {
                pin = Integer.parseInt(pinStr);
            } else {
                System.out.println("PIN must be exactly 4 digits.");
            }
        }
        double initial = -1;
        while (initial < 0) {
            System.out.print("Initial deposit (>=0): ");
            try {
                initial = Double.parseDouble(sc.nextLine().trim());
                if (initial < 0) System.out.println("Must be non-negative.");
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
        BankAccount acc = bank.createAccount(name, pin, initial);
        System.out.println("Account created successfully!");
        System.out.println("Account Number: " + acc.getAccountNumber());
    }

    private static void loginMenu(Bank bank, Scanner sc) {
        System.out.println("\n-- Login --");
        System.out.print("Enter account number: ");
        String acctNum = sc.nextLine().trim();
        System.out.print("Enter PIN: ");
        String pinStr = sc.nextLine().trim();

        BankAccount acc = bank.authenticate(acctNum, pinStr);
        if (acc == null) {
            System.out.println("Login failed. Check account number/PIN.");
            return;
        }

        System.out.println("Welcome, " + acc.getOwnerName() + "!");
        boolean logout = false;
        while (!logout) {
            System.out.println("\nAccount Menu:");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Mini-statement");
            System.out.println("6. Logout");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> System.out.printf("Current balance: ₹%.2f%n", acc.getBalance());
                case "2" -> {
                    System.out.print("Amount to deposit: ");
                    try {
                        double amt = Double.parseDouble(sc.nextLine().trim());
                        if (amt <= 0) System.out.println("Amount must be > 0.");
                        else {
                            acc.deposit(amt);
                            System.out.printf("Deposited ₹%.2f. New balance: ₹%.2f%n", amt, acc.getBalance());
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number.");
                    }
                }
                case "3" -> {
                    System.out.print("Amount to withdraw: ");
                    try {
                        double amt = Double.parseDouble(sc.nextLine().trim());
                        if (amt <= 0) System.out.println("Amount must be > 0.");
                        else if (acc.withdraw(amt)) {
                            System.out.printf("Withdrawn ₹%.2f. New balance: ₹%.2f%n", amt, acc.getBalance());
                        } else {
                            System.out.println("Insufficient balance.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number.");
                    }
                }
                case "4" -> {
                    System.out.print("Target account number: ");
                    String target = sc.nextLine().trim();
                    System.out.print("Amount to transfer: ");
                    try {
                        double amt = Double.parseDouble(sc.nextLine().trim());
                        if (amt <= 0) System.out.println("Amount must be > 0.");
                        else if (bank.transfer(acc.getAccountNumber(), target, amt)) {
                            System.out.printf("Transferred ₹%.2f to %s%n", amt, target);
                        } else {
                            System.out.println("Transfer failed (insufficient funds or target not found).");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number.");
                    }
                }
                case "5" -> acc.printMiniStatement();
                case "6" -> {
                    bank.saveToFile("accounts.db");
                    System.out.println("Logged out and data saved.");
                    logout = true;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }
}    
    
