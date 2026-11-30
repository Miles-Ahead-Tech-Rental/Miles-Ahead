package Backend.Managers;

import Backend.Entity.Item;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;

import java.util.ArrayList;
import java.util.List;

public class InventoryManager {
    private final List<Item> items = new ArrayList<>();

    public void addItem(Item item) {
        items.add(item);
    }

    public List<Item> searchCatalog(String keyword, double minPrice, double maxPrice) {
        String lowercaseKeyword = keyword.toLowerCase();
        List<Item> tempList = new ArrayList<>();
        for (Item item: items) {
            if (item.getName().toLowerCase().contains(lowercaseKeyword)) {
                tempList.add(item);
            }
        }
        return tempList;
    }

    public void updateStatus(Item item, ItemStatus itemStatus) {
        for (Item item1: items) {
            if (item.equals(item1)) {
                item1.setItemStatus(itemStatus);
                break;
            }
        }
    }

    public void updateCondition(Item item, ItemCondition itemCondition) {
        for (Item item1: items) {
            if (item.equals(item1)) {
                item1.setItemCondition(itemCondition);
                break;
            }
        }
    }




}
