package Service;

import Entity.*;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {
    private DataStore dataStore;

    public ReportService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    // Doanh thu hệ thống: Tổng phí ship từ các đơn hàng đã giao thành công
    public double getSystemRevenue() {
        return dataStore.getOrders().stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .mapToDouble(order -> Order.SHIPPING_FEE)
                .sum();
    }

    // Số đơn giao thành công
    public long getSuccessfulOrderCount() {
        return dataStore.getOrders().stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .count();
    }

    // Thống kê số lượng theo từng trạng thái (Đơn mới, Đang giao, Đơn hủy...)
    public Map<OrderStatus, Long> getStatusCounts() {
        return dataStore.getOrders().stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
    }

    // Thống kê số lượng Customer, Shipper, Shop hệ thống
    public int getCustomerCount() {
        return dataStore.getCustomers().size();
    }
    public int getShipperCount() {
        return dataStore.getShippers().size();
    }
    public int getShopCount() {
        return dataStore.getShops().size();
    }

    // Tìm đối tác quán ăn có nhiều đơn hàng nhất
    public String getTopShopName() {
        return dataStore.getOrders().stream()
                .filter(order -> !order.getOrderDetails().isEmpty())
                .collect(Collectors.groupingBy(order -> order.getOrderDetails().get(0).getItem().getShop().getName(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Chưa có dữ liệu");
    }
}