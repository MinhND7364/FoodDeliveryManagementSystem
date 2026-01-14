package Main;

import Entity.DataStore;
import Service.*;
import Utils.DataManager;
import View.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    // Khai báo các thành phần cốt lõi của hệ thống
    private DataStore dataStore;
    private DataManager dataManager;
    private UserService userService;
    private AuthService authService;
    private OrderActionService orderActionService;
    private OrderQueryService orderQueryService;
    private ReportService reportService;
    private ShopService shopService;


    // Phương thức init() chạy trước khi giao diện hiện lên.
    // nạp dữ liệu và khởi tạo Service.
    @Override
    public void init() {
        // Khởi tạo tầng dữ liệu (Model)
        dataStore = new DataStore();
        dataManager = new DataManager();

        // Nạp toàn bộ dữ liệu từ file CSV vào RAM
        System.out.println("Đang khởi động hệ thống...");
        dataManager.loadData(dataStore);

        // Khởi tạo tầng Service (Controller)
        // Áp dụng Dependency Injection: Tiêm DataStore vào các Service
        userService = new UserService(dataStore, dataManager);
        authService = new AuthService(dataStore, dataManager, userService);
        orderActionService = new OrderActionService(dataStore, dataManager);
        orderQueryService = new OrderQueryService(dataStore);
        reportService = new ReportService(dataStore);
        shopService = new ShopService(dataStore, dataManager);
    }

    // Phương thức start() là điểm bắt đầu của giao diện JavaFX.
    @Override
    public void start(Stage stage) {
        // Cấu hình tiêu đề cửa sổ chính
        stage.setTitle("Hệ Thống Quản Lý Giao Đồ Ăn - Food Delivery Management");

        // Chuyển quyền điều khiển cho LoginView
        // Truyền đầy đủ các Service cần thiết để View sử dụng
        new LoginView(
                authService,
                userService,
                orderActionService,
                orderQueryService,
                reportService,
                shopService,
                stage
        ).show();
    }

    // Phương thức stop() được gọi tự động khi người dùng đóng ứng dụng.
    @Override
    public void stop() {
        System.out.println("Đang tắt ứng dụng và lưu dữ liệu...");
        // Lưu dữ liệu
        dataManager.saveData(dataStore);
    }

    // Hàm main để khởi chạy JavaFX
    public static void main(String[] args) {
        launch(args);
    }
}