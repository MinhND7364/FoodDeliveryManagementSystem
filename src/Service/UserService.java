package Service;

import Entity.*;
import Utils.DataManager;

import java.util.List;

public class UserService {
    private DataStore dataStore;
    private DataManager dataManager;

    public UserService(DataStore dataStore, DataManager dataManager) {
        this.dataStore = dataStore;
        this.dataManager = dataManager;
    }

    public List<Customer> getAllCustomers() {
        return dataStore.getCustomers();
    }
    public List<Shipper> getAllShippers() {
        return dataStore.getShippers();
    }

    public User getUserByUsername(String username) {
        for (Customer customer : dataStore.getCustomers()) {
            if (customer.getUsername().equals(username)) {
                return customer;
            }
        }
        for (Shipper shipper : dataStore.getShippers()) {
            if (shipper.getUsername().equals(username)) {
                return shipper;
            }
        }
        return null;
    }

    // Hàm kiểm tra sự tồn tại của tên đăng nhập
    public boolean isUsernameExists(String username) {
        return getUserByUsername(username) != null;
    }

    // Khóa/Mở khóa tài khoản
    public void toggleLock(String username) {
        if ("admin".equals(username)) {
            throw new RuntimeException("Không thể khóa tài khoản Quản trị viên hệ thống!");
        }

        User target = getUserByUsername(username);
        if (target == null) {
            throw new RuntimeException("Không tìm thấy tài khoản '" + username + "'");
        }

        target.setLocked(!target.isLocked());
        saveAsync(); // Tự động lưu sau khi thay đổi
    }

    private void saveAsync() {
        new Thread(() -> dataManager.saveData(dataStore)).start();
    }
}