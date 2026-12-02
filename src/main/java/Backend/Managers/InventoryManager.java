package Backend.Managers;

import Backend.Entity.Item;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;

import java.util.ArrayList;
import java.util.List;

public class InventoryManager {
    private final List<Item> items = new ArrayList<>();

    public List<Item> getItems() { return List.copyOf(items); }
    public Item findItemById(String id) { return items.stream().filter(i -> i.getItemId().equalsIgnoreCase(id)).findFirst().orElse(null); }
    void restore(List<Item> values) { items.clear(); items.addAll(values); }
    public List<Item> searchCatalog(String keyword, double min, double max, Backend.Enumeration.ItemCategory category) {
        return searchCatalog(keyword,min,max).stream().filter(i -> category == null || i.getCategory() == category).toList();
    }
    public void addItem(Item item) {
        if (item == null || findItemById(item.getItemId()) != null) throw new IllegalArgumentException("Item ID already exists or item is invalid.");
        items.add(item);
    }

    public List<Item> searchCatalog(String keyword, double minPrice, double maxPrice) {
        String lowercaseKeyword = keyword.toLowerCase();
        List<Item> tempList = new ArrayList<>();
        for (Item item: items) {
            if ((item.getName() + " " + item.getBrand() + " " + item.getItemId() + " " + item.getItemCategory()).toLowerCase().contains(lowercaseKeyword)
                    && item.getDailyRate() >= minPrice && item.getDailyRate() <= maxPrice) {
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
