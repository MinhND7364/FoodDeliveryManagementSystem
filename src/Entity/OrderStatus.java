package Entity;

// Đinh nghĩa các trạng thái của đơn hàng
public enum OrderStatus {
    CREATED("Created"),
    PENDING("Pending"),
    IN_TRANSIT("In Transit"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    // Lưu trữ các giá trị chuỗi tương ứng
    private final String value;

    OrderStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    // Chuyển đổi từ một chuỗi (String) đọc được từ file CSV ngược lại thành Enum.
    public static OrderStatus fromCSV(String text) {
        for (OrderStatus status : OrderStatus.values()) {
            // So sánh không phân biệt hoa thường
            if (status.value.equalsIgnoreCase(text)) {
                return status;
            }
        }
        // Nếu dữ liệu file bị lỗi, mặc định trả về trạng thái đầu tiên
        return CREATED;
    }
}