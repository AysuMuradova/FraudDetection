import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FraudDetectionService {

    private static final double MAX_TRANSFER_AMOUNT = 200.0;
    private static final double MAX_DEPOSIT_AMOUNT = 500.0;
    private static final int MAX_TRANSACTIONS_PER_USER = 2;

    private final Map<String, Integer> transactionCounts = new HashMap<>();
    private final List<Transaction> pendingTransactions = new ArrayList<>();



    public boolean validateUser(User user) {
        try {
            LocalDate expiryDate = LocalDate.parse(user.getPassportExpiryDate(), DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            if (LocalDate.now().isAfter(expiryDate)) {
                logBlockedTransaction(user.getUsername(), "Şəxsiyyət vəsiqəsinin müddəti bitib.");
                System.out.println("XƏBƏRDARLIQ: Şəxsiyyət vəsiqəsinin müddəti bitmişdir. Əməliyyat bloklandı.");
                return false;
            }
        } catch (Exception e) {
            System.out.println("Səhv: Şəxsiyyət vəsiqəsi tarixinin formatı səhvdir.");
            return false;
        }
        return true;
    }

    public boolean checkTransactionLimits(String type, double amount) {
        if (type.equals("transfer") && amount > MAX_TRANSFER_AMOUNT) {
            logBlockedTransaction(null, "Göndərilən pul miqdarı limitdən çoxdur. (" + amount + " > " + MAX_TRANSFER_AMOUNT + " AZN)");
            System.out.printf(" Bloklandı: Göndərilən pul miqdarı limitdən çoxdur (%.2f AZN).\n", amount);
            return false;
        }
        if (type.equals("deposit") && amount > MAX_DEPOSIT_AMOUNT) {
            logBlockedTransaction(null, "Gələn pul miqdarı limitdən çoxdur. (" + amount + " > " + MAX_DEPOSIT_AMOUNT + " AZN)");
            System.out.printf(" Bloklandı: Gələn pul miqdarı limitdən çoxdur (%.2f AZN).\n", amount);
            return false;
        }
        return true;
    }

    public boolean checkTransactionCounts(User user) {
        String username = user.getUsername();
        int count = transactionCounts.getOrDefault(username, 0);

        if (count >= MAX_TRANSACTIONS_PER_USER) {
            logBlockedTransaction(username, "Əməliyyat sayı limitdən çoxdur.");
            return false;
        }

        transactionCounts.put(username, count + 1);
        return true;
    }

    public void addPendingTransaction(Transaction transaction) {
        pendingTransactions.add(transaction);
        System.out.println(" Şübhəli əməliyyat aşkarlanmışdır. Admin təsdiqi gözlənilir: " + transaction.getFromCardNumber() + " -> " + transaction.getToCardNumber());
    }

    public List<Transaction> getPendingTransactions() {
        return pendingTransactions;
    }


    public Transaction processPendingTransaction(int index, boolean approve) {
        if (index >= 0 && index < pendingTransactions.size()) {
            Transaction transaction = pendingTransactions.get(index);
            if (approve) {
                transaction.setStatus("APPROVED");
                System.out.println(" Əməliyyat admin tərəfindən təsdiqləndi.");
                logApprovedTransaction(transaction); // Təsdiq olunan əməliyyatı log faylına yazırıq
                pendingTransactions.remove(index);
                return transaction;
            } else {
                transaction.setStatus("REJECTED");
                logBlockedTransaction(null, "Admin tərəfindən rədd edildi: " + transaction.getFromCardNumber() + " -> " + transaction.getToCardNumber());
                System.out.println(" Əməliyyat admin tərəfindən rədd edildi.");
                pendingTransactions.remove(index);
                return null;
            }
        }
        return null;
    }


    private void logBlockedTransaction(String username, String reason) {
        try (FileWriter writer = new FileWriter("blocked_transactions.log", true)) {
            String logEntry = String.format("Zaman: %s | İstifadəçi: %s | Səbəb: %s\n", LocalDateTime.now(), username != null ? username : "Naməlum", reason);
            writer.write(logEntry);
        } catch (IOException e) {
            System.out.println("Log faylına yazılarkən xəta baş verdi: " + e.getMessage());
        }
    }
    private void logApprovedTransaction(Transaction transaction) {
        try (FileWriter writer = new FileWriter("approved_transactions.log", true)) {
            String logEntry = String.format("Zaman: %s | Təsdiqlənmiş əməliyyat: %s -> %s | Məbləğ: %.2f AZN\n",
                    LocalDateTime.now(),
                    transaction.getFromCardNumber(),
                    transaction.getToCardNumber(),
                    transaction.getAmount());
            writer.write(logEntry);
        } catch (IOException e) {
            System.out.println("Log faylına yazılarkən xəta baş verdi: " + e.getMessage());
        }
    }
}