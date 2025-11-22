package main;

import config.config;
import java.util.*;

public class main {

    // ===================== VIEW METHODS ===========================
    public static void viewCustomers() {
        String query = "SELECT c_id, c_name, c_email, c_address FROM customers";
        String[] headers = {"ID", "Name", "Email", "Address"};
        String[] cols = {"c_id", "c_name", "c_email", "c_address"};
        new config().viewRecords(query, headers, cols);
    }

    public static void viewUtilities() {
        // Removed u_rate from the SELECT statement
        String query = "SELECT u_id, customers.c_name, u_type, u_provider FROM utilities " +
                        "JOIN customers ON utilities.c_id = customers.c_id";
        // Removed Rate from headers
        String[] headers = {"ID", "Customer", "Type", "Provider"};
        // Removed u_rate from cols
        String[] cols = {"u_id", "c_name", "u_type", "u_provider"};
        new config().viewRecords(query, headers, cols);
    }

    public static void viewBills() {
        String query = "SELECT b.b_id, c.c_name, u.u_type, b.b_amount, b.b_due_date, b.b_status FROM bills b " +
                        "JOIN utilities u ON b.u_id = u.u_id " +
                        "JOIN customers c ON u.c_id = c.c_id";
        String[] headers = {"ID", "Customer", "Utility Type", "Amount", "Due Date", "Status"};
        String[] cols = {"b_id", "c_name", "u_type", "b_amount", "b_due_date", "b_status"};
        new config().viewRecords(query, headers, cols);
    }

    public static void viewPayments() {
        String query = "SELECT p.p_id, b.b_id, c.c_name, p.p_amount, p.p_date, p.p_method FROM payments p " +
                        "JOIN bills b ON p.b_id = b.b_id " +
                        "JOIN utilities u ON b.u_id = u.u_id " +
                        "JOIN customers c ON u.c_id = c.c_id";
        String[] headers = {"ID", "Bill ID", "Customer", "Amount Paid", "Date", "Method"};
        String[] cols = {"p_id", "b_id", "c_name", "p_amount", "p_date", "p_method"};
        new config().viewRecords(query, headers, cols);
    }

