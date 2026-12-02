package Backend.SubClasses.Item;

import Backend.Entity.Item;
import Backend.Enumeration.ItemCategory;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;

public class Projector extends Item {
    @Override public ItemCategory getCategory() { return ItemCategory.PROJECTOR; }
    private int brightnessLumens;
    private String nativeResolution;

    public Projector(String itemId, String name, String brand, String description, double dailyRate, ItemCondition itemCondition, ItemStatus itemStatus, ItemCategory itemCategory, boolean available, int brightnessLumens, String nativeResolution) {
        super(itemId, name, brand, description, dailyRate, itemCondition, itemStatus, itemCategory, available);
        this.brightnessLumens = brightnessLumens;
        this.nativeResolution = nativeResolution;
    }

    public int getBrightnessLumens() {
        return brightnessLumens;
    }

    public void setBrightnessLumens(int brightnessLumens) {
        this.brightnessLumens = brightnessLumens;
    }

    public String getNativeResolution() {
        return nativeResolution;
    }

    public void setNativeResolution(String nativeResolution) {
        this.nativeResolution = nativeResolution;
    }
}
