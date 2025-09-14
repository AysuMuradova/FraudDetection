public class Transaction {
    private String fromCardNumber;
    private String toCardNumber;
    private double amount;
    private String status;

    public Transaction(String fromCardNumber, String toCardNumber, double amount) {
        this.fromCardNumber = fromCardNumber;
        this.toCardNumber = toCardNumber;
        this.amount = amount;
        this.status = "PENDING";
    }

    public String getFromCardNumber() {
        return fromCardNumber;
    }

    public String getToCardNumber() {
        return toCardNumber;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}