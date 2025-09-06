import java.sql.*;
import java.util.Scanner;

public class ATMApplication {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection(); // open once
            ATMServiceImpl atm = new ATMServiceImpl(conn);

            System.out.print("Enter Account Number: ");
            int accNo = sc.nextInt();
            System.out.print("Enter PIN: ");
            String pin = sc.next();

            // validate login
            boolean loggedIn = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT name FROM users WHERE account_no = ? AND pin = ? AND status = 'active'")) {

                ps.setInt(1, accNo);
                ps.setString(2, pin);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        loggedIn = true;
                        System.out.println("\nWelcome, " + rs.getString("name") + "!");
                    } else {
                        System.out.println("Invalid credentials or inactive account. Exiting.");
                        return;
                    }
                }
            }

            while (loggedIn) {
                System.out.println("\n--- ATM MENU ---");
                System.out.println("1. Balance Inquiry");
                System.out.println("2. Withdraw");
                System.out.println("3. Deposit");
                System.out.println("4. Transfer");
                System.out.println("5. Change PIN");
                System.out.println("6. Mini Statement");
                System.out.println("7. Exit");
                System.out.print("Enter choice: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        atm.balanceInquiry(accNo);
                        break;
                    case 2:
                        System.out.print("Enter amount to withdraw: ");
                        double wAmt = sc.nextDouble();
                        atm.withdraw(accNo, wAmt);
                        break;
                    case 3:
                        System.out.print("Enter amount to deposit: ");
                        double dAmt = sc.nextDouble();
                        atm.deposit(accNo, dAmt);
                        break;
                    case 4:
                        System.out.print("Enter receiver account number: ");
                        int recv = sc.nextInt();
                        System.out.print("Enter amount to transfer: ");
                        double tAmt = sc.nextDouble();
                        atm.transfer(accNo, recv, tAmt);
                        break;
                    case 5:
                        System.out.print("Enter old PIN: ");
                        String oldPin = sc.next();
                        System.out.print("Enter new PIN: ");
                        String newPin = sc.next();
                        atm.changePin(accNo, oldPin, newPin);
                        break;
                    case 6:
                        atm.printMiniStatement(accNo);
                        break;
                    case 7:
                        System.out.println("Thank you for using the ATM. Goodbye!");
                        loggedIn = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            try {
                if (conn != null) conn.close(); // close only once at the very end
            } catch (SQLException ignore) {}
            sc.close();
        }
    }
}
