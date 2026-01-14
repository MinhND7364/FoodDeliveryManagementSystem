package View;

import Entity.*;
import Service.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class RegisterView {
    private AuthService authService;
    private OrderActionService actionService;
    private OrderQueryService queryService;
    private ReportService reportService;
    private UserService userService;
    private ShopService shopService;
    private Stage primaryStage;

    public RegisterView(AuthService authService, UserService userService, OrderActionService actionService,
                        OrderQueryService queryService, ReportService reportService, ShopService shopService, Stage stage) {
        this.authService = authService;
        this.userService = userService;
        this.actionService = actionService;
        this.queryService = queryService;
        this.reportService = reportService;
        this.shopService = shopService;
        this.primaryStage = stage;
    }

    public void show() {
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));

        Label titleLable = new Label("ĐĂNG KÝ TÀI KHOẢN");
        titleLable.setFont(new Font("Arial", 20));
        titleLable.setStyle("-fx-font-weight: bold;");

        // Các ô nhập thông tin
        TextField nameField = new TextField(); nameField.setPromptText("Họ và tên (*)");
        TextField phoneField = new TextField(); phoneField.setPromptText("Số điện thoại (*)");
        TextField addressField = new TextField(); addressField.setPromptText("Địa chỉ liên hệ (*)");

        ComboBox<String> accountType = new ComboBox<>();
        for (UserRole role : UserRole.values()) {
            // Chỉ thêm Customer và Shipper vào danh sách đăng ký (Bỏ qua Admin)
            if (role != UserRole.ADMIN) {
                accountType.getItems().add(role.getValue());
            }
        }
        accountType.setPromptText("Chọn loại tài khoản (*)");

        // Các ô nhập dành riêng cho Shipper
        TextField vehicleField = new TextField();
        vehicleField.setPromptText("Loại xe (Shipper)");
        TextField locationField = new TextField();
        locationField.setPromptText("Khu vực hoạt động (Shipper)");

        vehicleField.setDisable(true); locationField.setDisable(true);

        accountType.setOnAction(event -> {
            boolean isShipper = UserRole.SHIPPER.getValue().equals(accountType.getValue());
            vehicleField.setDisable(!isShipper);
            locationField.setDisable(!isShipper);
            if (!isShipper) {
                vehicleField.clear();
                locationField.clear();
            }
        });

        TextField usernameField = new TextField();
        usernameField.setPromptText("Tên đăng nhập (*)");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mật khẩu (*)");

        Button registerButton = new Button("Đăng Ký Ngay");
        registerButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        registerButton.setPrefWidth(200);

        Button backLoginButton = new Button("Quay lại Đăng nhập");
        backLoginButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #2980b9; -fx-underline: true;");

        // Xử lý đăng ký
        registerButton.setOnAction(event -> {
            try {
                // Gọi Service xử lý toàn bộ logic
                authService.register(
                        usernameField.getText().trim(),
                        passwordField.getText().trim(),
                        nameField.getText().trim(),
                        phoneField.getText().trim(),
                        addressField.getText().trim(),
                        accountType.getValue(),
                        vehicleField.getText().trim(),
                        locationField.getText().trim()
                );

                // Nếu chạy tới đây nghĩa là không có lỗi
                new Alert(Alert.AlertType.INFORMATION, "Chúc mừng! Đăng ký tài khoản thành công.").showAndWait();
                navigateToLogin();

            } catch (RuntimeException ex) {
                showAlert("Lỗi Đăng Ký", ex.getMessage());
            }
        });

        backLoginButton.setOnAction(event -> navigateToLogin());

        layout.getChildren().addAll(titleLable, nameField, phoneField, addressField, accountType, vehicleField, locationField, usernameField, passwordField, registerButton, backLoginButton);
        primaryStage.setScene(new Scene(layout, 420, 680));
        primaryStage.show();
    }

    private void navigateToLogin() {
        new LoginView(authService, userService, actionService, queryService, reportService, shopService, primaryStage).show();
    }

    private void showAlert(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Thông báo");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}