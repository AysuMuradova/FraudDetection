import java.util.HashMap;
import java.util.Map;

public class Bank {
    private final Map<String, Account> accounts = new HashMap<>();

    public void addAccount(String cardNumber, String ownerUsername, double initialBalance) {
        Account newAccount = new Account(cardNumber, ownerUsername, initialBalance);
        accounts.put(cardNumber, newAccount);
        System.out.println(ownerUsername + " üçün yeni hesab (" + cardNumber + ") yaradıldı. Balans: " + initialBalance + " AZN");
    }

    public boolean transferMoney(String fromCardNumber, String toCardNumber, double amount) {
        Account fromAccount = accounts.get(fromCardNumber);
        Account toAccount = accounts.get(toCardNumber);

        if (fromAccount == null || toAccount == null) {
            System.out.println("Hesab tapılmadı.");
            return false;
        }

        if (fromAccount.withdraw(amount)) {
            toAccount.deposit(amount);
            System.out.printf("Pul uğurla köçürüldü: %.2f AZN\n", amount);
            return true;
        } else {
            System.out.println("Balansda kifayət qədər vəsait yoxdur.");
            return false;
        }
    }

    public void deposit(String cardNumber, double amount) {
        Account account = accounts.get(cardNumber);
        if (account == null) {
            System.out.println("Hesab tapılmadı.");
            return;
        }
        account.deposit(amount);
        System.out.printf("Hesabınıza %.2f AZN məbləğində pul yatırıldı.\n", amount);
    }

    public void showBalance(String cardNumber) {
        Account account = accounts.get(cardNumber);
        if (account == null) {
            System.out.println("Hesab tapılmadı.");
            return;
        }
        System.out.printf("Hesabın balansı: %.2f AZN\n", account.getBalance());
    }
}