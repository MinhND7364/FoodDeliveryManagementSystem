package Entity;

// Lớp Shipper kế thừa từ User
public class Shipper extends User {
    private int shipperID;
    private String vehicleType;
    private String currentLocation; // Khu vực hoạt động ưu tiên
    private boolean available = true; // true = Rảnh, false = Bận

    public Shipper(String name, String phone, String address, int shipperID, String vehicleType, String currentLocation, String username, String password, boolean isLocked) {
        super(name, phone, address, username, password, isLocked);
        this.shipperID = shipperID;
        this.vehicleType = vehicleType;
        this.currentLocation = currentLocation;
    }

    public int getShipperID() {
        return shipperID;
    }
    public String getVehicleType() {
        return vehicleType;
    }
    public String getCurrentLocation() {
        return currentLocation;
    }

    // Quản lý trạng thái làm việc
    public boolean isAvailable() {
        return available;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public UserRole getUserType() {
        return UserRole.SHIPPER;
    }
}