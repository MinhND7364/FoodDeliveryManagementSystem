package Entity;

import java.util.ArrayList;
import java.util.List;

// Lớp lưu trữ dữ liệu
public class DataStore {
    // Các danh sách lưu trữ dữ liệu
    private final List<Order> orders = new ArrayList<>();
    private final List<Shipper> shippers = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private final List<Shop> shops = new ArrayList<>();

    public List<Order> getOrders() {
        return orders;
    }
    public List<Shipper> getShippers() {
        return shippers;
    }
    public List<Customer> getCustomers() {
        return customers;
    }
    public List<Item> getItems() {
        return items;
    }
    public List<Shop> getShops() {
        return shops;
    }
}