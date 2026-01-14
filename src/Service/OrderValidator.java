package Service;

import Entity.*;
import java.util.List;

public class OrderValidator {
    // Kiểm tra món mới thêm vào giỏ
    public static void validateItemForCart(List<OrderDetail> currentCart, Item newItem) {
        // Nếu giỏ hàng đang trống thì món nào cũng OK
        if (currentCart == null || currentCart.isEmpty()) {
            return;
        }

        // Lấy ID quán của món đầu tiên trong giỏ làm chuẩn
        int currentShopID = currentCart.get(0).getItem().getShop().getShopID();

        // So sánh với món mới định thêm
        if (newItem.getShop().getShopID() != currentShopID) {
            throw new RuntimeException(
                    "Lỗi: Bạn chỉ được đặt món từ CÙNG MỘT QUÁN!\n" +
                            "Giỏ hàng hiện tại: " + currentCart.get(0).getItem().getShop().getName() + "\n" +
                            "Vui lòng xóa giỏ hàng cũ nếu muốn đặt quán khác."
            );
        }
    }

    public static void validateSameShop(List<OrderDetail> details) {
        if (details == null || details.isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ít nhất một món ăn!");
        }
        // Lấy shopID của món đầu tiên
        int firstShopID = details.get(0).getItem().getShop().getShopID();

        // Kiểm tra tất cả các món còn lại
        boolean isSameShop = details.stream().allMatch(
                orderDetail -> orderDetail.getItem().getShop().getShopID() == firstShopID
        );
        if (!isSameShop) {
            throw new RuntimeException("Lỗi: Đơn hàng chỉ được phép đặt món từ CÙNG MỘT QUÁN!");
        }
    }
}