package Entity;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Lớp Shop là các đối tác hợp tác với hệ thống
public class Shop {
    private int shopID;
    private String name;
    private String address;
    private LocalTime openTime;
    private LocalTime closeTime;

    public Shop(int shopID, String name, String address, LocalTime open, LocalTime close) {
        this.shopID = shopID;
        this.name = name;
        this.address = address;
        this.openTime = open;
        this.closeTime = close;
    }

    // Kiểm tra xem cửa hàng đang hoạt động không
    public boolean isOpenNow() {
        LocalTime now = LocalTime.now();
        return now.isAfter(openTime) && now.isBefore(closeTime);
    }

    public String getStatusString() {
        return isOpenNow() ? "🟢 Đang mở cửa" : "🔴 Đã đóng cửa";
    }

    // Trả về thời gian hoạt động
    public String getWorkingHours() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm");
        return openTime.format(dtf) + " - " + closeTime.format(dtf);
    }

    public int getShopID() {
        return shopID;
    }
    public String getName() {
        return name;
    }
    public String getAddress() {
        return address;
    }
    public LocalTime getOpenTime() {
        return openTime;
    }
    public LocalTime getCloseTime() {
        return closeTime;
    }
}