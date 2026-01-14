package View;

import Entity.*;
import Service.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CustomersView {
    private UserService userService;
    private User currentUser;

    public CustomersView(UserService userService, User user) {
        this.userService = userService;
        this.currentUser = user;
    }

    // Hiển thị giao diện danh sách khách hàng
    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(25));
        Label titleLabel = new Label("QUẢN LÝ KHÁCH HÀNG");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));

        TableView<Customer> customerTable = new TableView<>();

        TableColumn<Customer, Integer> IdColumn = new TableColumn<>("ID");
        IdColumn.setCellValueFactory(new PropertyValueFactory<>("customerID"));

        TableColumn<Customer, String> nameColumn = new TableColumn<>("Tên");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Customer, String> phoneColumn = new TableColumn<>("Số điện thoại");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));

        customerTable.getColumns().addAll(IdColumn, nameColumn, phoneColumn);

        // Chỉ Admin mới thấy cột "Khóa/Mở khóa"
        if (currentUser instanceof Admin) {
            TableColumn<Customer, Void> lockColumn = new TableColumn<>("Trạng thái tài khoản");
            lockColumn.setCellFactory(lock -> new TableCell<>() {
                private final Button lockButton = new Button();

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    }
                    else {
                        Customer currentCustomer = getTableView().getItems().get(getIndex());
                        // Kiểm tra trực tiếp trạng thái isLocked() từ đối tượng Customer
                        if (currentCustomer.isLocked()) {
                            lockButton.setText("Mở Khóa 🔓");
                            lockButton.setStyle("-fx-background-color: #ccffcc; -fx-text-fill: green; -fx-font-weight: bold;");
                        }
                        else {
                            lockButton.setText("Khóa 🔒");
                            lockButton.setStyle("-fx-background-color: #ffcccc; -fx-text-fill: red; -fx-font-weight: bold;");
                        }

                        lockButton.setOnAction(event -> {
                            // Xác định hành động sắp làm để hiện thông báo cho đúng
                            String actionName = currentCustomer.isLocked() ? "MỞ KHÓA" : "KHÓA";
                            String message = "Bạn có chắc chắn muốn " + actionName + " tài khoản Customer [" + currentCustomer.getName() + "] không?";

                            // Tạo hộp thoại xác nhận
                            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                            confirmAlert.setTitle("Xác nhận thay đổi trạng thái");
                            confirmAlert.setHeaderText(null);
                            confirmAlert.setContentText(message);

                            // Hiện hộp thoại và chờ người dùng bấm nút
                            java.util.Optional<ButtonType> result = confirmAlert.showAndWait();

                            // Nếu người dùng bấm OK thì mới thực hiện
                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                try {
                                    userService.toggleLock(currentCustomer.getUsername());
                                    getTableView().refresh(); // Làm mới bảng để cập nhật màu nút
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
            customerTable.getColumns().add(lockColumn);
        }

        // Lấy dữ liệu từ DataStore
        customerTable.setItems(FXCollections.observableArrayList(userService.getAllCustomers()));
        customerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        layout.getChildren().addAll(titleLabel, customerTable);
        return layout;
    }
}