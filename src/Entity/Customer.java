package Entity;

// Lớp khách hàng kế thừa từ User
public class Customer extends User {
    private int customerID;

    public Customer(String name, String phone, String address, int customerID, String username, String password, boolean isLocked) {
        super(name, phone, address, username, password, isLocked);
        this.customerID = customerID;
    }

    public int getCustomerID() {
        return customerID;
    }

    @Override
    public UserRole getUserType() {
        return UserRole.CUSTOMER;
    }
}