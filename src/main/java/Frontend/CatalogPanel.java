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

public class CatalogPanel extends JPanel {
    private final MainGUI gui;
    public CatalogPanel(MainGUI gui){this.gui=gui;inventory=gui.inventoryManager;}
    private final InventoryManager inventory;
    public void searchCatalog(){refreshCatalog();}
    public void openReservation(Item item){gui.reserveDialog(item);}
    public JPanel inventoryTab(){
        JPanel p=gui.page(gui.staff()?"Manage inventory":"Explore equipment",gui.staff()?"Search, add and maintain the equipment catalog.":"Find the right gear and reserve it for your dates.");
        JPanel center=gui.panel(new BorderLayout(0,10),gui.BG);JPanel filters=gui.toolbar();gui.keyword=gui.field("");gui.keyword.setColumns(13);gui.minRate=gui.field("0");gui.minRate.setColumns(5);gui.maxRate=gui.field("9999");gui.maxRate.setColumns(5);gui.categoryFilter=new JComboBox<>(new String[]{"All categories","LAPTOP","CAMERA","PROJECTOR","AUDIOGEAR"});
        filters.add(gui.label("Search",13,gui.INK,true));filters.add(gui.keyword);filters.add(gui.categoryFilter);filters.add(gui.label("$/day",13,gui.INK,true));filters.add(gui.minRate);filters.add(gui.label("to",13,gui.MUTED,false));filters.add(gui.maxRate);filters.add(gui.button("Search",true,this::refreshCatalog));filters.add(gui.button("Reset",false,()->{gui.keyword.setText("");gui.minRate.setText("0");gui.maxRate.setText("9999");gui.categoryFilter.setSelectedIndex(0);refreshCatalog();}));gui.keyword.addActionListener(e->gui.run(this::refreshCatalog));center.add(filters,BorderLayout.NORTH);
        gui.catalogTable=gui.table("Item ID","Equipment","Brand","Category","Daily rate","Condition","Status");center.add(gui.scroll(gui.catalogTable));p.add(center);
        JPanel actions=gui.toolbar();actions.add(gui.button("View details",false,()->{Item i=gui.selectedItem();gui.info(i.getName(),i.getDescription()+"\n\n"+gui.money(i.getDailyRate())+" per day\nCondition: "+i.getItemCondition());}));actions.add(gui.button("Reserve selected",true,()->openReservation(gui.selectedItem())));
        if(gui.staff()){actions.add(gui.button("Add equipment",false,gui::addEquipment));actions.add(gui.button("Update condition / availability",false,gui::updateEquipment));}p.add(actions,BorderLayout.SOUTH);removeAll();setLayout(new BorderLayout());add(p);return this;
    }
    public void refreshCatalog(){double min=Double.parseDouble(gui.minRate.getText().trim()),max=Double.parseDouble(gui.maxRate.getText().trim());if(!Double.isFinite(min)||!Double.isFinite(max)||min<0||max<min)throw new IllegalArgumentException("Enter a valid price range.");DefaultTableModel m=gui.model(gui.catalogTable);m.setRowCount(0);for(Item i:inventory.searchCatalog(gui.keyword.getText().trim(),min,max,gui.categoryFilter.getSelectedIndex()==0?null:ItemCategory.valueOf((String)gui.categoryFilter.getSelectedItem()))){if(gui.categoryFilter.getSelectedIndex()!=0&&!i.getItemCategory().name().equals(gui.categoryFilter.getSelectedItem()))continue;m.addRow(new Object[]{i.getItemId(),i.getName(),i.getBrand(),i.getItemCategory(),gui.money(i.getDailyRate()),i.getItemCondition(),i.getItemStatus()==ItemStatus.RENTED?"Checked out":i.isAvailable()?"Available":"Unavailable"});}}
}
