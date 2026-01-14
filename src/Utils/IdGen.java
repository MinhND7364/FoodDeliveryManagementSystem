package Utils;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGen {
    // Giá trị khởi điểm cho các loại ID
    private static final AtomicInteger CUSTOMER_COUNTER = new AtomicInteger(1000);
    private static final AtomicInteger SHIPPER_COUNTER = new AtomicInteger(2000);
    private static final AtomicInteger ITEM_COUNTER = new AtomicInteger(3000);
    private static final AtomicInteger ORDER_COUNTER = new AtomicInteger(4000);
    private static final AtomicInteger PAYMENT_COUNTER = new AtomicInteger(5000);
    private static final AtomicInteger SHOP_COUNTER = new AtomicInteger(6000);

    // Các phương thức lấy ID mới
    public static int nextCustomerId() {
        return CUSTOMER_COUNTER.incrementAndGet();
    }
    public static int nextShipperId() {
        return SHIPPER_COUNTER.incrementAndGet();
    }
    public static int nextItemId() {
        return ITEM_COUNTER.incrementAndGet();
    }
    public static int nextOrderId() {
        return ORDER_COUNTER.incrementAndGet();
    }
    public static int nextPaymentId() {
        return PAYMENT_COUNTER.incrementAndGet();
    }
    public static int nextShopId() {
        return SHOP_COUNTER.incrementAndGet();
    }

    // Phương thức đồng bộ ID (Dùng khi khởi động app)
    public static void initOrder(int max) {
        ORDER_COUNTER.set(max);
    }
    public static void initCustomer(int max) {
        CUSTOMER_COUNTER.set(max);
    }
    public static void initShipper(int max) {
        SHIPPER_COUNTER.set(max);
    }
    public static void initPayment(int max) {
        PAYMENT_COUNTER.set(max);
    }
    public static void initItem(int max) {
        ITEM_COUNTER.set(max);
    }
    public static void initShop(int max) {
        SHOP_COUNTER.set(max);
    }
}