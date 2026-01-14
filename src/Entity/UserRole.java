package Entity;

// Định nghĩa vai trò của người dùng
public enum UserRole {
    ADMIN("Admin"),
    CUSTOMER("Customer"),
    SHIPPER("Shipper");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static UserRole fromString(String text) {
        for (UserRole role : UserRole.values()) {
            if (role.value.equalsIgnoreCase(text)) {
                return role;
            }
        }
        return CUSTOMER; // Mặc định là Customer nếu có lỗi dữ liệu
    }
}