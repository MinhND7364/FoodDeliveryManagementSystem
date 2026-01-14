package Utils;

import Entity.*;
import java.io.*;
import java.util.*;
import java.time.*;

// Class DataManager: Xử lý việc lưu/đọc dữ liệu
public class DataManager {
    // Đường dẫn thư mục Data
    private static final String PATH = "src/Data/";

    // Tải dữ liệu lên hệ thống: Nhận đầu vào là DataStore
    public void loadData(DataStore dataStore) {
        try {
            System.out.println("--- Đang tải dữ liệu ---");

            // Xóa dữ liệu cũ trên RAM
            dataStore.getItems().clear();
            dataStore.getCustomers().clear();
            dataStore.getShippers().clear();
            dataStore.getOrders().clear();

            // Load danh sách
            dataStore.getShops().addAll(loadShops(
                    PATH + "shops.csv")
            );
            dataStore.getItems().addAll(loadItems(
                    PATH + "items.csv",
                    dataStore.getShops())
            );
            dataStore.getCustomers().addAll(loadCustomers(
                    PATH + "customers.csv")
            );
            dataStore.getShippers().addAll(loadShippers(
                    PATH + "shippers.csv")
            );
            dataStore.getOrders().addAll(loadOrders(
                    PATH + "orders.csv",
                    dataStore.getCustomers(),
                    dataStore.getItems(),
                    dataStore.getShippers())
            );

            // Đồng bộ bộ đếm ID
            syncIdGen(dataStore);

            // Chốt trạng thái shipper
            // Reset tất cả Shipper về rảnh
            for (Shipper shipper : dataStore.getShippers()) {
                shipper.setAvailable(true);
            }
            // Quét toàn bộ đơn hàng, hễ thấy đơn nào "In Transit" thì cho Shipper đó BẬN
            for (Order order : dataStore.getOrders()) {
                if (OrderStatus.IN_TRANSIT.equals(order.getStatus()) && order.getShipper() != null) {
                    order.getShipper().setAvailable(false);
                }
            }
        }
        catch (FileNotFoundException e) {
            System.out.println("File chưa tồn tại, sẽ tạo mới khi lưu");
        }
        catch (IOException e) {
            System.err.println("Lỗi đọc file: " + e.getMessage());
        }
        catch (NumberFormatException e) {
            System.err.println("Dữ liệu file bị hỏng: " + e.getMessage());
        }
    }

    // Các hàm đọc file để tải dữ liệu
    private List<Shop> loadShops(String filePath) throws IOException {
        List<Shop> shopList = new ArrayList<>();
        File file = new File(filePath);
        if(!file.exists()) return shopList;
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine(); // Bỏ qua header
        while((line = reader.readLine()) != null) {
            String[] data = line.split(",");
            if(data.length >= 5) {
                shopList.add(new Shop(
                        Integer.parseInt(data[0]), // id
                        data[1], // name
                        data[2], // address
                        LocalTime.parse(data[3]), // openTime (08:00)
                        LocalTime.parse(data[4])  // closeTime (22:00)
                ));
            }
        }
        reader.close();
        return shopList;
    }

    private List<Item> loadItems(String filePath, List<Shop> shops) throws IOException {
        List<Item> itemList = new ArrayList<>();
        File file = new File(filePath);
        if(!file.exists()) return itemList;
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine();
        while((line = reader.readLine()) != null) {
            String[] data = line.split(",");
            if(data.length >= 5) {
                int shopID = Integer.parseInt(data[4]);
                // Tìm quán tương ứng
                Shop shop = shops.stream().filter(
                                s -> s.getShopID() == shopID)
                        .findFirst()
                        .orElse(null);

                if (shop != null) {
                    itemList.add(new Item(
                            Integer.parseInt(data[0]),
                            data[1],
                            Double.parseDouble(data[2]),
                            data[3],
                            shop
                    ));
                }
            }
        }
        reader.close();
        return itemList;
    }

    private List<Customer> loadCustomers(String filePath) throws IOException {
        List<Customer> customerList = new ArrayList<>();
        File file = new File(filePath);
        if(!file.exists()) return customerList;
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine();
        while((line = reader.readLine()) != null) {
            String[] data = line.split(",");
            if(data.length >= 7) {
                customerList.add(new Customer(data[0], data[1], data[2], Integer.parseInt(data[3]),
                        data[4], data[5], Boolean.parseBoolean(data[6])));
            }
        }
        reader.close();
        return customerList;
    }

    private List<Shipper> loadShippers(String filePath) throws IOException {
        List<Shipper> shipperList = new ArrayList<>();
        File file = new File(filePath);
        if(!file.exists()) return shipperList;
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine();
        while((line = reader.readLine()) != null) {
            String[] data = line.split(",");
            if(data.length >= 9) {
                shipperList.add(new Shipper(data[0], data[1], data[2], Integer.parseInt(data[3]),
                        data[4], data[5], data[6], data[7], Boolean.parseBoolean(data[8])));
            }
        }
        reader.close();
        return shipperList;
    }

