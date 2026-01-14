package Service;

import Entity.*;
import Utils.*;

public class AuthService {
    private DataStore dataStore;
    private DataManager dataManager;
    private UserService userService;
    // Admin mặc định
    private final String ADMIN_USERNAME = "admin";
    private final String ADMIN_PASSWORD = "123";
    private final Admin SYSTEM_ADMIN = new Admin("System Administrator", "0123456789", "Ha Noi", 999, ADMIN_USERNAME, ADMIN_PASSWORD, false);

    public AuthService(DataStore dataStore, DataManager dataManager, UserService userService) {
        this.dataStore = dataStore;
        this.dataManager = dataManager;
        this.userService = userService;
    }

    // Xử lý Đăng nhập
    public User login(String username, String password) {
        // Kiểm tra bỏ trống ngay tại Service
        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
        }

        // Kiểm tra Admin hệ thống
        if (ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password)) {
            return SYSTEM_ADMIN;
        }

        User user = userService.getUserByUsername(username);
        if (user != null && user.checkLogin(username, password)) {
            if (user.isLocked()) throw new RuntimeException("Tài khoản của bạn đã bị KHÓA!");
            return user;
        }

        // Nếu chạy hết vòng lặp mà không return nghĩa là sai thông tin
        throw new RuntimeException("Tên đăng nhập hoặc mật khẩu không chính xác!");
    }

    // Xử lý Đăng ký
    public void register(String username, String password, String name, String phone,
                         String address, String type, String vehicle, String location) {
        // Kiểm tra bỏ trống các trường thông tin bắt buộc
        if (username.isEmpty() || password.isEmpty() || name.isEmpty() || phone.isEmpty() || address.isEmpty() || type == null) {
            throw new RuntimeException("Vui lòng nhập đầy đủ các trường thông tin bắt buộc (*)");
        }

        // Chuyển đổi chuỗi type sang Enum UserRole
        UserRole role = UserRole.fromString(type);

        // Kiểm tra tính duy nhất và tính hợp lệ của tên đăng nhập
        if (ADMIN_USERNAME.equalsIgnoreCase(username) || userService.isUsernameExists(username)) {
            throw new RuntimeException("Tên đăng nhập '" + username + "' đã tồn tại!");
        }

        // Kiểm tra định dạng mật khẩu
        if (!password.matches("^[a-zA-Z0-9_#@-]*$")) {
            throw new RuntimeException("Mật khẩu chứa ký tự không hợp lệ! (Chỉ dùng chữ, số và _#@-)");
        }

        // Kiểm tra logic riêng biệt cho Shipper
        if (role == UserRole.SHIPPER) {
            if (vehicle == null || vehicle.trim().isEmpty() || location == null || location.trim().isEmpty()) {
                throw new RuntimeException("Shipper bắt buộc phải cung cấp Loại xe và Khu vực hoạt động!");
            }
        }

        // Tiến hành tạo đối tượng
        if (role == UserRole.SHIPPER) {
            Shipper shipper = new Shipper(name, phone, address, IdGen.nextShipperId(), vehicle, location, username, password, false);
            dataStore.getShippers().add(shipper);
        } else {
            Customer customer = new Customer(name, phone, address, IdGen.nextCustomerId(), username, password, false);
            dataStore.getCustomers().add(customer);
        }

        saveAsync();
    }

    // Đổi mật khẩu
    public void changePassword(String username, String oldPass, String newPass, String confirmPass) {
        // Kiểm tra bỏ trống (Nghiệp vụ cơ bản)
        if (username.isEmpty() || oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            throw new RuntimeException("Vui lòng nhập đầy đủ thông tin!");
        }

        // Kiểm tra mật khẩu mới và xác nhận mật khẩu (Logic nghiệp vụ)
        if (!newPass.equals(confirmPass)) {
            throw new RuntimeException("Mật khẩu mới không trùng khớp!");
        }

        // Kiểm tra định dạng mật khẩu mới (Đồng bộ với logic Đăng ký)
        if (!newPass.matches("^[a-zA-Z0-9_#@-]*$")) {
            throw new RuntimeException("Mật khẩu mới chứa ký tự không hợp lệ!");
        }

        User target = userService.getUserByUsername(username);
        if (target == null || !target.getPassword().equals(oldPass)) {
            throw new RuntimeException("Sai tên đăng nhập hoặc mật khẩu cũ!");
        }

        // Cập nhật mật khẩu mới và tự động lưu
        target.setPassword(newPass);
        saveAsync();
    }

    private void saveAsync() {
        new Thread(() -> dataManager.saveData(dataStore)).start();
    }
}