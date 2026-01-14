package View;

import Service.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ChangePasswordView {
    private AuthService authService;
    private OrderActionService actionService; // Cập nhật
    private OrderQueryService queryService;
    private ReportService reportService;
    private UserService userService;
    private ShopService shopService;
    private Stage primaryStage;

    public ChangePasswordView(AuthService authService, UserService userService, OrderActionService actionService,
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

        Label titleLabel = new Label("ĐỔI MẬT KHẨU");
        titleLabel.setFont(new Font("Arial", 20));
        titleLabel.setStyle("-fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Tên đăng nhập");
        PasswordField oldPasswordField = new PasswordField();
        oldPasswordField.setPromptText("Mật khẩu cũ");
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Mật khẩu mới");
        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Nhập lại mật khẩu mới");

        Button changeButton = new Button("Xác Nhận Đổi");
        changeButton.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold;");

        Button backLoginButton = new Button("Quay lại");

        // Xử lý đổi mật khẩu
        changeButton.setOnAction(event -> {
            try {
                // Thu thập dữ liệu từ các ô nhập liệu
                String username = usernameField.getText().trim();
                String oldPassword = oldPasswordField.getText().trim();
                String newPassword = newPasswordField.getText().trim();
                String confirmPassword = confirmField.getText().trim();

                // Gọi Service để xử lý
                authService.changePassword(username, oldPassword, newPassword, confirmPassword);

                // Nếu không có lỗi thì thông báo đổi mật khẩu thành công
                showAlert(Alert.AlertType.INFORMATION, "Đổi mật khẩu thành công! Vui lòng đăng nhập lại.");
                navigateToLogin();

            } catch (RuntimeException ex) {
                // Hiển thị mọi thông báo lỗi từ Service quăng về
                showAlert(Alert.AlertType.ERROR, ex.getMessage());
            }
        });

        backLoginButton.setOnAction(event -> navigateToLogin());

        layout.getChildren().addAll(titleLabel, usernameField, oldPasswordField, newPasswordField, confirmField, changeButton, backLoginButton);
        primaryStage.setScene(new Scene(layout, 400, 500));
        primaryStage.show();
    }

    private void navigateToLogin() {
        new LoginView(authService, userService, actionService, queryService, reportService, shopService, primaryStage).show();
    }

    private void showAlert(Alert.AlertType type, String msg) {
        new Alert(type, msg).showAndWait();
    }
}