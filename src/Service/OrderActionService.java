package Service;

import Entity.*;
import Utils.DataManager;
import Utils.IdGen;
import java.util.List;

public class OrderActionService {
    private DataStore dataStore;
    private DataManager dataManager;

    public OrderActionService(DataStore dataStore, DataManager dataManager) {
        this.dataStore = dataStore;
        this.dataManager = dataManager;
    }

    // Khách hàng thêm hàng vào giỏ hàng
    public void addToCart(List<OrderDetail> cart, Item item, int quantity) {
        // Gọi Validator để kiểm tra quy tắc "Cùng một quán"
        OrderValidator.validateItemForCart(cart, item);

        // Tìm xem món này đã có trong giỏ chưa
        OrderDetail existingDetail = null;
        for (OrderDetail detail : cart) {
            if (detail.getItem().getItemID() == item.getItemID()) {
                existingDetail = detail;
                break;
            }
        }

        // Xử lý logic: Cập nhật số lượng hoặc Thêm mới
        if (existingDetail != null) {
            // Cộng dồn số lượng
            int newQty = existingDetail.getQuantity() + quantity;
            cart.remove(existingDetail);
            cart.add(new OrderDetail(0, item, newQty, item.getPrice()));
        } else {
            // Thêm mới hoàn toàn
            cart.add(new OrderDetail(0, item, quantity, item.getPrice()));
        }
    }

    // Tạo đơn hàng (Customer)
    public void createOrder(Customer customer, List<OrderDetail> details) {
        // Sử dụng Validator để kiểm tra quy định
        OrderValidator.validateSameShop(details);
        // Khởi tạo đơn hàng mới
        Order newOrder = new Order(IdGen.nextOrderId(), customer, details);
        // Lưu vào bộ nhớ tạm
        dataStore.getOrders().add(newOrder);
        saveAsync(); // Lưu vào file CSV
    }

    // Duyệt đơn (Admin)
    public void approveOrder(Order order) {
        if (order == null || order.getStatus() != OrderStatus.CREATED) {
            throw new RuntimeException("Chỉ đơn hàng 'Mới tạo' mới có thể duyệt!");
        }
        order.updateStatus(OrderStatus.PENDING);
        saveAsync();
    }

    // Nhận đơn (Shipper)
    public void assignShipper(Order order, User user) {
        if (!(user instanceof Shipper)) throw new RuntimeException("Chỉ tài xế mới được nhận đơn!");
        Shipper shipper = (Shipper) user;

        if (!shipper.isAvailable()) throw new RuntimeException("Bạn đang bận giao đơn khác!");
        if (order.getStatus() != OrderStatus.PENDING) throw new RuntimeException("Đơn không ở trạng thái chờ!");

        order.assignShipper(shipper);
        saveAsync();
    }

    // Hoàn thành giao hàng (Shipper) - Tự động thanh toán
    public void completeOrder(Order order, User user) {
        if (!(user instanceof Shipper)) throw new RuntimeException("Thao tác không hợp lệ!");
        Shipper shipper = (Shipper) user;
        if (order.getStatus() != OrderStatus.IN_TRANSIT) {
            throw new RuntimeException("Đơn hàng phải ở trạng thái 'Đang giao' mới có thể hoàn thành!");
        }
        // Kiểm tra xem Shipper đang bấm nút có đúng là người được giao đơn này không
        if (order.getShipper() == null || order.getShipper().getShipperID() != shipper.getShipperID()) {
            throw new RuntimeException("Bạn không được phân công cho đơn hàng này!");
        }
        order.updateStatus(OrderStatus.DELIVERED);
        saveAsync();
    }

    // Hủy đơn (Admin và Customer)
    public void cancelOrder(Order order) {
        if (order.getStatus() != OrderStatus.CREATED && order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Không thể hủy đơn hàng này!");
        }
        order.updateStatus(OrderStatus.CANCELLED);
        saveAsync();
    }

    private void saveAsync() {
        new Thread(() -> dataManager.saveData(dataStore)).start();
    }
}