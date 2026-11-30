package Backend.SubClasses.Item;

import Backend.Entity.Item;
import Backend.Enumeration.ItemCategory;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;

public class Camera extends Item {
    //Variables
    private double resolutionMP;
    private String lensType;

    //Constructor
    public Camera(String itemId, String name, String brand, String description, double dailyRate, ItemCondition itemCondition, ItemStatus itemStatus, ItemCategory itemCategory, boolean available, double resolutionMP, String lensType) {
        super(itemId, name, brand, description, dailyRate, itemCondition, itemStatus, itemCategory, available);
        this.resolutionMP = resolutionMP;
        this.lensType = lensType;
    }

    //Mutators and Accessors
    public double getResolutionMP() {
        return resolutionMP;
    }

    public void setResolutionMP(double resolutionMP) {
        this.resolutionMP = resolutionMP;
    }

    public String getLensType() {
        return lensType;
    }

    public void setLensType(String lensType) {
        this.lensType = lensType;
    }
}
