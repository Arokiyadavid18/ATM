import java.sql.*;

public class ATMServiceImpl implements ATMOperations {
   private Connection conn;
   
    public ATMServiceImpl(Connection conn) {
        this.conn = conn;
    }
    @Override
    public void balanceInquiry(int accountNo) {
        String sql = "SELECT balance FROM users WHERE account_no = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.printf("Available Balance: %.2f%n", rs.getDouble("balance"));
                } else {
                    System.out.println("Account not found.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error during balance inquiry: " + e.getMessage());
        }
    }

    @Override
    public void withdraw(int accountNo, double amount) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // check balance
            try (PreparedStatement psSelect = conn.prepareStatement("SELECT balance FROM users WHERE account_no = ?")) {
                psSelect.setInt(1, accountNo);
                try (ResultSet rs = psSelect.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Account not found.");
                        conn.rollback();
                        return;
                    }
                    double balance = rs.getDouble("balance");
                    if (balance < amount) {
                        System.out.println("Insufficient balance.");
                        conn.rollback();
                        return;
                    }

                    // update balance
                    try (PreparedStatement psUpdate = conn.prepareStatement("UPDATE users SET balance = ? WHERE account_no = ?")) {
                        psUpdate.setDouble(1, balance - amount);
                        psUpdate.setInt(2, accountNo);
                        psUpdate.executeUpdate();
                    }

                    // insert txn
                    try (PreparedStatement psInsert = conn.prepareStatement("INSERT INTO transactions(account_no, type, amount) VALUES(?,?,?)")) {
                        psInsert.setInt(1, accountNo);
                        psInsert.setString(2, "Withdraw");
                        psInsert.setDouble(3, amount);
                        psInsert.executeUpdate();
                    }

                    conn.commit();
                    System.out.printf("Withdrawal successful. New balance: %.2f%n", balance - amount);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error during withdrawal: " + e.getMessage());
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
        }
    }

    @Override
    public void deposit(int accountNo, double amount) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psUpdate = conn.prepareStatement("UPDATE users SET balance = balance + ? WHERE account_no = ?")) {
                psUpdate.setDouble(1, amount);
                psUpdate.setInt(2, accountNo);
                int updated = psUpdate.executeUpdate();
                if (updated == 0) {
                    System.out.println("Account not found.");
                    conn.rollback();
                    return;
                }
            }

            try (PreparedStatement psInsert = conn.prepareStatement("INSERT INTO transactions(account_no, type, amount) VALUES(?,?,?)")) {
                psInsert.setInt(1, accountNo);
                psInsert.setString(2, "Deposit");
                psInsert.setDouble(3, amount);
                psInsert.executeUpdate();
            }

            conn.commit();
            System.out.println("Deposit successful.");
        } catch (SQLException e) {
            System.err.println("Error during deposit: " + e.getMessage());
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
        }
    }

    @Override
    public void transfer(int fromAccount, int toAccount, double amount) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // check sender balance
            double fromBalance;
            try (PreparedStatement psFrom = conn.prepareStatement("SELECT balance FROM users WHERE account_no = ?")) {
                psFrom.setInt(1, fromAccount);
                try (ResultSet rs = psFrom.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Sender account not found.");
                        conn.rollback();
                        return;
                    }
                    fromBalance = rs.getDouble("balance");
                    if (fromBalance < amount) {
                        System.out.println("Insufficient balance in sender account.");
                        conn.rollback();
                        return;
                    }
                }
            }

            // check receiver exists
            try (PreparedStatement psTo = conn.prepareStatement("SELECT account_no FROM users WHERE account_no = ?")) {
                psTo.setInt(1, toAccount);
                try (ResultSet rs = psTo.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Receiver account not found.");
                        conn.rollback();
                        return;
                    }
                }
            }

            // deduct from sender
            try (PreparedStatement psUpdateFrom = conn.prepareStatement("UPDATE users SET balance = ? WHERE account_no = ?")) {
                psUpdateFrom.setDouble(1, fromBalance - amount);
                psUpdateFrom.setInt(2, fromAccount);
                psUpdateFrom.executeUpdate();
            }

            // credit to receiver
            try (PreparedStatement psUpdateTo = conn.prepareStatement("UPDATE users SET balance = balance + ? WHERE account_no = ?")) {
                psUpdateTo.setDouble(1, amount);
                psUpdateTo.setInt(2, toAccount);
                psUpdateTo.executeUpdate();
            }

            // insert both transactions
            try (PreparedStatement psInsert = conn.prepareStatement("INSERT INTO transactions(account_no, type, amount) VALUES(?,?,?)")) {
                psInsert.setInt(1, fromAccount);
                psInsert.setString(2, "Transfer-Debit");
                psInsert.setDouble(3, amount);
                psInsert.executeUpdate();

                psInsert.setInt(1, toAccount);
                psInsert.setString(2, "Transfer-Credit");
                psInsert.setDouble(3, amount);
                psInsert.executeUpdate();
            }

            conn.commit();
            System.out.println("Transfer successful.");
        } catch (SQLException e) {
            System.err.println("Error during transfer: " + e.getMessage());
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
        }
    }

    @Override
    public void changePin(int accountNo, String oldPin, String newPin) {
        String selectSql = "SELECT pin FROM users WHERE account_no = ?";
        String updateSql = "UPDATE users SET pin = ? WHERE account_no = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psSelect = conn.prepareStatement(selectSql)) {

            psSelect.setInt(1, accountNo);
            try (ResultSet rs = psSelect.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Account not found.");
                    return;
                }
                String currentPin = rs.getString("pin");
                if (!currentPin.equals(oldPin)) {
                    System.out.println("Old PIN is incorrect.");
                    return;
                }
            }

            try (PreparedStatement psUpdate = DatabaseConnection.getConnection().prepareStatement(updateSql)) {
                psUpdate.setString(1, newPin);
                psUpdate.setInt(2, accountNo);
                psUpdate.executeUpdate();
            }

            System.out.println("PIN changed successfully.");
        } catch (SQLException e) {
            System.err.println("Error during PIN change: " + e.getMessage());
        }
    }

    @Override
    public void printMiniStatement(int accountNo) {
        String sql = "SELECT txn_id, type, amount, date_time FROM transactions WHERE account_no = ? ORDER BY date_time DESC LIMIT 5";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- Mini Statement (Latest 5) ---");
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("%d | %s | %.2f | %s%n",
                            rs.getInt("txn_id"),
                            rs.getString("type"),
                            rs.getDouble("amount"),
                            rs.getTimestamp("date_time").toString());
                }
                if (!found) {
                    System.out.println("No transactions found.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching mini statement: " + e.getMessage());
        }
    }
}
//public class ATMServiceImpl {
 


    // use this.conn for all queries

