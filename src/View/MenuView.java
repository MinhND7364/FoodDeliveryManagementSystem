package View;

import Entity.*;
import Entity.User;
import Service.*;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

public class MenuView {
    private AuthService authService;
    private OrderActionService actionService;
    private OrderQueryService queryService;
    private ReportService reportService;
    private UserService userService;
    private ShopService shopService;
    private User currentUser;
    private BorderPane layout;
    private Stage primaryStage;

    public MenuView(AuthService authService, UserService userService, OrderActionService actionService,
                    OrderQueryService queryService, ReportService reportService,
                    ShopService shopService, User user, Stage stage) {
        this.authService = authService;
        this.userService = userService;
        this.actionService = actionService;
        this.queryService = queryService;
        this.reportService = reportService;
        this.shopService = shopService;
        this.currentUser = user;
        this.primaryStage = stage;
        this.layout = new BorderPane();
        setupUI();
    }

    private void setupUI() {
        // Cột Menu bên trái
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20));
        sidebar.setStyle("-fx-background-color: #2c3e50;");
        sidebar.setPrefWidth(260);

        Label logo = new Label("📦 FOOD DELIVERY");
        logo.setTextFill(Color.WHITE);
        logo.setFont(new Font("Arial", 20));

        Label userLabel = new Label("Hi, " + (currentUser != null ? currentUser.getName() : "Admin"));
        userLabel.setTextFill(Color.LIGHTGRAY);

        Region line1 = new Region(); line1.setPrefHeight(1); line1.setStyle("-fx-background-color: #ffffff33;");

        // Nút chức năng chung
        Button homeButton = createMenuButton("🏠 Tổng Quan");
        Button ordersButton = createMenuButton("📄 Quản Lý Đơn Hàng");

        sidebar.getChildren().addAll(logo, userLabel, line1, homeButton, ordersButton);

        // Nút chức năng riêng cho ADMIN
        if (currentUser instanceof Admin) {
            Button customersButton = createMenuButton("👥 Quản Lý Khách Hàng");
            Button shippersButton = createMenuButton("🚚 Quản lý Shipper");
            Button shopsButton = createMenuButton("🏪 Đối Tác Quán Ăn");

            // Khi bấm nút, chỉ truyền DataStore và Service (Không còn DataManager)
            customersButton.setOnAction(event -> layout.setCenter(new CustomersView(userService, currentUser).getView()));
            shippersButton.setOnAction(event -> layout.setCenter(new ShippersView(userService, currentUser).getView()));
            shopsButton.setOnAction(event -> layout.setCenter(new ShopsManagementView(shopService).getView()));

            sidebar.getChildren().addAll(customersButton, shippersButton, shopsButton); // Thêm nút vào danh sách
        }

        Region line2 = new Region(); line2.setPrefHeight(1); line2.setStyle("-fx-background-color: #ffffff33;");
        VBox.setMargin(line2, new Insets(20, 0, 0, 0));

        // Nút Đăng Xuất
        Button logoutButton = createMenuButton("🚪 Đăng Xuất");
        logoutButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-font-size: 14px; -fx-font-weight: bold;");

        logoutButton.setOnAction(event -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc chắn muốn đăng xuất?", ButtonType.YES, ButtonType.NO);
            if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                // Quay về Login (Sử dụng constructor mới của LoginView)
                new LoginView(authService, userService, actionService, queryService, reportService, shopService, primaryStage).show();
                primaryStage.centerOnScreen();
            }
        });

        sidebar.getChildren().addAll(line2, logoutButton);

        // Sự kiện các nút chính
        homeButton.setOnAction(event ->
                layout.setCenter(new DashboardView(reportService, currentUser).getView())
        );

        ordersButton.setOnAction(event ->
                layout.setCenter(new OrdersView(actionService, queryService, currentUser).getView())
        );
        layout.setLeft(sidebar);

        layout.setCenter(new DashboardView(reportService, currentUser).getView());
    }

    // Hàm tạo nút menu đẹp
    private Button createMenuButton(String text) {
        Button menuButton = new Button(text);
        menuButton.setMaxWidth(Double.MAX_VALUE);
        menuButton.setAlignment(Pos.BASELINE_LEFT);
        menuButton.setPadding(new Insets(12, 15, 12, 15));
        menuButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-cursor: hand;");

        menuButton.setOnMouseEntered(event -> menuButton.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 14px;"));
        menuButton.setOnMouseExited(event -> {
            if (text.contains("Đăng Xuất")) menuButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-font-size: 14px; -fx-font-weight: bold;");
            else menuButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px;");
        });
        return menuButton;
    }

    public Parent getView() {
        return layout;
    }
}