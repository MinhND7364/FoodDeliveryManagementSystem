package Service;

import Entity.*;
import Utils.DataManager;
import java.util.List;

// Liệt kê danh sách các quán để dễ quản lý, theo dõi
public class ShopService {
    private DataStore dataStore;
    private DataManager dataManager;

    public ShopService(DataStore dataStore, DataManager dataManager) {
        this.dataStore = dataStore;
        this.dataManager = dataManager;
    }

    public List<Shop> getAllShops() {
        return dataStore.getShops();
    }
}