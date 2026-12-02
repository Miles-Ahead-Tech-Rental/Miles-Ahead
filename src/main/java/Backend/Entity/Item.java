package Backend.Entity;

import Backend.Enumeration.ItemCategory;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;

import java.util.Objects;

public abstract class Item implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    public abstract ItemCategory getCategory();
    public void setStatus(ItemStatus status) { setItemStatus(status); }
    public void setCondition(ItemCondition condition) { setItemCondition(condition); }
    private String itemId;
    private String name;
    private String brand;
    private String description;
    private double dailyRate;
    private ItemCondition itemCondition;
    private ItemStatus itemStatus;
    private ItemCategory itemCategory;
    private boolean available;

    public Item(String itemId, String name, String brand, String description, double dailyRate, ItemCondition itemCondition, ItemStatus itemStatus, ItemCategory itemCategory, boolean available) {
        this.itemId = itemId;
        this.name = name;
        this.brand = brand;
        this.description = description;
        this.dailyRate = dailyRate;
        this.itemCategory = itemCategory;
        this.itemStatus = itemStatus;
        this.itemCondition = itemCondition;
        this.available = available;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public ItemCondition getItemCondition() {
        return itemCondition;
    }

    public void setItemCondition(ItemCondition itemCondition) {
        this.itemCondition = itemCondition;
    }

    public ItemStatus getItemStatus() {
        return itemStatus;
    }

    public void setItemStatus(ItemStatus itemStatus) {
        this.itemStatus = itemStatus;
    }

    public ItemCategory getItemCategory() {
        return getCategory();
    }

    public void setItemCategory(ItemCategory itemCategory) {
        this.itemCategory = itemCategory;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Item item)) return false;
        return Double.compare(getDailyRate(), item.getDailyRate()) == 0 && isAvailable() == item.isAvailable() && Objects.equals(getItemId(), item.getItemId()) && Objects.equals(getName(), item.getName()) && Objects.equals(getBrand(), item.getBrand()) && Objects.equals(getDescription(), item.getDescription()) && getItemCondition() == item.getItemCondition() && getItemStatus() == item.getItemStatus() && getItemCategory() == item.getItemCategory();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getItemId(), getName(), getBrand(), getDescription(), getDailyRate(), getItemCondition(), getItemStatus(), getItemCategory(), isAvailable());
    }
}


