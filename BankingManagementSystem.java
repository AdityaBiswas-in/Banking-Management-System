import java.io.*;
import java.util.*;

// --- Account ---
class Account implements Serializable {
    String accNo, name, pin;
    double balance;
    ArrayList<String> history = new ArrayList<>();
    
    Account(String accNo, String name, String pin, double bal) {
        this.accNo = accNo;
        this.name = name;
        this.pin = pin;
        this.balance = bal;
        history.add("Account opened: Rs." + bal);
    }
}

// --- Main Program ---
public class BankingManagementSystem {
    static Scanner sc = new Scanner(System.in);
    static HashMap<String, Account> accounts = new HashMap<>();
    static int nextAcc = 1001;

    // Save & Load (File Handling + Serialization)
    static void save() {
        try (ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream("accounts.dat"))) {
            o.writeObject(accounts);
        } catch (Exception e) {
            System.out.println("Save error!");
        }
    }

    @SuppressWarnings("unchecked")
    static void load() {
        try (ObjectInputStream i = new ObjectInputStream(new FileInputStream("accounts.dat"))) {
            accounts = (HashMap<String, Account>) i.readObject();
            for (String k : accounts.keySet()) {
                int n = Integer.parseInt(k);
                if (n >= nextAcc)
                    nextAcc = n + 1;
            }
        } catch (Exception e) {
            /* first run, no file yet */ }
    }

    // ========== MAIN ==========
    public static void main(String[] args) {
        load();

        // Auto-save thread (Multithreading)
        Thread backup = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(30000);
                    save();
                } catch (Exception e) {
                    break;
                }
            }
        });
        backup.setDaemon(true);
        backup.start();

        while (true) {
            System.out.println("\n===== BANKING MANAGEMENT SYSTEM =====");
            System.out.println("\n[Demo Admin -> Username: admin | Password: admin123]");
            System.out.println("\n1. User Login\n2. Admin Login\n3. Register (New Account)\n4. Exit");
            System.out.print("Choice: ");
            int ch = readInt();

            if (ch == 1)
                userLogin();
            else if (ch == 2)
                adminLogin();
            else if (ch == 3)
                createAccount();
            else if (ch == 4) {
                save();
                System.out.println("Thank You! Program Closed.");
                break;
            } else
                System.out.println("Invalid!");
        }
    }

    // ========== USER LOGIN ==========
    static void userLogin() {
        System.out.print("Account No: ");
        String no = sc.nextLine();
        System.out.print("PIN: ");
        String pin = sc.nextLine();
        Account a = accounts.get(no);

        if (a == null || !a.pin.equals(pin)) {
            System.out.println("Invalid credentials!");
            return;
        }
        System.out.println("Welcome, " + a.name + "!");

        while (true) {
            System.out.println("\n--- USER MENU ---");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Check Balance");
            System.out.println("5. Mini Statement");
            System.out.println("6. Change PIN");
            System.out.println("7. Logout");
            System.out.print("Choice: ");
            int ch = readInt();

            try {
                if (ch == 1) {
                    System.out.print("Amount: ");
                    double amt = readDouble();
                    a.balance += amt;
                    a.history.add("Deposit: Rs." + amt);
                    save();
                    System.out.println("Deposited! Balance: Rs." + a.balance);
                } else if (ch == 2) {
                    System.out.print("Amount: ");
                    double amt = readDouble();
                    if (amt > a.balance) {
                        System.out.println("Insufficient balance!");
                    } else {
                        a.balance -= amt;
                        a.history.add("Withdraw: Rs." + amt);
                        save();
                        System.out.println("Withdrawn! Balance: Rs." + a.balance);
                    }
                } else if (ch == 3) {
                    System.out.print("To Account No: ");
                    String to = sc.nextLine();
                    Account b = accounts.get(to);
                    if (b == null) {
                        System.out.println("Account not found!");
                    } else {
                        System.out.print("Amount: ");
                        double amt = readDouble();
                        if (amt > a.balance)
                            System.out.println("Insufficient balance!");
                        else {
                            a.balance -= amt;
                            b.balance += amt;
                            a.history.add("Sent Rs." + amt + " to " + to);
                            b.history.add("Received Rs." + amt + " from " + a.accNo);
                            save();
                            System.out.println("Transferred!");
                        }
                    }
                } else if (ch == 4)
                    System.out.println("Balance: Rs." + a.balance);
                else if (ch == 5) {
                    System.out.println("--- Mini Statement ---");
                    int start = Math.max(0, a.history.size() - 10);
                    for (int i = start; i < a.history.size(); i++)
                        System.out.println("  " + a.history.get(i));
                } else if (ch == 6) {
                    System.out.print("Old PIN: ");
                    String old = sc.nextLine();
                    if (!old.equals(a.pin))
                        System.out.println("Wrong PIN!");
                    else {
                        System.out.print("New PIN: ");
                        a.pin = sc.nextLine();
                        save();
                        System.out.println("PIN changed!");
                    }
                } else if (ch == 7) {
                    System.out.println("Logged out.");
                    break;
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ========== CREATE ACCOUNT ==========
    static void createAccount() {
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Set 4-digit PIN: ");
        String pin = sc.nextLine();
        System.out.print("Initial Deposit (min 500): ");
        double dep = readDouble();

        if (pin.length() != 4) {
            System.out.println("PIN must be 4 digits!");
            return;
        }
        if (dep < 500) {
            System.out.println("Min deposit is Rs.500!");
            return;
        }

        String no = String.valueOf(nextAcc++);
        accounts.put(no, new Account(no, name, pin, dep));
        save();
        System.out.println("Account created! Your A/C No: " + no);
    }

    // ========== ADMIN LOGIN ==========
    static void adminLogin() {
        System.out.print("Username: ");
        String u = sc.nextLine();
        System.out.print("Password: ");
        String p = sc.nextLine();
        if (!u.equals("admin") || !p.equals("admin123")) {
            System.out.println("Invalid!");
            return;
        }
        System.out.println("Admin login successful!");

        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. View All");
            System.out.println("2. Search");
            System.out.println("3. Delete");
            System.out.println("4. Total Money");
            System.out.println("5. Total Customers");
            System.out.println("6. Logout");
            System.out.print("Choice: ");
            int ch = readInt();

            if (ch == 1) {
                if (accounts.isEmpty())
                    System.out.println("No accounts.");
                else
                    for (Account a : accounts.values())
                        System.out.println(a.accNo + " | " + a.name + " | Rs." + a.balance);
            } else if (ch == 2) {
                System.out.print("Account No: ");
                String no = sc.nextLine();
                Account a = accounts.get(no);
                if (a == null)
                    System.out.println("Not found!");
                else
                    System.out.println(a.accNo + " | " + a.name + " | Rs." + a.balance);
            } else if (ch == 3) {
                System.out.print("Account No to delete: ");
                String no = sc.nextLine();
                if (accounts.remove(no) != null) {
                    save();
                    System.out.println("Deleted!");
                } else
                    System.out.println("Not found!");
            } else if (ch == 4) {
                double total = 0;
                for (Account a : accounts.values())
                    total += a.balance;
                System.out.println("Total Money in Bank: Rs." + total);
            } else if (ch == 5)
                System.out.println("Total Customers: " + accounts.size());
            else if (ch == 6) {
                System.out.println("Admin logged out.");
                break;
            }
        }
    }

    // ========== HELPERS ==========
    static int readInt() {
        try {
            return Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            return -1;
        }
    }

    static double readDouble() {
        try {
            return Double.parseDouble(sc.nextLine());
        } catch (Exception e) {
            return -1;
        }
    }
}