    private List<Order> loadOrders(String filePath, List<Customer> customerList, List<Item> itemList, List<Shipper> shipperList) throws IOException {
        Map<Integer, Customer> customerMap = new HashMap<>();
        for (Customer customer : customerList) customerMap.put(customer.getCustomerID(), customer);

        Map<Integer, Item> itemMap = new HashMap<>();
        for (Item item : itemList) itemMap.put(item.getItemID(), item);

        Map<Integer, Shipper> shipperMap = new HashMap<>();
        for (Shipper shipper : shipperList) shipperMap.put(shipper.getShipperID(), shipper);

        List<Order> orderList = new ArrayList<>();
        File file = new File(filePath);
        if(!file.exists()) return orderList;
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine();
        while((line = reader.readLine()) != null) {
            String[] data = line.split(",");
            if(data.length >= 5) {
                Customer customer = customerMap.get(Integer.parseInt(data[1]));
                if(customer != null) {
                    List<OrderDetail> details = new ArrayList<>();
                    int orderId = Integer.parseInt(data[0]);

                    // Xử lý chuỗi Item: "3001:2;3002:1" (ID:Quantity)
                    if(!data[2].isEmpty()) {
                        for(String part : data[2].split(";")) {
                            try {
                                String[] itemPart = part.split(":");
                                int itemId = Integer.parseInt(itemPart[0]);
                                int quantity = Integer.parseInt(itemPart[1]);

                                Item it = itemMap.get(itemId);
                                if(it != null) {
                                    // Tạo OrderDetail
                                    details.add(new OrderDetail(orderId, it, quantity, it.getPrice()));
                                }
                            } catch(Exception e){}
                        }
                    }
                    String orderDate = data.length > 4 ? data[4] : "Unknown";
                    Order order = new Order(orderId, customer, details, orderDate);

                    if (data.length >= 6) {
                        int shipperId = Integer.parseInt(data[5]);
                        if (shipperId > 0) {
                            Shipper shipper = shipperMap.get(shipperId);
                            if (shipper != null) order.assignShipper(shipper);
                        }
                    }
                    order.updateStatus(OrderStatus.fromCSV(data[3]));
                    orderList.add(order);
                }
            }
        }
        reader.close();
        return orderList;
    }

    // Đồng bộ ID cho các thực thể
    private void syncIdGen(DataStore store) {
        IdGen.initOrder(store.getOrders().stream()
                .mapToInt(Order::getOrderID)
                .max().orElse(4000)
        );
        IdGen.initCustomer(store.getCustomers().stream()
                .mapToInt(Customer::getCustomerID)
                .max().orElse(1000)
        );
        IdGen.initShipper(store.getShippers().stream()
                .mapToInt(Shipper::getShipperID)
                .max().orElse(2000)
        );
        IdGen.initPayment(store.getOrders().stream()
                .map(Order::getPayment)
                .mapToInt(Payment::getPaymentID)
                .max().orElse(5000)
        );
        IdGen.initShop(store.getShops().stream()
                .mapToInt(Shop::getShopID)
                .max().orElse(6000)
        );
    }

    // Chuẩn hóa xâu để tránh dấu phẩy lưu vào file CSV
    private String clean(String input) {
        if (input == null) return "";
        return input.replace(",", " -").trim();
    }

    // Lưu dữ liệu vào các file CSV
    public void saveData(DataStore store) {
        File directory = new File(PATH);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        try {
            save(PATH+"shops.csv", "shopid,name,address,openTime,closeTime",
                    store.getShops(),
                    (shop, printWriter) ->
                            printWriter.println(shop.getShopID() + "," +
                                    clean(shop.getName()) + "," +
                                    clean(shop.getAddress()) + "," +
                                    shop.getOpenTime() + "," +
                                    shop.getCloseTime()));

            save(PATH+"items.csv", "itemid,name,price,description,shopid", store.getItems(),
                    (item, printWriter) ->
                            printWriter.println(item.getItemID() + "," +
                                    clean(item.getItemName()) + "," +
                                    item.getPrice() + "," +
                                    clean(item.getDescription()) + "," +
                                    item.getShop().getShopID()));

            save(PATH+"customers.csv", "name,phone,address,customerid,username,password,isLocked", store.getCustomers(),
                    (customer, printWriter) ->
                            printWriter.println(clean(customer.getName()) + "," +
                                    clean(customer.getPhone()) + "," +
                                    clean(customer.getAddress()) + "," +
                                    customer.getCustomerID() + "," +
                                    clean(customer.getUsername()) + "," +
                                    clean(customer.getPassword()) + "," +
                                    customer.isLocked()));

            save(PATH+"shippers.csv", "name,phone,address,shipperid,vehicle,location,username,password,isLocked", store.getShippers(),
                    (shipper, printWriter) ->
                            printWriter.println(clean(shipper.getName()) + "," +
                                    clean(shipper.getPhone()) + "," +
                                    clean(shipper.getAddress()) + "," +
                                    shipper.getShipperID() + "," +
                                    clean(shipper.getVehicleType()) + "," +
                                    clean(shipper.getCurrentLocation()) + "," +
                                    clean(shipper.getUsername()) + "," +
                                    clean(shipper.getPassword()) + "," +
                                    shipper.isLocked()));

            save(PATH+"orders.csv",
                    "orderid,customerId,items(id:qty),status,date,shipperid",
                    store.getOrders(),
                    (order, printWriter) -> {
                        StringBuilder sb = new StringBuilder();
                        for(OrderDetail detail : order.getOrderDetails()){
                            if(sb.length()>0) sb.append(";");
                            // Lưu format: ID:Quantity
                            sb.append(detail.getItem().getItemID()).append(":").append(detail.getQuantity());
                        }
                        int shipperId = (order.getShipper() == null) ? 0 : order.getShipper().getShipperID();
                        printWriter.println(order.getOrderID()+","+
                                order.getCustomer().getCustomerID()+","+
                                sb+","+
                                order.getStatus().getValue()+","+
                                order.getOrderDate()+","+
                                shipperId
                        );
                    }
            );
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    private <T> void save(String filePath, String header, List<T> list, Writer<T> writer) throws IOException {
        PrintWriter printWriter = new PrintWriter(new FileWriter(filePath));
        printWriter.println(header);
        for(T item:list) {
            writer.write(item, printWriter);
        }
        printWriter.close();
    }
    interface Writer<T> {
        void write(T item, PrintWriter printWriter);
    }
}