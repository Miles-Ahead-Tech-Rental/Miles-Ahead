package Backend.Managers;

import Backend.Entity.Item;
import Backend.Enumeration.ItemCategory;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private final UserManager userManager;
    private final ReservationManager reservationManager;
    private final List<Item> items;

    public DataManager() {
        this.userManager = new UserManager();
        this.reservationManager = new ReservationManager();
        this.items = new ArrayList<>();
    }

    public UserManager getUserManager() {
        return userManager;
    }

    public ReservationManager getReservationManager() {
        return reservationManager;
    }

    public List<Item> getItems() {
        return items;
    }

    public void addItem(Item item) {
        if (item != null) {
            items.add(item);
        }
    }

    public Item findItemById(String itemId) {
        if (itemId == null) {
            return null;
        }
        for (Item item : items) {
            if (item.getItemId().equalsIgnoreCase(itemId.trim())) {
                return item;
            }
        }
        return null;
    }

    public void loadSampleData() {
        if (!items.isEmpty()) {
            return;
        }
        items.add(new Item(
                "ITM-001",
                "MacBook Pro 14",
                "Apple",
                "M3 Pro laptop with 16GB RAM and 512GB SSD",
                35.00,
                ItemCondition.values()[0],
                ItemStatus.values()[0],
                ItemCategory.values()[0],
                true
        ));
        items.add(new Item(
                "ITM-002",
                "Sony A7 IV Camera",
                "Sony",
                "Full-frame mirrorless camera with 28-70mm lens",
                45.00,
                ItemCondition.values()[0],
                ItemStatus.values()[0],
                ItemCategory.values()[0],
                true
        ));
    }
}
