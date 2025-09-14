public class User {
    private String username;
    private String password;
    private String customerId;
    private String name;
    private String surname;
    private String actualAddress;
    private String registrationAddress;
    private String fin;
    private String passportExpiryDate;
    private String role;

    public User(String username, String password, String customerId, String name, String surname, String actualAddress, String registrationAddress, String fin, String passportExpiryDate, String role) {
        this.username = username;
        this.password = password;
        this.customerId = customerId;
        this.name = name;
        this.surname = surname;
        this.actualAddress = actualAddress;
        this.registrationAddress = registrationAddress;
        this.fin = fin;
        this.passportExpiryDate = passportExpiryDate;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getPassportExpiryDate() {
        return passportExpiryDate;
    }

    public String getRole() {
        return role;
    }
}