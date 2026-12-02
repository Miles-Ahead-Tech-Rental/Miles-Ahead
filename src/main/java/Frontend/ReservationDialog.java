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

public class ReservationDialog {
    private final MainGUI gui;
    public ReservationDialog(MainGUI gui){this.gui=gui;reservations=gui.reservationManager;}
    private final ReservationManager reservations; private Item selectedItem;
    private LocalDate startDate,endDate; private Customer customer;
    public double showEstimatedCost(){return gui.fees.estimateCost(selectedItem,startDate,endDate);}
    public void confirmReservation(){reservations.reserve(customer,selectedItem,startDate,endDate);}
    public void reserveDialog(Item initial){
        JPanel f=gui.form();JComboBox<String> items=new JComboBox<>();for(Item i:gui.inventoryManager.getItems())items.addItem(i.getItemId()+" | "+i.getName());if(initial!=null)for(int n=0;n<gui.inventoryManager.getItems().size();n++)if(gui.inventoryManager.getItems().get(n)==initial)items.setSelectedIndex(n);
        List<Customer> customers=new ArrayList<>();JComboBox<String> people=new JComboBox<>();if(gui.staff()){for(User u:gui.userManager.getUsers())if(u instanceof Customer c){customers.add(c);people.addItem(c.getUserId()+" | "+gui.person(c));}gui.row(f,"Customer",people);}gui.row(f,"Equipment",items);JTextField start=gui.field(LocalDate.now().toString()),end=gui.field(LocalDate.now().plusDays(2).toString());gui.row(f,"Start (YYYY-MM-DD)",start);gui.row(f,"End (YYYY-MM-DD)",end);
        JLabel estimate=gui.label("Check dates for a quote",13,gui.TEAL,true);gui.row(f,"Estimate",estimate);Runnable quote=()->{Item i=gui.inventoryManager.getItems().get(items.getSelectedIndex());LocalDate s=LocalDate.parse(start.getText().trim()),e=LocalDate.parse(end.getText().trim());if(s.isBefore(LocalDate.now()))throw new IllegalArgumentException("Start date cannot be in the past.");selectedItem=i;startDate=s;endDate=e;estimate.setText(gui.money(showEstimatedCost())+(reservations.isAvailable(i,s,e)?" / Available":" / Unavailable"));};f.add(gui.button("Check availability & cost",false,quote));f.add(new JLabel());if(!gui.confirm("Create reservation",f))return;
        Customer c=gui.staff()?(people.getSelectedIndex()<0?null:customers.get(people.getSelectedIndex())):(Customer)gui.currentUser;Item i=gui.inventoryManager.getItems().get(items.getSelectedIndex());LocalDate s=LocalDate.parse(start.getText().trim()),e=LocalDate.parse(end.getText().trim());if(!gui.confirm("Confirm booking", "Reserve "+i.getName()+" for "+gui.money(gui.fees.estimateCost(i,s,e))+"?"))return;customer=c;selectedItem=i;startDate=s;endDate=e;confirmReservation();gui.refreshAll();gui.tabs.setSelectedIndex(1);gui.notice("Reservation created successfully.");
    }
}
