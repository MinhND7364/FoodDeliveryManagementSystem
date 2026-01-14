package Entity;

// Lớp Admin: Admin đã có tài khoản sẵn
public class Admin extends User {
    private int adminID;

    public Admin(String name, String phone, String address, int adminID, String username, String password, boolean isLocked) {
        super(name, phone, address, username, password, isLocked);
        this.adminID = adminID;
    }

    public int getAdminID() {
        return adminID;
    }
    @Override
    public UserRole getUserType() {
        return UserRole.ADMIN;
    }
}