import java.sql.Timestamp;

public class Transaction {
    private int txnId;
    private int accountNo;
    private String type;
    private double amount;
    private Timestamp dateTime;

    public Transaction(int txnId, int accountNo, String type, double amount, Timestamp dateTime) {
        this.txnId = txnId;
        this.accountNo = accountNo;
        this.type = type;
        this.amount = amount;
        this.dateTime = dateTime;
    }

    public int getTxnId() { return txnId; }
    public int getAccountNo() { return accountNo; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public Timestamp getDateTime() { return dateTime; }
}


