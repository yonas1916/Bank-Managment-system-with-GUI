package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final AtomicLong ID_GENERATOR =
            new AtomicLong(System.currentTimeMillis());

    private String customerId;
    private String name;
    private String email;
    private String phone;
    private String address;
    private List<String> accountNumbers;

    public Customer(String name, String email, String phone, String address) {
        this.customerId = "CUST" + ID_GENERATOR.incrementAndGet();
        this.name = name != null ? name.trim() : "";
        this.email = email != null ? email.trim() : "";
        this.phone = phone != null ? phone.trim() : "";
        this.address = address != null ? address.trim() : "";
        this.accountNumbers = new ArrayList<>();
    }

    public void addAccount(String accountNumber) {
        if (accountNumber != null && !accountNumbers.contains(accountNumber)) {
            accountNumbers.add(accountNumber);
        }
    }

    public void removeAccount(String accountNumber) {
        accountNumbers.remove(accountNumber);
    }

    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public List<String> getAccountNumbers() { return new ArrayList<>(accountNumbers); }

    @Override
    public String toString() {
        return String.format("Customer ID: %s\nName: %s\nEmail: %s\nPhone: %s\nAddress: %s\nAccounts: %d",
                customerId, name, email, phone, address, accountNumbers.size());
    }
}
