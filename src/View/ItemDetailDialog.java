package View;

import Entity.Item;
import javafx.scene.control.Alert;
import javafx.scene.layout.Region;

public class ItemDetailDialog {
    public void show(Item item) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Chi tiết món ăn");
        alert.setHeaderText(item.getItemName().toUpperCase());

        // Xây dựng nội dung hiển thị
        StringBuilder content = new StringBuilder();

        // Thông tin giá và quán
        content.append("💰 Giá bán:      ").append(String.format("%,.0f", item.getPrice())).append(" VNĐ\n");
        content.append("--------------------------------------------------\n");
        content.append("🏪 Cửa hàng:    ").append(item.getShop().getName()).append("\n");
        content.append("📍 Địa chỉ:     ").append(item.getShop().getAddress()).append("\n");
        content.append("⏰ Giờ mở cửa:  ").append(item.getShop().getWorkingHours()).append("\n");
        content.append("🚦 Trạng thái:  ").append(item.getShop().getStatusString()).append("\n");
        content.append("--------------------------------------------------\n");
        content.append("📝 Mô tả món ăn:\n");
        content.append(item.getDescription()).append("\n");

        alert.setContentText(content.toString());
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }
}