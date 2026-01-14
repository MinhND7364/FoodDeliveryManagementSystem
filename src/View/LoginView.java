package View;

import Entity.*;
import Service.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginView {
    private AuthService authService;
    private OrderActionService actionService; // Cập nhật
    private OrderQueryService queryService;
    private ReportService reportService;
    private UserService userService;
    private ShopService shopService;
    private Stage primaryStage;

    public LoginView(AuthService authService, UserService userService, OrderActionService actionService,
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
        layout.setPadding(new Insets(40));

        Label titleLabel = new Label("ĐĂNG NHẬP HỆ THỐNG");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Tên đăng nhập");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mật khẩu");

        Button loginButton = new Button("Đăng Nhập");
        loginButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        loginButton.setPrefWidth(200);

        // Cho phép nhấn Enter để kích hoạt nút này
        loginButton.setDefaultButton(true);

        // Chuyển màn hình đăng ký
        Hyperlink linkRegister = new Hyperlink("Chưa có tài khoản? Đăng ký ngay");
        linkRegister.setOnAction(event ->
                new RegisterView(authService, userService, actionService, queryService, reportService, shopService, primaryStage).show()
        );

        // Chuyển màn hình đổi mật khẩu
        Hyperlink linkChangePass = new Hyperlink("Đổi mật khẩu");
        linkChangePass.setOnAction(event ->
                new ChangePasswordView(authService, userService, actionService, queryService, reportService, shopService, primaryStage).show()
        );

        Label labelError = new Label();
        labelError.setStyle("-fx-text-fill: red;");

        // Xử lý đăng nhập
        loginButton.setOnAction(event -> {
            String userIn = usernameField.getText().trim();
            String passIn = passwordField.getText().trim();

            try {
                User user = authService.login(userIn, passIn);

                // Nếu không có lỗi (không throw exception), tiến hành chuyển màn hình
                MenuView menuView = new MenuView(authService, userService, actionService, queryService, reportService, shopService, user, primaryStage);
                Scene scene = new Scene(menuView.getView(), 1100, 750);
                primaryStage.setScene(scene);
                primaryStage.centerOnScreen();

            } catch (RuntimeException ex) {
                // Bắt mọi thông báo lỗi từ Service (Trống, Sai, Khóa)
                // Hiển thị thông báo bằng Alert để người dùng dễ chú ý
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Lỗi đăng nhập");
                alert.setHeaderText(null);
                alert.setContentText(ex.getMessage());
                alert.showAndWait();
            }
        });

        layout.getChildren().addAll(titleLabel, usernameField, passwordField, loginButton, linkRegister, linkChangePass, labelError);
        primaryStage.setTitle("Login - Food Delivery Management");
        primaryStage.setScene(new Scene(layout, 400, 450));
        primaryStage.show();
    }
}