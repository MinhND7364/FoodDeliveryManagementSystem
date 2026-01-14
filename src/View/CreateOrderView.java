package View;

import Entity.Customer;
import Entity.Item;
import Entity.OrderDetail; // Import thêm OrderDetail
import Service.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.ArrayList;

public class CreateOrderView {
    private OrderActionService actionService;
    private OrderQueryService queryService;
    private Customer currentCustomer;
    private Runnable onSuccessCallback;

    // Danh sách giỏ hàng tạm thời (Lưu OrderDetail để có số lượng)
    private ObservableList<OrderDetail> cartItems = FXCollections.observableArrayList();

    public CreateOrderView(OrderActionService actionService, OrderQueryService queryService, Customer customer, Runnable onSuccess) {
        this.actionService = actionService;
        this.queryService = queryService;
        this.currentCustomer = customer;
        this.onSuccessCallback = onSuccess;
    }

    public void show() {
        Stage stage = new Stage();
        // Đổi sang HBox để chia 2 cột: Menu và Giỏ hàng
        HBox mainLayout = new HBox(15);
        mainLayout.setPadding(new Insets(15));
        mainLayout.setStyle("-fx-background-color: #f4f4f4;");

        // --- CỘT TRÁI: DANH SÁCH MÓN ĂN & CHỌN SỐ LƯỢNG ---
        VBox leftPane = new VBox(10);
        leftPane.setPrefWidth(380);

        Label lblMenu = new Label("🍱 CÁC MÓN ĂN");
        lblMenu.setFont(new Font("Arial", 18));
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Nhập tên món ăn / tên quán...");

        ListView<Item> itemsListView = new ListView<>();
        // Nạp dữ liệu ngay lập tức (tìm kiếm rỗng = lấy tất cả)
        itemsListView.setItems(FXCollections.observableArrayList(queryService.searchItems("")));
        // Nạp dữ liệu ban đầu
        itemsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) { // Kiểm tra click 2 lần
                Item selected = itemsListView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    new ItemDetailDialog().show(selected);
                }
            }
        });

        // Sự kiện tìm kiếm
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            itemsListView.setItems(FXCollections.observableArrayList(queryService.searchItems(newValue)));
        });

        // Hiển thị cell đẹp hơn (Tên món, Giá, Tên quán)
        itemsListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setGraphic(null);
                } else {
                    VBox box = new VBox(3);
                    Label name = new Label(item.getItemName());
                    name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                    Label info = new Label(String.format("%,.0f đ  -  🏪 %s", item.getPrice(), item.getShop().getName()));
                    info.setStyle("-fx-text-fill: #7f8c8d;");
                    box.getChildren().addAll(name, info);
                    setGraphic(box);
                }
            }
        });

        // Khu vực chọn số lượng và nút thêm
        HBox actionBox = new HBox(10);
        Spinner<Integer> quantitySpinner = new Spinner<>(1, 50, 1); // Min 1, Max 50, Step 1
        quantitySpinner.setPrefWidth(80);

        Button btnAddToCart = new Button("Thêm vào giỏ ➡");
        btnAddToCart.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        // Xử lý nút Thêm vào giỏ
        btnAddToCart.setOnAction(event -> {
            Item selectedItem = itemsListView.getSelectionModel().getSelectedItem();
            if (selectedItem == null) {
                showAlert("Vui lòng chọn một món ăn!");
                return;
            }
            try {
                // Gọi Service để xử lý (Code chuẩn)
                actionService.addToCart(cartItems, selectedItem, quantitySpinner.getValue());
            } catch (RuntimeException ex) {
                // Hiển thị lỗi từ Validator (ví dụ: lỗi khác quán)
                showAlert(ex.getMessage());
            }
        });

        actionBox.getChildren().addAll(new Label("Số lượng:"), quantitySpinner, btnAddToCart);
        leftPane.getChildren().addAll(lblMenu, searchField, itemsListView, actionBox);

        // --- CỘT PHẢI: GIỎ HÀNG (HIỂN THỊ ORDER DETAIL) ---
        VBox rightPane = new VBox(10);
        rightPane.setPrefWidth(420);
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        Label lblCart = new Label("🛒 GIỎ HÀNG");
        lblCart.setFont(new Font("Arial", 18));
        lblCart.setStyle("-fx-font-weight: bold; -fx-text-fill: #e67e22;");

        TableView<OrderDetail> cartTable = new TableView<>();

        // Cột Tên món
        TableColumn<OrderDetail, String> colName = new TableColumn<>("Món");
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getItem().getItemName()));

        // Cột Số lượng
        TableColumn<OrderDetail, Integer> colQty = new TableColumn<>("SL");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        // Cột Thành tiền
        TableColumn<OrderDetail, String> colTotal = new TableColumn<>("Thành tiền");
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(String.format("%,.0f", d.getValue().getLineTotal())));

        cartTable.getColumns().addAll(colName, colQty, colTotal);
        cartTable.setItems(cartItems); // Liên kết với danh sách cartItems
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Nút Xóa món
        Button btnRemove = new Button("Xóa món");
        btnRemove.setOnAction(e -> {
            OrderDetail selected = cartTable.getSelectionModel().getSelectedItem();
            if (selected != null) cartItems.remove(selected);
        });

        // Nút ĐẶT HÀNG (Quan trọng nhất)
        Button btnOrder = new Button("✅ XÁC NHẬN ĐẶT HÀNG");
        btnOrder.setMaxWidth(Double.MAX_VALUE);
        btnOrder.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10;");

        btnOrder.setOnAction(event -> {
            try {
                if (cartItems.isEmpty()) throw new RuntimeException("Giỏ hàng đang trống!");

                // GỌI SERVICE: Chuyển cartItems (ObservableList) thành ArrayList<OrderDetail>
                actionService.createOrder(currentCustomer, new ArrayList<>(cartItems));

                stage.close();
                if (onSuccessCallback != null) onSuccessCallback.run();
                new Alert(Alert.AlertType.INFORMATION, "Đơn hàng đã được tạo thành công!").showAndWait();

            } catch (RuntimeException ex) {
                showAlert(ex.getMessage());
            }
        });

        rightPane.getChildren().addAll(lblCart, cartTable, btnRemove, new Region(), btnOrder);

        // Thêm 2 cột vào layout chính
        mainLayout.getChildren().addAll(leftPane, new Separator(javafx.geometry.Orientation.VERTICAL), rightPane);

        stage.setScene(new Scene(mainLayout, 850, 600));
        stage.setTitle("Đặt Hàng Mới");
        stage.show();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Thông báo");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}