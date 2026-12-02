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

public class StaffPanel extends JPanel {
    private final MainGUI gui;
    public StaffPanel(MainGUI gui){this.gui=gui;rentals=gui.rentalManager;inventory=gui.inventoryManager;}
    private final RentalManager rentals; private final InventoryManager inventory;
    public void checkout(String id){gui.requireStaff();try{Rental r=rentals.checkout(id);gui.refreshAll();gui.tabs.setSelectedIndex(2);gui.notice("Checked out successfully: "+r.getRentalId());}catch(Exception e){throw new IllegalArgumentException(e.getMessage());}}
    public void processReturn(String id,ItemCondition c){gui.requireStaff();try{FeeBreakdown fee=rentals.processReturn(id,c);gui.refreshAll();gui.notice("Return completed. Total: "+gui.money(fee.getTotal()));new FeeSummaryDialog(gui,fee).displayItemizedFees();}catch(Exception e){throw new IllegalArgumentException(e.getMessage());}}
    public void updateEquipment(){gui.requireStaff();Item i=gui.selectedItem();if(i.getItemStatus()==ItemStatus.RENTED)throw new IllegalArgumentException("Return the rental before changing equipment condition.");JPanel f=gui.form();JComboBox<ItemCondition> c=new JComboBox<>(ItemCondition.values());c.setSelectedItem(i.getItemCondition());JCheckBox available=new JCheckBox("Available for rent",i.isAvailable());gui.row(f,"Condition",c);gui.row(f,"Availability",available);if(!gui.confirm("Update "+i.getName(),f))return;inventory.updateCondition(i,(ItemCondition)c.getSelectedItem());i.setAvailable(available.isSelected()&&i.getItemCondition()!=ItemCondition.DAMAGED);gui.refreshAll();gui.notice("Equipment updated.");}
    public void checkout(){gui.requireStaff();checkout(gui.selectedReservation().getReservationId());}
    public void returnRental(){gui.requireStaff();Rental r=gui.selectedRental();if(!r.isActive())throw new IllegalArgumentException("Rental already returned.");JComboBox<ItemCondition> condition=new JComboBox<>(ItemCondition.values());condition.setSelectedItem(r.getReservation().getItem().getItemCondition());JPanel f=gui.form();gui.row(f,"Return condition",condition);if(!gui.confirm("Process return",f))return;processReturn(r.getRentalId(),(ItemCondition)condition.getSelectedItem());}
    public void listUsers(){gui.requireStaff();JTable t=gui.table("User ID","Name","Username","Email","Role");for(User u:gui.userManager.getUsers())gui.model(t).addRow(new Object[]{u.getUserId(),gui.person(u),u.getUsername(),u.getEmail(),u instanceof Staff?"Staff":"Customer"});JScrollPane s=gui.scroll(t);s.setPreferredSize(new Dimension(730,300));JOptionPane.showMessageDialog(gui,s,"Registered users",JOptionPane.PLAIN_MESSAGE);}
    public void addStaff(){gui.requireStaff();JPanel f=gui.form();JTextField first=gui.field(""),last=gui.field(""),email=gui.field(""),username=gui.field(""),employee=gui.field(""),phone=gui.field("");JPasswordField password=new JPasswordField(19);gui.row(f,"First name",first);gui.row(f,"Last name",last);gui.row(f,"Email",email);gui.row(f,"Username",username);gui.row(f,"Password",password);gui.row(f,"Employee ID",employee);gui.row(f,"Phone",phone);if(gui.confirm("Create staff account",f)){gui.createUser(first,last,email,username,password,employee,phone,true);gui.notice("Staff account created.");}}
}
