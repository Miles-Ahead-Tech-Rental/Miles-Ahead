package Backend.SubClasses.Item;

import Backend.Entity.Item;
import Backend.Enumeration.ItemCategory;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;

public class Laptop extends Item {
    @Override public ItemCategory getCategory() { return ItemCategory.LAPTOP; }
    private String processor;
    private int ramGB;
    private int storageGB;
    private double screenSizeInches;

    public Laptop(String itemId, String name, String brand, String description, double dailyRate, ItemCondition itemCondition, ItemStatus itemStatus, ItemCategory itemCategory, boolean available, String processor, int ramGB, int storageGB, double screenSizeInches) {
        super(itemId, name, brand, description, dailyRate, itemCondition, itemStatus, itemCategory, available);
        this.processor = processor;
        this.ramGB = ramGB;
        this.storageGB = storageGB;
        this.screenSizeInches = screenSizeInches;
    }

    public String getProcessor() {
        return processor;
    }

    public void setProcessor(String processor) {
        this.processor = processor;
    }

    public int getRamGB() {
        return ramGB;
    }

    public void setRamGB(int ramGB) {
        this.ramGB = ramGB;
    }

    public int getStorageGB() {
        return storageGB;
    }

    public void setStorageGB(int storageGB) {
        this.storageGB = storageGB;
    }

    public double getScreenSizeInches() {
        return screenSizeInches;
    }

    public void setScreenSizeInches(double screenSizeInches) {
        this.screenSizeInches = screenSizeInches;
    }
}