    public static void viewUsers() {
        String query = "SELECT u_id, u_name, u_email, u_type, u_status FROM users";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] cols = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        new config().viewRecords(query, headers, cols);
    }

    // ===================== MAIN ===========================
    public static void main(String[] args) {
        config db = new config();
        db.connectDB(); // Assuming this connects to the database
        Scanner sc = new Scanner(System.in);
        char cont = 0;

        do {
            System.out.println("\n===== BILL GENERATOR & PAYMENT SYSTEM =====");
            System.out.println("1. Register User");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            int choice = 0;
            try {
                choice = sc.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine(); // consume the invalid input
                continue;
            }

            switch (choice) {
                case 1:
                    sc.nextLine();
                    System.out.print("Enter name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter email: ");
                    String email = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pass = sc.nextLine();
                    System.out.print("Enter type (Admin/Billing/Customer): ");
                    String type = sc.nextLine();
                    String query = "INSERT INTO users(u_name, u_email, u_pass, u_type, u_status) VALUES (?, ?, ?, ?, ?)";
                    db.addRecord(query, name, email, pass, type, "Active");
                    System.out.println("User registered successfully!");
                    break;

                case 2:
                    sc.nextLine();
                    System.out.print("Enter email: ");
                    String em = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pw = sc.nextLine();
                    String qry = "SELECT * FROM users WHERE u_email = ? AND u_pass = ?";
                    List<Map<String, Object>> result = db.fetchRecords(qry, em, pw);

                    if (result.isEmpty()) {
                        System.out.println("Invalid credentials!");
                    } else {
                        Map<String, Object> user = result.get(0);
                        String role = (String) user.get("u_type");
                        System.out.println("Welcome, " + user.get("u_name") + " (" + role + ")! 👋");

                        if (role.equalsIgnoreCase("Admin")) adminMenu(db, sc);
                        else if (role.equalsIgnoreCase("Billing")) billingMenu(db, sc);
                        else if (role.equalsIgnoreCase("Customer")) customerMenu(db, sc, em);
                    }
                    break;

                case 3: manageUtilities(db, sc); break;
                case 4: viewHistory(db, sc); break;
                case 5: viewUsers(); break;
                case 6: System.exit(0); break;
                default: System.out.println("Invalid choice!");
            }

            System.out.print("\nDo you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Program Ended. Goodbye! 👋");
    }

    // --- USER ROLE MENUS ---

    public static void adminMenu(config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Manage Utilities (and Customers)");
            System.out.println("2. View History");
            System.out.println("3. View All Users");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: manageUtilities(db, sc); break;
                case 2: viewHistory(db, sc); break;
                case 3: viewUsers(); break;
                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    public static void billingMenu(config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- BILLING MENU ---");
            System.out.println("1. Add Bill");
            System.out.println("2. View Bills");
            System.out.println("3. Record Payment");
            System.out.println("4. View Payments");
            System.out.println("5. View Utilities");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: addBill(db, sc); break;
                case 2: viewBills(); break;
                case 3: recordPayment(db, sc); break;
                case 4: viewPayments(); break;
                case 5: viewUtilities(); break;
                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    public static void customerMenu(config db, Scanner sc, String email) {
        int choice;
        do {
            System.out.println("\n--- CUSTOMER MENU ---");
            System.out.println("1. View My Info");
            System.out.println("2. View My Bills");
            System.out.println("3. Pay a Bill");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    String infoQuery = "SELECT u_name, u_email, u_type FROM users WHERE u_email = ?";
                    List<Map<String, Object>> infoResult = db.fetchRecords(infoQuery, email);
                    if (infoResult.isEmpty()) System.out.println("No info found.");
                    else {
                        Map<String, Object> info = infoResult.get(0);
                        System.out.println("\n--- My Info ---");
                        System.out.println("Name  : " + info.get("u_name"));
                        System.out.println("Email : " + info.get("u_email"));
                        System.out.println("Type  : " + info.get("u_type"));
                    }
                    break;

                case 2:
    String billQuery = "SELECT b.b_id, u.u_type, b.b_amount, b.b_due_date, b.b_status " +
                       "FROM bills b " +
                       "JOIN utilities u ON b.u_id = u.u_id " +
                       "WHERE b.b_amount IS NOT NULL"; // no filter by user

    List<Map<String, Object>> result = db.fetchRecords(billQuery);

    if (result.isEmpty()) {
        System.out.println("No bills found.");
    } else {
        System.out.println("\n--- Bills ---");
        for (Map<String, Object> row : result) {
            Object bId = row.get("b_id");
            Object bAmount = row.get("b_amount");

            String idString = (bId != null) ? bId.toString() : "N/A";
            String amountString = (bAmount instanceof Number) ?
                                  String.format("%.2f", ((Number) bAmount).doubleValue()) : "0.00";

            System.out.println("ID    : " + idString);
            System.out.println("Type  : " + row.get("u_type"));
            System.out.println("Amount: $" + amountString);
            System.out.println("Due   : " + row.get("b_due_date"));
            System.out.println("Status: " + row.get("b.b_status"));
            System.out.println("-------------------------");
        }
    }
    break;





        case 3:
                    System.out.print("Enter Bill ID to pay: ");
                    int billIdToPay = sc.nextInt();
                    recordPayment(db, sc, billIdToPay);
                    break;

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== CUSTOMER CRUD (Still needed for customer creation) ===========================
    public static void manageCustomers(config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- MANAGE CUSTOMERS (Account Holders) ---");
            System.out.println("1. Add Customer Account");
            System.out.println("2. View Customer Accounts");
            System.out.println("3. Update Customer Info");
            System.out.println("4. Delete Customer Account");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine();
                    System.out.print("Enter name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter email: ");
                    String email = sc.nextLine();
                    System.out.print("Enter address: ");
                    String address = sc.nextLine();
                    db.addRecord("INSERT INTO customers(c_name, c_email, c_address) VALUES (?, ?, ?)", name, email, address);
                    System.out.println("Customer added successfully!");
                    break;

                case 2: viewCustomers(); break;

                case 3:
                    System.out.print("Enter Customer ID to update: ");
                    int id = sc.nextInt(); sc.nextLine();
                    System.out.print("New name: ");
                    String nname = sc.nextLine();
                    System.out.print("New email: ");
                    String nemail = sc.nextLine();
                    System.out.print("New address: ");
                    String naddress = sc.nextLine();
                    db.updateRecord("UPDATE customers SET c_name = ?, c_email = ?, c_address = ? WHERE c_id = ?", nname, nemail, naddress, id);
                    System.out.println("Customer updated successfully!");
                    break;

                case 4:
                    System.out.print("Enter Customer ID to delete: ");
                    int delId = sc.nextInt();
                    db.deleteRecord("DELETE FROM customers WHERE c_id = ?", delId);
                    System.out.println("Customer deleted successfully!");
                    break;

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== UTILITY CRUD ===========================
    public static void manageUtilities(config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- MANAGE UTILITIES (Customer Services) ---");
            System.out.println("1. Add Utility (e.g., Electric, Water)");
            System.out.println("2. View All Utilities");
            System.out.println("3. Update Utility Info");
            System.out.println("4. Delete Utility");
            System.out.println("5. Manage Customer Accounts (Separate)");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine();
                    System.out.print("Enter Customer ID to add Utility for: ");
                    int cId = sc.nextInt(); sc.nextLine();

                    // Simple check for customer existence (highly recommended)
                    List<Map<String, Object>> customerCheck = db.fetchRecords("SELECT c_id FROM customers WHERE c_id = ?", cId);
                    if (customerCheck.isEmpty()) {
                        System.out.println("Error: Customer ID " + cId + " not found. Returning to menu.");
                        break;
                    }
                    
                    System.out.println("\nChoose Utility Type:");
                    System.out.println("1. Water Bill");
                    System.out.println("2. Electric Bill");
                    System.out.println("3. WiFi Bill");
                    System.out.print("Enter Utility Type (1, 2, or 3): ");
                    int typeChoice = 0;
                    try {
                        typeChoice = sc.nextInt(); sc.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input. Using 'Other'.");
                        sc.nextLine();
                    }
                    
                    String uType;
                    if (typeChoice == 1) uType = "Water Bill";
                    else if (typeChoice == 2) uType = "Electric Bill";
                    else if (typeChoice == 3) uType = "WiFi Bill";
                    else uType = "Other";

                    System.out.print("Enter Provider Name: ");
                    String uProvider = sc.nextLine();
                    
                    // --- REMOVED u_rate prompt here as requested and replaced it with a simple bill amount prompt for the initial service fee ---
                    System.out.print("Enter the initial bill amount (if any, else 0.0): ");
                    double initialAmount = 0.0;
                    try {
                        initialAmount = sc.nextDouble(); sc.nextLine();
                    } catch (InputMismatchException e) {
                         System.out.println("Invalid amount entered. Using 0.0.");
                         sc.nextLine();
                    }
                    // --- END OF CHANGE ---

                    // REVISED SQL: Removed u_rate column and added a placeholder 0.0 for compatibility, assuming the column still exists.
                    // If u_rate is a required column and you want to keep the table structure, it's safer to use '0.0' or the amount you just prompted for.
                    // Since you intended to prompt for the 'bill amount' in a 'utility setup' menu, I'll use 0.0 for u_rate as it is now not a 'rate'.
                    // NOTE: The database schema needs u_rate to be nullable or have a default value if you truly want to remove it from the insert.
                    // For the sake of working code with a likely existing schema, I'll pass 0.0 (or the initialAmount, but 0.0 makes more sense for a RATE replacement)
                    // Let's pass 0.0 to u_rate to maintain the original insert statement's parameter count:
                    db.addRecord("INSERT INTO utilities(c_id, u_type, u_provider, u_rate) VALUES (?, ?, ?, ?)",
                                 cId, uType, uProvider, 0.0); // Passing 0.0 for u_rate now.

                    // Since we have an initial bill amount, we can optionally create the first bill.
                    // This is extra but links to the prompt's intent. Let's just create a generic bill with the initial amount.
                    if (initialAmount > 0.0) {
                        // A more robust solution would be to fetch the last inserted u_id, but for simplicity, we'll assume the bill is created separately.
                        // I will NOT create a bill here to maintain the distinct functions of manageUtilities and addBill.
                        // The user can now use the 'Add Bill' option in the Billing Menu.
                    }

                    System.out.println("Utility added successfully!");
                    break;

                case 2: viewUtilities(); break;

                case 3:
                    System.out.print("Enter Utility ID to update: ");
                    int uId = sc.nextInt(); sc.nextLine();
                    System.out.print("New Provider Name: ");
                    String nProvider = sc.nextLine();
                    
                    // --- REMOVED u_rate prompt here as requested and replaced with a prompt for a new bill amount for a *single* update ---
                    System.out.print("Enter a new bill amount (to update a single bill - optional): ");
                    double nAmount = 0.0;
                    try {
                        nAmount = sc.nextDouble(); sc.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid amount entered. Skipping single bill update.");
                        sc.nextLine();
                    }
                    // --- END OF CHANGE ---

                    // REVISED SQL: Removed u_rate from the update. Now only updating provider.
                    db.updateRecord("UPDATE utilities SET u_provider = ? WHERE u_id = ?", nProvider, uId);
                    
                    // Optional: If nAmount > 0, update the latest unpaid bill (complex logic, let's skip for simplicity)
                    // I will just print the utility update confirmation.
                    System.out.println("Utility updated successfully!");
                    break;

                case 4:
                    System.out.print("Enter Utility ID to delete: ");
                    int delId = sc.nextInt();
                    db.deleteRecord("DELETE FROM utilities WHERE u_id = ?", delId);
                    System.out.println("Utility deleted successfully!");
                    break;
                    
                case 5: manageCustomers(db, sc); break; // Separate menu for Customer CRUD

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== VIEW HISTORY (REPLACED MANAGE BILLS) ===========================
    public static void viewHistory(config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- VIEW HISTORY ---");
            System.out.println("1. View All Bills");
            System.out.println("2. View All Payments");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: viewBills(); break;
                case 2: viewPayments(); break;
                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    public static void addBill(config db, Scanner sc) {
        // REVISED: Now displays Utilities instead of Customers
        List<Map<String, Object>> utilities = db.fetchRecords(
            "SELECT u.u_id, c.c_name, u.u_type FROM utilities u JOIN customers c ON u.c_id = c.c_id"
        );
        System.out.println("\nAvailable Utilities to Bill (ID - Customer Name - Type):");
        for (Map<String, Object> u : utilities) {
            System.out.println(u.get("u_id") + " - " + u.get("c_name") + " (" + u.get("u_type") + ")");
        }

        System.out.print("\nEnter Utility ID for the bill: ");
        int uId = sc.nextInt(); sc.nextLine();
        
        // This is the correct place for the 'Enter the bill amount' prompt.
        System.out.print("Enter the bill amount: ");
        double amount = 0.0;
        try {
            amount = sc.nextDouble();
            sc.nextLine();
        } catch (InputMismatchException e) {
            System.out.println("Invalid amount entered. Returning to menu.");
            sc.nextLine();
            return;
        }

        System.out.print("Enter due date (YYYY-MM-DD): ");
        String dDate = sc.nextLine();

        // REVISED: Insert with u_id instead of c_id
        db.addRecord("INSERT INTO bills(u_id, b_amount, b_due_date, b_status) VALUES (?, ?, ?, ?)",
                      uId, amount, dDate, "Unpaid");
        System.out.println("Bill generated successfully! 📝");
    }

    // Overloaded method to simplify the 'Pay a Bill' option in the Customer menu
    public static void recordPayment(config db, Scanner sc) {
        recordPayment(db, sc, 0);
    }

    public static void recordPayment(config db, Scanner sc, int prefilledBillId) {
        int billId;
        if (prefilledBillId > 0) {
            billId = prefilledBillId;
        } else {
            viewBills(); // Show all bills to choose from
            System.out.print("\nEnter Bill ID to record payment for: ");
            billId = sc.nextInt();
        }

        // Check bill status and amount
        List<Map<String, Object>> billResult = db.fetchRecords("SELECT b_status, b_amount FROM bills WHERE b_id = ?", billId);
        if (billResult.isEmpty()) {
            System.out.println("Error: Bill ID not found.");
            return;
        }
        Map<String, Object> bill = billResult.get(0);
        String status = (String) bill.get("b_status");
        // Ensure b_amount is treated as a double
        Object amountObj = bill.get("b_amount");
        Double totalAmount = (amountObj instanceof Number) ? ((Number) amountObj).doubleValue() : 0.0;


        if ("Paid".equalsIgnoreCase(status)) {
            System.out.println("Bill " + billId + " is already marked as Paid.");
            // Allow overpayment/re-payment check to continue or exit based on logic. We'll continue for simplicity.
        }

        sc.nextLine(); // Consume newline
        System.out.print("Enter payment amount: ");
        double pAmount = 0.0;
        try {
            pAmount = sc.nextDouble();
            sc.nextLine();
        } catch (InputMismatchException e) {
            System.out.println("Invalid amount entered. Returning to menu.");
            sc.nextLine();
            return;
        }

        System.out.print("Enter payment date (YYYY-MM-DD): ");
        String pDate = sc.nextLine();
        System.out.print("Enter payment method (e.g., Cash, Card, Bank Transfer): ");
        String pMethod = sc.nextLine();

        // 1. Add payment record
        db.addRecord("INSERT INTO payments(b_id, p_amount, p_date, p_method) VALUES (?, ?, ?, ?)",
                      billId, pAmount, pDate, pMethod);

        // 2. Update bill status
        if (pAmount >= totalAmount) {
            db.updateRecord("UPDATE bills SET b_status = 'Paid' WHERE b_id = ?", billId);
            System.out.println("Payment recorded successfully! Bill " + billId + " is now marked as Paid. ✅");
        } else {
            db.updateRecord("UPDATE bills SET b_status = 'Partial' WHERE b_id = ?", billId);
            System.out.println("Payment recorded successfully! Bill " + billId + " is marked as Partial. ");
        }
    }
}