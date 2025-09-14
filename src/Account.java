public class Account {
    private String cardNumber;
    private String ownerUsername;
    private double balance;

    public Account(String cardNumber, String ownerUsername, double initialBalance) {
        this.cardNumber = cardNumber;
        this.ownerUsername = ownerUsername;
        this.balance = initialBalance;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        this.balance += amount;
    }

    public boolean withdraw(double amount) {
        if (this.balance >= amount) {
            this.balance -= amount;
            return true;
        }
        return false;
    }
}