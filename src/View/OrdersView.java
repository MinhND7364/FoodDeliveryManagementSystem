package View;

import Entity.*;
import Service.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.collections.FXCollections;
import javafx.stage.*;
import java.util.*;

// Lớp đơn hàng: Giao diện quản lý đơn hàng
/*
Hiển thị danh sách đơn hàng và các thao tác tùy theo vai trò:
- Customer: Tạo đơn, Hủy đơn
- Shipper: Nhận đơn, Đánh dấu đã giao
- Admin: Duyệt đơn, Hủy đơn
*/
public class OrdersView {
    private OrderActionService actionService;
    private OrderQueryService queryService;
    private User currentUser;

    private TableView<Order> ordersTable = new TableView<>();
    private javafx.collections.ObservableList<Order> masterData = javafx.collections.FXCollections.observableArrayList();
    private javafx.scene.control.TextField txtSearch;
    private javafx.scene.control.ComboBox<String> cboStatus;

    public OrdersView(OrderActionService actionService, OrderQueryService queryService, User user) {
        this.actionService = actionService;
        this.queryService = queryService;
        this.currentUser = user;
    }

    // Tạo và trả về giao diện quản lý đơn hàng
    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(25));
        Label titleLabel = new Label("QUẢN LÝ ĐƠN HÀNG");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));

        // Thanh công cụ (Buttons)
        HBox controlBar = new HBox(10);

        Button refreshButton = new Button("🔄 Làm Mới");
        refreshButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        refreshButton.setOnAction(event -> {
            refreshTableData(); // Gọi hàm tải lại dữ liệu
        });

        // Thêm nút Làm mới vào đầu tiên
        controlBar.getChildren().add(refreshButton);

        // Khai báo các nút chức năng
        Button createButton = new Button("➕ Tạo Đơn");
        Button approveButton = new Button("✅ Duyệt Đơn"); // Nút mới cho Admin
        Button cancelButton = new Button("❌ Hủy Đơn");
        Button pickupButton = new Button("📦 Nhận Đơn");
        Button completeButton = new Button("🏁 Đã Giao");
        // Phân quyền hiển thị nút
        if(currentUser instanceof Customer) {
            // Khách hàng: Có thể Tạo đơn và Hủy đơn
            controlBar.getChildren().addAll(createButton, cancelButton);
        }
        else if(currentUser instanceof Shipper) {
            // Shipper: Có thể Nhận đơn và Đánh dấu Đã giao
            controlBar.getChildren().addAll(pickupButton, completeButton);
        }
        else if(currentUser instanceof Admin) {
            // Admin: Có thể Duyệt đơn và Hủy đơn
            controlBar.getChildren().addAll(approveButton, cancelButton);
        }

        // Tạo giao diện bộ lọc
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        txtSearch = new TextField();
        txtSearch.setPromptText("🔍 Tìm tên khách hoặc ID đơn hàng");
        txtSearch.setPrefWidth(200);

        cboStatus = new ComboBox<>();
        cboStatus.getItems().add("Tất cả"); // Giữ lựa chọn mặc định
        for (OrderStatus orderStatus : OrderStatus.values()) {
            cboStatus.getItems().add(orderStatus.getValue()); // Nạp "Created", "Pending",... từ Enum
        }
        cboStatus.setValue("Tất cả");

        filterBox.getChildren().addAll(new Label("Lọc nhanh:"), txtSearch, cboStatus);

        // Khởi tạo bảng và load dữ liệu
        initializeTable();
        setupFilterLogic(); // Kích hoạt logic lọc
        refreshTableData();

        // Gán sự kiện
        createButton.setOnAction(event -> createOrder());
        approveButton.setOnAction(event -> act("Approve"));
        cancelButton.setOnAction(event -> act("Cancel"));
        pickupButton.setOnAction(event -> act("Pickup"));
        completeButton.setOnAction(event -> act("Done"));
        // Thêm các thành phần vào Layout
        layout.getChildren().addAll(titleLabel, filterBox, controlBar, ordersTable);
        if (!(currentUser instanceof Admin)) {
            txtSearch.setVisible(false);
            txtSearch.setManaged(false);
        }
        return layout;
    }

    // Xử lý các hành động trên đơn hàng (Duyệt, Hủy, Nhận, Giao)
    private void act(String action) {
        Order selectedOrder = ordersTable.getSelectionModel().getSelectedItem();
        if(selectedOrder == null) {
            showMessage("Vui lòng chọn một đơn hàng!");
            return;
        }

        try {
            switch (action) {
                case "Approve" -> actionService.approveOrder(selectedOrder);
                case "Pickup"  -> actionService.assignShipper(selectedOrder, currentUser);
                case "Done"    -> actionService.completeOrder(selectedOrder, currentUser);
                case "Cancel"  -> actionService.cancelOrder(selectedOrder);
                default -> throw new RuntimeException("Hành động không xác định!");
            }
            // Nếu thành công
            refreshTableData();
            showMessage("Thao tác thành công!");

        } catch (RuntimeException ex) {
            // Nếu thất bại
            showMessage(ex.getMessage());
        }
    }

    // Khởi tạo cấu trúc bảng với các cột
    private void initializeTable() {
        TableColumn<Order, Integer> orderIdColumn = new TableColumn<>("ID");
        orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("orderID"));

        TableColumn<Order, String> dateColumn = new TableColumn<>("Ngày");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("orderDate"));

        TableColumn<Order, String> customerColumn = new TableColumn<>("Khách");
        customerColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomer().getName()));

        TableColumn<Order, String> phoneColumn = new TableColumn<>("Số điện thoại");
        phoneColumn.setCellValueFactory(data ->
                new SimpleStringProperty(queryService.getDisplayPhone(data.getValue(), currentUser))
        );
        phoneColumn.setMinWidth(100);
        phoneColumn.setStyle("-fx-alignment: CENTER-LEFT;");

        // Thông tin Shipper
        TableColumn<Order, String> shipperColumn = new TableColumn<>("Shipper");
        shipperColumn.setCellValueFactory(cellData -> {
            // Kiểm tra xem đơn hàng đã có Shipper chưa
            if (cellData.getValue().getShipper() == null) {
                return new SimpleStringProperty("-");
            }
            // Hiển thị tên và số điện thoại Shipper
            return new SimpleStringProperty(
                    cellData.getValue().getShipper().getName()
            );
        });
        shipperColumn.setMinWidth(140);

        TableColumn<Order, String> moneyColumn = new TableColumn<>("Tổng Tiền");
        moneyColumn.setCellValueFactory(cellData -> {
            double total = cellData.getValue().getTotalAmount();
            return new SimpleStringProperty(String.format("%,.0f", total));
        });

        TableColumn<Order, String> orderStatusColumn = new TableColumn<>("Trạng Thái Đơn Hàng");
        orderStatusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus().getValue())
        );

        TableColumn<Order, String> paymentStatusColumn = new TableColumn<>("Thanh Toán");
        paymentStatusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPayment().getStatus())
        );

        // Thêm tất cả các cột vào bảng
        ordersTable.getColumns().addAll(
                orderIdColumn,
                dateColumn,
                customerColumn,
                phoneColumn,
                shipperColumn,
                moneyColumn,
                orderStatusColumn,
                paymentStatusColumn
        );

        // Click để xem chi tiết đơn hàng
        ordersTable.setRowFactory(tv -> {
            TableRow<Order> row = new TableRow<>();
            // Xử lý sự kiện click chuột
            row.setOnMouseClicked(event -> {
                // Kiểm tra click đúp (2 lần) và hàng không rỗng
                if (event.getClickCount() == 2 && (! row.isEmpty()) ) {
                    Order rowData = row.getItem();
                    new OrderDetailDialog().show(rowData);
                }
            });
            return row;
        });
        ordersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    // refresh dữ liệu trong bảng
    private void refreshTableData() {
        // Gọi hàm lấy đơn hàng theo User từ Service
        List<Order> ordersList = queryService.getOrdersForUser(currentUser);
        masterData.setAll(ordersList);
        ordersTable.refresh();
    }

    // Tạo đơn hàng mới (chỉ cho Customer)
    private void createOrder() {
        new CreateOrderView(actionService, queryService, (Customer) currentUser, this::refreshTableData).show();
    }

    // Thiết lập bộ lọc
    private void setupFilterLogic() {
        if (currentUser instanceof Shipper) {
            // Shipper: Chỉ hiện đơn hàng Pending, In Transit, Delivered
            cboStatus.setItems(FXCollections.observableArrayList(
                    "Tất cả", "Pending", "In Transit", "Delivered"
            ));
        }
        else {
            // Admin & Customer: Hiển thị đầy đủ trạng thái đơn hàng
            cboStatus.setItems(FXCollections.observableArrayList(
                    "Tất cả", "Created", "Pending", "In Transit", "Delivered", "Cancelled"
            ));
        }
        // Chọn mặc định "Tất cả"
        cboStatus.setValue("Tất cả");

        javafx.collections.transformation.FilteredList<Order> filteredData =
                new javafx.collections.transformation.FilteredList<>(masterData, p -> true);

        Runnable updateFilter = () -> {
            String keyword = txtSearch.getText().toLowerCase();
            String status = cboStatus.getValue();

            // Kiểm tra null an toàn
            if (status == null) return;

            filteredData.setPredicate(order -> {
                // Lọc theo trạng thái
                boolean matchStatus = status.equals("Tất cả") ||
                        order.getStatus().getValue().equals(status);

                // Phân quyền lọc
                if (currentUser instanceof Admin) {
                    // Admin: Status + Từ khóa
                    if (keyword.isEmpty()) {
                        return matchStatus;
                    }
                    else {
                        String name = order.getCustomer().getName().toLowerCase();
                        String id = String.valueOf(order.getOrderID());
                        boolean matchKeyword = name.contains(keyword) || id.contains(keyword);
                        return matchStatus && matchKeyword;
                    }
                }
                else {
                    // Customer & Shipper: Chỉ lọc theo Status
                    return matchStatus;
                }
            });
        };

        txtSearch.textProperty().addListener((o, old, val) -> updateFilter.run());
        cboStatus.valueProperty().addListener((o, old, val) -> updateFilter.run());

        javafx.collections.transformation.SortedList<Order> sortedData =
                new javafx.collections.transformation.SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(ordersTable.comparatorProperty());
        ordersTable.setItems(sortedData);
    }

    private void showMessage(String measage) {
        new Alert(Alert.AlertType.INFORMATION, measage).showAndWait();
    }
}