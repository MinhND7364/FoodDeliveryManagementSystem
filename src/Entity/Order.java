package Entity;

import Utils.IdGen;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Lớp đơn hàng
public class Order {
    public static final double SHIPPING_FEE = 15000;// Đã bị hủy

    private int orderID;
    private Customer customer; // Khách hàng đặt đơn
    private List<OrderDetail> orderDetails; // Danh sách các chi tiết đơn hàng
    private OrderStatus status;
    private Shipper shipper; // Shipper giao hàng, có thể là null nếu chưa có ai nhận
    private Payment payment;
    private String orderDate;

    // Constructor tạo mới
    public Order(int orderID, Customer customer, List<OrderDetail> orderDetails) {
        this.orderID = orderID;
        this.customer = customer;
        this.orderDetails = orderDetails;
        // Mặc định là CREATED (Chờ Admin duyệt)
        this.status = OrderStatus.CREATED;
        for(OrderDetail detail : orderDetails) {
            detail.setOrderID(orderID);
        }
        double grandTotal = calculateItemsTotal() + SHIPPING_FEE;
        this.payment = new Payment(IdGen.nextPaymentId(), grandTotal);
        this.orderDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    // Constructor đọc từ file
    public Order(int orderID, Customer customer, List<OrderDetail> orderDetails, String date) {
        // Status sẽ được set ngay sau đó bằng hàm updateStatus()
        this.orderID = orderID;
        this.customer = customer;
        this.orderDetails = orderDetails;
        double grandTotal = calculateItemsTotal() + SHIPPING_FEE;
        this.payment = new Payment(IdGen.nextPaymentId(), grandTotal);
        this.orderDate = date;
    }

    // Tổng tiền món hàng
    public double calculateItemsTotal() {
        return orderDetails.stream().mapToDouble(OrderDetail::getLineTotal).sum();
    }

    // Tổng tiền đơn hàng
    public double getTotalAmount() {
        return this.payment.getAmount();
    }

    // Cập nhật trạng thái của đơn hàng
    public void updateStatus(OrderStatus newStatus) {
        this.status = newStatus;
        // Nếu giao xong -> Thanh toán xong và Shipper rảnh
        if (OrderStatus.DELIVERED.equals(newStatus)) {
            this.payment.processPayment(); // Đơn hàng được thanh toán khi hoàn thành giao hàng
            // Khi đơn hàng đã giao xong thì sẽ chuyển shipper đó rảnh
            if (this.shipper != null) {
                this.shipper.setAvailable(true);
            }
        }
    }

    // Khi một Shipper nhận đơn hàng thì sẽ chuyển trạng thái sang bận
    public void assignShipper(Shipper shipper) {
        this.shipper = shipper;
        this.status = OrderStatus.IN_TRANSIT;
        shipper.setAvailable(false); // Khóa Shipper
    }

    public int getOrderID() {
        return orderID;
    }
    public Customer getCustomer() {
        return customer;
    }
    public List<OrderDetail> getOrderDetails() {
        return orderDetails;
    }
    public OrderStatus getStatus() {
        return status;
    }
    public Shipper getShipper() {
        return shipper;
    }
    public Payment getPayment() {
        return payment;
    }
    public String getOrderDate() {
        return orderDate;
    }

    @Override
    public String toString() {
        return "Order #" + orderID + " [" + status + "]";
    }
}