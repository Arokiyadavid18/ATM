public interface ATMOperations {
    void balanceInquiry(int accountNo);
    void withdraw(int accountNo, double amount);
    void deposit(int accountNo, double amount);
    void transfer(int fromAccount, int toAccount, double amount);
    void changePin(int accountNo, String oldPin, String newPin);
    void printMiniStatement(int accountNo);
}

