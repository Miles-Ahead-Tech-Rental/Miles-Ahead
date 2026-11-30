package Backend.SubClasses.Item;

import Backend.Entity.Item;
import Backend.Enumeration.ItemCategory;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;

public class Projector extends Item {
    //Variables
    private int brightnessLumes;
    private String nativeResolution;

    //Constructor
    public Projector(String itemId, String name, String brand, String description, double dailyRate, ItemCondition itemCondition, ItemStatus itemStatus, ItemCategory itemCategory, boolean available, int brightnessLumes, String nativeResolution) {
        super(itemId, name, brand, description, dailyRate, itemCondition, itemStatus, itemCategory, available);
        this.brightnessLumes = brightnessLumes;
        this.nativeResolution = nativeResolution;
    }

    //Mutators and Accessors
    public int getBrightnessLumes() {
        return brightnessLumes;
    }

    public void setBrightnessLumes(int brightnessLumes) {
        this.brightnessLumes = brightnessLumes;
    }

    public String getNativeResolution() {
        return nativeResolution;
    }

    public void setNativeResolution(String nativeResolution) {
        this.nativeResolution = nativeResolution;
    }
}
