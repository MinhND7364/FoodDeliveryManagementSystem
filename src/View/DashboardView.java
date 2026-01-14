package View;

import Entity.*;
import Service.ReportService;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import java.util.List;
import java.util.Map;

public class DashboardView {
    private ReportService reportService;
    private User currentUser;

    public DashboardView(ReportService reportService, User currentUser) {
        this.reportService = reportService;
        this.currentUser = currentUser;
    }

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #f4f7f6;"); // Nền sáng sang trọng

        // Tiêu đề Dashboard
        Text header = new Text("Hệ Thống Quản Lý Đơn Hàng");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        header.setFill(Color.web("#2c3e50"));

        if (currentUser instanceof Admin) {
            // Cấu trúc lưới 3 cột
            GridPane cardGrid = new GridPane();
            cardGrid.setHgap(30);
            cardGrid.setVgap(20);
            cardGrid.setPadding(new Insets(10, 0, 0, 0));

            // Lấy dữ liệu
            double revenue = reportService.getSystemRevenue();
            long successOrders = reportService.getSuccessfulOrderCount();
            Map<OrderStatus, Long> counts = reportService.getStatusCounts();

            // Tạo 9 thẻ thống kê
            VBox revCard = createStatCard("💰 DOANH THU", String.format("%,.0f đ", revenue), "#2d3436", "#00b894");
            VBox customerCard = createStatCard("👥 KHÁCH HÀNG", String.valueOf(reportService.getCustomerCount()), "#2d3436", "#3498db");
            VBox newOrderCard = createStatCard("🆕 ĐƠN HÀNG MỚI", String.valueOf(counts.getOrDefault(OrderStatus.CREATED, 0L)), "#2d3436", "#0984e3");

            VBox successCard = createStatCard("✅ GIAO THÀNH CÔNG", String.valueOf(successOrders), "#2d3436", "#6c5ce7");
            VBox shipperCard = createStatCard("🛵 ĐỘI NGŨ SHIPPER", String.valueOf(reportService.getShipperCount()), "#2d3436", "#e67e22");
            VBox shippingCard = createStatCard("🚚 ĐANG VẬN CHUYỂN", String.valueOf(counts.getOrDefault(OrderStatus.IN_TRANSIT, 0L)), "#2d3436", "#f1c40f");

            VBox shopCard = createStatCard("🏪 TỔNG CỬA HÀNG", String.valueOf(reportService.getShopCount()), "#2d3436", "#00cec9");
            VBox topShopCard = createStatCard("🏆 QUÁN BÁN CHẠY NHẤT", reportService.getTopShopName(), "#2d3436", "#a29bfe");
            VBox failCard = createStatCard("⚠ ĐƠN ĐÃ HỦY", String.valueOf(counts.getOrDefault(OrderStatus.CANCELLED, 0L)), "#2d3436", "#e74c3c");

            // Kích thước ô
            List<VBox> cards = List.of(revCard, successCard, shopCard, customerCard, shipperCard, topShopCard, newOrderCard, shippingCard, failCard);
            for (VBox card : cards) {
                card.setPrefSize(300, 150);
            }

            cardGrid.add(revCard, 0, 0);      cardGrid.add(successCard, 1, 0);   cardGrid.add(shopCard, 2, 0);
            cardGrid.add(customerCard, 0, 1); cardGrid.add(shipperCard, 1, 1);   cardGrid.add(topShopCard, 2, 1);
            cardGrid.add(newOrderCard, 0, 2); cardGrid.add(shippingCard, 1, 2);  cardGrid.add(failCard, 2, 2);

            // Hiển thị tiêu đề phụ
            Label subTitle = new Label("📊 Báo cáo phân tích hệ thống thời gian thực");
            subTitle.setStyle("-fx-font-size: 18px; -fx-text-fill: #2c3e50; -fx-font-weight: bold;");

            // Thêm tất cả vào Layout chính
            layout.getChildren().addAll(header, subTitle, cardGrid);
        }
        else {
            // DashBoard cho Customer/Shipper
            VBox infoBox = new VBox(20);
            infoBox.setPadding(new Insets(25));
            infoBox.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 4);");

            String roleName = (currentUser instanceof Customer) ? "Khách hàng" : "Tài xế";
            Label welcome = new Label("Chào bạn, " + currentUser.getName() + " (" + roleName + ")");
            welcome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2980b9;");

            Text guideText = new Text();
            guideText.setFont(new Font("Segoe UI", 15));
            guideText.setLineSpacing(10);

            if (currentUser instanceof Customer) {
                guideText.setText("• Bạn có thể tạo đơn hàng mới tại menu 'Đơn hàng'.\n" +
                        "• Lưu ý: Chỉ đặt món tại 1 quán cho mỗi đơn để tránh bị hủy.\n" +
                        "• Phí ship cố định: " + String.format("%,.0f", Order.SHIPPING_FEE) + " VNĐ.");
            } else {
                guideText.setText("• Kiểm tra tab 'Đơn hàng' để nhận các đơn " + OrderStatus.PENDING.getValue() + ".\n" +
                        "• Thu nhập của bạn tính trên mỗi đơn giao thành công.\n" +
                        "• Đừng quên cập nhật trạng thái ngay khi giao xong khách hàng.");
            }

            infoBox.getChildren().addAll(welcome, guideText);
            layout.getChildren().addAll(header, infoBox);
        }

        return layout;
    }

    // Tạo nút thống kê
    private VBox createStatCard(String title, String value, String textHex, String accentHex) {
        VBox card = new VBox(12);
        card.setPrefSize(280, 140);
        card.setPadding(new Insets(25));

        card.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: " + accentHex + "; " +
                        "-fx-border-width: 0 0 0 8; " + // Viền trái dày tạo điểm nhấn
                        "-fx-border-radius: 15; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0.2, 0, 8);"
        );

        Label lblTitle = new Label(title.toUpperCase());
        lblTitle.setStyle("-fx-text-fill: #b2bec3; -fx-font-size: 13px; -fx-font-weight: bold; -fx-letter-spacing: 1px;");

        Label lblValue = new Label(value);
        lblValue.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        lblValue.setTextFill(Color.web(accentHex)); // Giá trị số sẽ mang màu sắc đặc trưng của thẻ

        card.getChildren().addAll(lblTitle, lblValue);

        // Hiệu ứng di chuột vào (Hover) để Dashboard sinh động hơn
        card.setOnMouseEntered(event ->
                card.setStyle(card.getStyle() + "-fx-background-color: #fafafa; -fx-cursor: hand;")
        );
        card.setOnMouseExited(event ->
                card.setStyle(card.getStyle().replace("-fx-background-color: #fafafa;", "-fx-background-color: white;"))
        );

        return card;
    }
}