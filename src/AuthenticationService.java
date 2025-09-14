import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class AuthenticationService {
    private final Map<String, User> users = new HashMap<>();
    private final Scanner scanner = new Scanner(System.in);
    private final Bank bank = new Bank();
    private final FraudDetectionService fraudService = new FraudDetectionService();

    public AuthenticationService() {
        User sampleUser1 = new User("user1", "pass123", "CUST001", "Əli", "Əliyev", "Bakı", "Bakı", "1A2B3C", "31.12.2030", "user");
        User sampleUser2 = new User("admin", "admin123", "ADMIN01", "Admin", "Adminov", "İdarə", "İdarə", "9999999", "31.12.2050", "admin");
        User sampleUser3 = new User("user3", "user123", "CUST002", "Veli", "Veliyev", "Baki", "Baki", "777777", "31.12.2050", "user");

        users.put(sampleUser1.getUsername(), sampleUser1);
        users.put(sampleUser2.getUsername(), sampleUser2);
        users.put(sampleUser3.getUsername(), sampleUser3);


        bank.addAccount("4571-0011-2233-4455", sampleUser1.getUsername(), 5000.0);
        bank.addAccount("4571-0022-3344-5566", sampleUser3.getUsername(), 100.0);

    }

    public void start() {
        System.out.println("Sistemə xoş gəlmisiniz!");
        while (true) {
            System.out.println("\n--- Hesabınıza daxil olun ---");
            System.out.print("İstifadəçi adı: ");
            String username = scanner.nextLine();
            System.out.print("Şifrə: ");
            String password = scanner.nextLine();

            User loggedInUser = login(username, password);
            if (loggedInUser != null) {
                System.out.println("Daxil oldunuz!");
                if (loggedInUser.getRole().equals("admin")) {
                    showAdminMenu();
                } else {
                    showUserMenu(loggedInUser);
                }
            } else {
                System.out.println("İstifadəçi adı və ya şifrə səhvdir.");
                System.out.print("Qeydiyyatdan keçmək istəyirsinizmi? (bəli/xeyr): ");
                String answer = scanner.nextLine();
                if (answer.equalsIgnoreCase("bəli")) {
                    register();
                } else {
                    System.out.println("Çıxış edilir.");
                    return; // Proqramı tamamilə bağlamaq üçün
                }
            }
        }
    }

    public User login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    private void showUserMenu(User user) {
        while (true) {
            System.out.println("\n--- İstifadəçi Menyu ---");
            System.out.println("1. Pul köçür");
            System.out.println("2. Balansı artır");
            System.out.println("3. Balansı göstər");
            System.out.println("4. Çıxış");
            System.out.println("5. Hesabdan çıxış"); // Yeni seçim
            System.out.print("Seçiminiz: ");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    transferMoney(user);
                    break;
                case "2":
                    depositMoney(user);
                    break;
                case "3":
                    showBalance(user);
                    break;
                case "4":
                    System.out.println("Hesabınızdan çıxış edildi.");
                    return;
                case "5":
                    System.out.println("Hesabınızdan çıxış edildi. Başqa hesab ilə daxil ola bilərsiniz.");
                    return; // Login menyusuna qayıtmaq üçün
                default:
                    System.out.println("Yanlış seçim. Yenidən cəhd edin.");
            }
        }
    }

    private void showAdminMenu() {
        while (true) {
            System.out.println("\n--- Admin Menyu ---");
            System.out.println("1. Şübhəli əməliyyatları nəzərdən keçir");
            System.out.println("2. Çıxış");
            System.out.println("3. Hesabdan çıxış"); // Yeni seçim
            System.out.print("Seçiminiz: ");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    reviewPendingTransactions();
                    break;
                case "2":
                    System.out.println("Admin hesabından çıxış edildi.");
                    return;
                case "3":
                    System.out.println("Admin hesabından çıxış edildi. Başqa hesab ilə daxil ola bilərsiniz.");
                    return; // Login menyusuna qayıtmaq üçün
                default:
                    System.out.println("Yanlış seçim. Yenidən cəhd edin.");
            }
        }
    }

    private void reviewPendingTransactions() {
        List<Transaction> pending = fraudService.getPendingTransactions();
        if (pending.isEmpty()) {
            System.out.println("Gözləmədə olan əməliyyat yoxdur.");
            return;
        }

        for (int i = 0; i < pending.size(); i++) {
            Transaction t = pending.get(i);
            System.out.println((i + 1) + ". " + t.getFromCardNumber() + " -> " + t.getToCardNumber() + ", Məbləğ: " + t.getAmount());
        }

        System.out.print("Təsdiqləmək (T) və ya rədd etmək (R) üçün əməliyyat nömrəsini seçin (Məs: T1 və ya R1): ");
        String input = scanner.nextLine();
        if (input.length() > 1) {
            String action = input.substring(0, 1).toUpperCase();
            try {
                int index = Integer.parseInt(input.substring(1)) - 1;
                boolean approve = action.equals("T");

                Transaction approvedTransaction = fraudService.processPendingTransaction(index, approve);

                if (approvedTransaction != null) {
                    bank.transferMoney(approvedTransaction.getFromCardNumber(), approvedTransaction.getToCardNumber(), approvedTransaction.getAmount());
                }
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                System.out.println("Yanlış format və ya əməliyyat nömrəsi.");
            }
        }
    }

    private void transferMoney(User user) {
        if (!fraudService.validateUser(user)) {
            return;
        }

        System.out.print("Pul göndərəcəyiniz kart nömrəsi: ");
        String fromCardNumber = scanner.nextLine();

        System.out.print("Pul alacaq kart nömrəsi: ");
        String toCardNumber = scanner.nextLine();

        System.out.print("Məbləğ: ");
        double amount = Double.parseDouble(scanner.nextLine());

        if (!fraudService.checkTransactionLimits("transfer", amount) || !fraudService.checkTransactionCounts(user)) {
            Transaction newTransaction = new Transaction(fromCardNumber, toCardNumber, amount);
            fraudService.addPendingTransaction(newTransaction);
            return;
        }

        bank.transferMoney(fromCardNumber, toCardNumber, amount);
    }

    private void depositMoney(User user) {
        if (!fraudService.validateUser(user)) {
            return;
        }

        System.out.print("Pul yatırılacaq kart nömrəsi: ");
        String toCardNumber = scanner.nextLine();

        System.out.print("Yatırılacaq məbləğ: ");
        double amount = Double.parseDouble(scanner.nextLine());

        if (!fraudService.checkTransactionLimits("deposit", amount)) {
            Transaction newTransaction = new Transaction(null, toCardNumber, amount);
            fraudService.addPendingTransaction(newTransaction);
            return;
        }

        bank.deposit(toCardNumber, amount);
    }

    private void showBalance(User user) {
        System.out.print("Balansını görmək istədiyiniz kart nömrəsi: ");
        String cardNumber = scanner.nextLine();
        bank.showBalance(cardNumber);
    }

    public void register() {
        System.out.println("\n--- Qeydiyyat ---");
        System.out.print("Yeni istifadəçi adı: ");
        String username = scanner.nextLine();
        if (users.containsKey(username)) {
            System.out.println("Bu istifadəçi adı artıq mövcuddur.");
            return;
        }

        System.out.print("Şifrə: ");
        String password = scanner.nextLine();
        String customerId = "CUST" + (users.size() + 1);
        String cardNumber = "4571-" + (int)(Math.random() * 9000 + 1000) + "-" + (int)(Math.random() * 9000 + 1000) + "-" + (int)(Math.random() * 9000 + 1000);
        System.out.print("Ad: ");
        String name = scanner.nextLine();
        System.out.print("Soyad: ");
        String surname = scanner.nextLine();
        System.out.print("Faktiki ünvan: ");
        String actualAddress = scanner.nextLine();
        System.out.print("Qeydiyyat ünvanı: ");
        String registrationAddress = scanner.nextLine();
        System.out.print("FİN kodu: ");
        String fin = scanner.nextLine();
        System.out.print("Şəxsiyyət vəsiqəsinin bitmə tarixi (gün.ay.il): ");
        String passportExpiryDate = scanner.nextLine();

        User newUser = new User(username, password, customerId, name, surname, actualAddress, registrationAddress, fin, passportExpiryDate, "user");
        users.put(username, newUser);
        bank.addAccount(cardNumber, username, 0.0);
        System.out.println("Qeydiyyat uğurla tamamlandı. Müştəri nömrəniz: " + customerId);
        System.out.println("Kart nömrəniz: " + cardNumber);
    }


}