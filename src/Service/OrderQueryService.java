package Service;

import Entity.*;
import java.util.List;
import java.util.stream.Collectors;

public class OrderQueryService {
    private DataStore dataStore;

    public OrderQueryService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    // Chỉ lấy các món ăn thuộc Quán đang mở cửa
    public List<Item> getAvailableItems() {
        return dataStore.getItems().stream()
                .filter(item -> item.getShop().isOpenNow()) // Kiểm tra giờ hệ thống
                .collect(Collectors.toList());
    }

    // Tìm kiếm món ăn theo tên hoặc tên quán
    public List<Item> searchItems(String keyword) {
        // Lấy danh sách các món từ quán ĐANG MỞ CỬA
        List<Item> availableItems = getAvailableItems();

        // Nếu không nhập gì, trả về toàn bộ menu của quán đang mở
        if (keyword == null || keyword.trim().isEmpty()) {
            return availableItems;
        }

        // Nếu có từ khóa, lọc theo tên món hoặc tên quán
        String key = keyword.toLowerCase().trim();
        return availableItems.stream()
                .filter(item -> item.getItemName().toLowerCase().contains(key) ||
                        item.getShop().getName().toLowerCase().contains(key))
                .collect(Collectors.toList());
    }

    // Lọc đơn hàng theo quyền của từng User
    public List<Order> getOrdersForUser(User user) {
        if (user instanceof Admin) {
            return dataStore.getOrders();
        }

        return dataStore.getOrders().stream().filter(order -> {
            if (user instanceof Customer) {
                return order.getCustomer().getCustomerID() == ((Customer) user).getCustomerID();
            }
            if (user instanceof Shipper) {
                Shipper shipper = (Shipper) user;
                return order.getStatus() == OrderStatus.PENDING ||
                        (order.getShipper() != null && order.getShipper().getShipperID() == shipper.getShipperID());
            }
            return false;
        }).collect(Collectors.toList());
    }

    // Hiển thị số điện thoại bảo mật
    public String getDisplayPhone(Order order, User user) {
        if (user instanceof Admin || user instanceof Customer) {
            return order.getCustomer().getPhone();
        }
        if (user instanceof Shipper && order.getShipper() != null) {
            if (order.getShipper().getShipperID() == ((Shipper) user).getShipperID()) {
                return order.getCustomer().getPhone();
            }
        }
        return "**********";
    }
}