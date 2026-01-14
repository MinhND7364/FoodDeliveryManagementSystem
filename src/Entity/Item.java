package Entity;

// Lớp mặt hàng
public class Item {
    private int itemID;
    private String itemName;
    private double price;
    private String description;
    private Shop shop;

    public Item(int itemID, String itemName, double price, String description, Shop shop) {
        this.itemID = itemID;
        this.itemName = itemName;
        this.price = price;
        this.description = description;
        this.shop = shop;
    }

    public int getItemID() {
        return itemID;
    }
    public String getItemName() {
        return itemName;
    }
    public double getPrice() {
        return price;
    }
    public String getDescription() {
        return description;
    }
    public Shop getShop() {
        return shop;
    }

    @Override
    public String toString() {
        // Hiển thị tên món, tên quán và mô tả ngắn gọn
        return itemName + " [" + shop.getName() + "] - " + String.format("%,.0f", price) + "đ";
    }
}