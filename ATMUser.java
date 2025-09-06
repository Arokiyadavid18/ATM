public class ATMUser {
    private int accountNo;
    private String name;
    private String pin;
    private double balance;
    private String status;

    public ATMUser(int accountNo, String name, String pin, double balance, String status) {
        this.accountNo = accountNo;
        this.name = name;
        this.pin = pin;
        this.balance = balance;
        this.status = status;
    }

    public int getAccountNo() { return accountNo; }
    public String getName() { return name; }
    public String getPin() { return pin; }
    public double getBalance() { return balance; }
    public String getStatus() { return status; }

    public void setBalance(double balance) { this.balance = balance; }
    public void setPin(String pin) { this.pin = pin; }
    public void setStatus(String status) { this.status = status; }
}

