package Entity;

// Lớp trìu tượng User để các lớp khác kế thừa
public abstract  class User {
    protected String name;
    protected String phone;
    protected String address;
    protected String username;
    protected String password;
    protected boolean isLocked;

    public User(String name, String phone, String address, String username, String password, boolean isLocked) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.username = username;
        this.password = password;
        this.isLocked = isLocked;
    }

    // Kiểm tra tài khoản và mật khẩu đã đúng chưa khi đăng nhập
    public boolean checkLogin(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }
    // Phương thức trìu tượng để Admin, Customer, Shipper kế thừa
    public abstract UserRole getUserType();

    public String getName() {
        return name;
    }
    public String getPhone() {
        return phone;
    }
    public String getAddress() {
        return address;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isLocked() {
        return isLocked;
    }
    public void setLocked(boolean locked) {
        isLocked = locked;
    }
    @Override
    public String toString() {
        return name;
    }
}