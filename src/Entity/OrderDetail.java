package Entity;

public class OrderDetail {
    private int orderID; // Lưu ID Order thay vì order để tránh vòng lặp vô tận khi đọc/ghi
    private Item item;
    private int quantity;
    private double priceAtPurchase; // Lưu giá tại thời điểm mua

    public OrderDetail(int orderID, Item item, int quantity, double priceAtPurchase) {
        this.orderID = orderID;
        this.item = item;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
    }

    // Tính thành tiền: Giá x Số lượng
    public double getLineTotal() {
        return priceAtPurchase * quantity;
    }

    // Setter để cập nhật OrderID sau khi tạo đơn hàng mới
    public void setOrderID(int orderID) {
        this.orderID = orderID;
    }

    public int getOrderID() {
        return orderID;
    }
    public Item getItem() {
        return item;
    }
    public int getQuantity() {
        return quantity;
    }
    public double getPriceAtPurchase() {
        return priceAtPurchase;
    }

    @Override
    public String toString() {
        return item.getItemName() + " (x" + quantity + ")";
    }
}