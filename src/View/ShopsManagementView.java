package View;

import Entity.Shop;
import Service.ShopService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.paint.Color;

public class ShopsManagementView {
    private ShopService shopService;

    public ShopsManagementView(ShopService shopService) {
        this.shopService = shopService;
    }

    // Hiển thị giao diện danh sách quán ăn
    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(25));
        Label titleLabel = new Label("ĐỐI TÁC QUÁN ĂN");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));

        TableView<Shop> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(shopService.getAllShops()));

        TableColumn<Shop, String> nameCol = new TableColumn<>("Tên Quán");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Shop, String> addressCol = new TableColumn<>("Địa Chỉ");
        addressCol.setCellValueFactory(new PropertyValueFactory<>("address"));

        TableColumn<Shop, String> timeCol = new TableColumn<>("Giờ Hoạt Động");
        timeCol.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getWorkingHours())
        );

        // Hiển thị trạng thái xanh/đỏ theo thời gian thực
        TableColumn<Shop, String> statusCol = new TableColumn<>("Trạng Thái");
        statusCol.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getStatusString())
        );

        statusCol.setCellFactory(column -> new TableCell<Shop, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);

                    // Logic kiểm tra: Nếu chuỗi chứa "Mở" hoặc "Open" -> Màu Xanh, ngược lại -> Màu Đỏ
                    if (item.toLowerCase().contains("mở") || item.toLowerCase().contains("open")) {
                        setTextFill(Color.GREEN);
                        setStyle("-fx-font-weight: bold;"); // In đậm cho dễ nhìn
                    } else {
                        setTextFill(Color.RED);
                        setStyle("-fx-font-weight: bold;");
                    }
                }
            }
        });

        table.getColumns().addAll(nameCol, addressCol, timeCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        layout.getChildren().addAll(titleLabel, table);
        return layout;
    }
}