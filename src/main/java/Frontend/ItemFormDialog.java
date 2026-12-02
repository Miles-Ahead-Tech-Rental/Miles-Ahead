package Frontend;

import Backend.Entity.*;
import Backend.Enumeration.*;
import Backend.Managers.*;
import Backend.SubClasses.Item.*;
import Backend.SubClasses.User.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

public class ItemFormDialog {
    private final MainGUI gui; private final InventoryManager inventory;
    public ItemFormDialog(MainGUI gui, InventoryManager inventory){this.gui=gui;this.inventory=inventory;}
    public Item collectItemDetails() {
        gui.requireStaff(); JPanel f=gui.form();
        JTextField id=gui.field(""),name=gui.field(""),brand=gui.field(""),desc=gui.field(""),rate=gui.field("25.00");
        JComboBox<ItemCategory> cat=new JComboBox<>(ItemCategory.values()); JComboBox<ItemCondition> cond=new JComboBox<>(ItemCondition.values());
        gui.row(f,"Item ID",id);gui.row(f,"Equipment name",name);gui.row(f,"Brand",brand);gui.row(f,"Description",desc);gui.row(f,"Daily rate ($)",rate);gui.row(f,"Category",cat);gui.row(f,"Condition",cond);
        if(!gui.confirm("Add equipment",f))return null;
        double cost=Double.parseDouble(rate.getText());if(!Double.isFinite(cost)||cost<=0)throw new IllegalArgumentException("Daily rate must be positive.");
        String a=gui.required(id,"ID"),b=gui.required(name,"Name"),c=gui.required(brand,"Brand"),d=gui.required(desc,"Description");
        ItemCondition condition=(ItemCondition)cond.getSelectedItem(); ItemCategory category=(ItemCategory)cat.getSelectedItem();boolean available=condition!=ItemCondition.DAMAGED;
        JPanel details=gui.form(); JTextField x=gui.field(""),y=gui.field(""),z=gui.field(""),w=gui.field(""); JCheckBox wireless=new JCheckBox("Wireless");
        switch(category){case LAPTOP -> {gui.row(details,"Processor",x);gui.row(details,"RAM (GB)",y);gui.row(details,"Storage (GB)",z);gui.row(details,"Screen (inches)",w);} case CAMERA -> {gui.row(details,"Resolution (MP)",x);gui.row(details,"Lens type",y);} case PROJECTOR -> {gui.row(details,"Brightness (lumens)",x);gui.row(details,"Native resolution",y);} case AUDIOGEAR -> {gui.row(details,"Equipment type",x);gui.row(details,"Wireless",wireless);}}
        if(!gui.confirm("Equipment specifications",details))return null;
        return switch(category){case LAPTOP -> new Laptop(a,b,c,d,cost,condition,ItemStatus.AVAILABLE,category,available,gui.required(x,"Processor"),positiveInt(y),positiveInt(z),positive(w));case CAMERA -> new Camera(a,b,c,d,cost,condition,ItemStatus.AVAILABLE,category,available,positive(x),gui.required(y,"Lens"));case PROJECTOR -> new Projector(a,b,c,d,cost,condition,ItemStatus.AVAILABLE,category,available,positiveInt(x),gui.required(y,"Resolution"));case AUDIOGEAR -> new AudioGear(a,b,c,d,cost,condition,ItemStatus.AVAILABLE,category,available,gui.required(x,"Equipment type"),wireless.isSelected());};
    }
    private double positive(JTextField f){double v=Double.parseDouble(f.getText());if(!Double.isFinite(v)||v<=0)throw new IllegalArgumentException("Specification must be positive.");return v;}
    private int positiveInt(JTextField f){int v=Integer.parseInt(f.getText());if(v<=0)throw new IllegalArgumentException("Specification must be positive.");return v;}
    public void addItem(){Item i=collectItemDetails();if(i!=null){inventory.addItem(i);gui.refreshAll();gui.notice("Equipment added.");}}
}
