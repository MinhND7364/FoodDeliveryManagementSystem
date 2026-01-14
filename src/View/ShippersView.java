package View;

import Entity.*;
import Service.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ShippersView {
    private UserService userService;
    private User currentUser;

    public ShippersView(UserService userService, User user) {
        this.userService = userService;
        this.currentUser = user;
    }

    // Hiển thị giao diện danh sách Shipper
    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(25));
        Label titleLabel = new Label("QUẢN LÝ SHIPPER");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));

        TableView<Shipper> shipperTable = new TableView<>();

        // Định nghĩa các cột dữ liệu
        TableColumn<Shipper, Integer> IDcolumn = new TableColumn<>("ID");
        IDcolumn.setCellValueFactory(new PropertyValueFactory<>("shipperID"));

        TableColumn<Shipper, String> nameColumn = new TableColumn<>("Tên");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Shipper, String> phoneColumn = new TableColumn<>("Số điện thoại");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Shipper, String> vehicleColumn = new TableColumn<>("Xe");
        vehicleColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));

        TableColumn<Shipper, String> locationColumn = new TableColumn<>("Khu vực");
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("currentLocation"));

        // Cột trạng thái: Hiển thị Rảnh/Bận
        TableColumn<Shipper, String> statusColumn = new TableColumn<>("Trạng Thái");
        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isAvailable() ? "Rảnh" : "Bận")
        );

        shipperTable.getColumns().addAll(IDcolumn, nameColumn, phoneColumn, vehicleColumn, locationColumn, statusColumn);

        // Chức năng khóa/mở khóa tài khoản dành riêng cho Admin
        if (currentUser instanceof Admin) {
            TableColumn<Shipper, Void> lockColumn = new TableColumn<>("Trạng thái");
            lockColumn.setCellFactory(p -> new TableCell<>() {
                private final Button lockButton = new Button();
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    }
                    else {
                        Shipper currentShipper = getTableView().getItems().get(getIndex());

                        // Kiểm tra trực tiếp trạng thái isLocked() từ đối tượng Shipper
                        if (currentShipper.isLocked()) {
                            lockButton.setText("Mở Khóa 🔓");
                            lockButton.setStyle("-fx-background-color: #ccffcc; -fx-text-fill: green; -fx-font-weight: bold;");
                        }
                        else {
                            lockButton.setText("Khóa 🔒");
                            lockButton.setStyle("-fx-background-color: #ffcccc; -fx-text-fill: red; -fx-font-weight: bold;");
                        }

                        lockButton.setOnAction(event -> {
                            // Xác định hành động
                            String actionName = currentShipper.isLocked() ? "MỞ KHÓA" : "KHÓA";
                            String message = "Bạn có chắc chắn muốn " + actionName + " tài khoản Shipper [" + currentShipper.getName() + "] không?";

                            // Tạo hộp thoại xác nhận
                            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                            confirmAlert.setTitle("Xác nhận thay đổi trạng thái");
                            confirmAlert.setHeaderText(null);
                            confirmAlert.setContentText(message);

                            // Chờ phản hồi
                            java.util.Optional<ButtonType> result = confirmAlert.showAndWait();

                            // Xử lý nếu bấm OK
                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                try {
                                    userService.toggleLock(currentShipper.getUsername());
                                    getTableView().refresh();
                                } catch (RuntimeException ex) {
                                    Alert alert = new Alert(Alert.AlertType.ERROR);
                                    alert.setTitle("Lỗi");
                                    alert.setHeaderText("Không thể thay đổi trạng thái");
                                    alert.setContentText(ex.getMessage());
                                    alert.showAndWait();
                                }
                            }
                        });
                        setGraphic(lockButton);
                    }
                }
            });
            shipperTable.getColumns().add(lockColumn);
        }

        // Lấy dự liệu từ DataStore
        shipperTable.setItems(FXCollections.observableArrayList(userService.getAllShippers()));
        shipperTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        layout.getChildren().addAll(titleLabel, shipperTable);
        return layout;
    }
}