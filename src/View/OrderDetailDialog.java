package View;

import Entity.*;
import javafx.scene.control.Alert;
import javafx.scene.layout.Region;

public class OrderDetailDialog {
    public void show(Order order) {
        StringBuilder detailsBuilder = new StringBuilder();
        // Thông tin khách hàng
        detailsBuilder.append("👤 Khách hàng: ")
                .append(order.getCustomer().getName())
                .append("\n");
        detailsBuilder.append("📍 Địa chỉ nhận: ")
                .append(order.getCustomer().getAddress())
                .append("\n");
        detailsBuilder.append("🕒 Ngày đặt: ")
                .append(order.getOrderDate())
                .append("\n");

        // Thông tin Shipper
        if (order.getShipper() != null) {
            detailsBuilder.append("🚚 Shipper: ")
                    .append(order.getShipper().getName())
                    .append("\n");
            detailsBuilder.append("📞 SĐT Shipper: ")
                    .append(order.getShipper().getPhone())
                    .append("\n");
        }
        else {
            detailsBuilder.append("🚚 Shipper: Chưa có\n");
        }

        // Danh sách món ăn
        detailsBuilder.append("\n--- DANH SÁCH MÓN ĂN ---\n");

        for (OrderDetail detail : order.getOrderDetails()) {
            detailsBuilder.append("● ")
                    .append(detail.getItem().getItemName())
                    .append(" (x").append(detail.getQuantity()).append(")") // Thêm hiển thị số lượng
                    .append(" - ").append(String.format("%,.0f", detail.getLineTotal()))
                    .append("đ\n");

            detailsBuilder.append("    🏪 ")
                    .append(detail.getItem().getShop().getName())
                    .append("\n");
        }

        // Tính tổng tiền
        double grandTotal = order.getTotalAmount();
        double itemsTotal = order.calculateItemsTotal();

        detailsBuilder.append("\n----------------------------\n");
        detailsBuilder.append("💵 Tiền món:   ")
                .append(String.format("%,.0f", itemsTotal)).append(" đ\n");
        detailsBuilder.append("🚚 Phí Ship:   ")
                .append(String.format("%,.0f", Order.SHIPPING_FEE)).append(" đ\n");
        detailsBuilder.append("💰 TỔNG CỘNG:  ")
                .append(String.format("%,.0f", grandTotal)).append(" VNĐ");

        // Hiển thị Alert
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Chi Tiết Đơn Hàng #" + order.getOrderID());
        alert.setHeaderText(null);
        alert.setContentText(detailsBuilder.toString());

        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }
}
