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

public class DashboardPanel extends JPanel {
    private final MainGUI gui;
    public DashboardPanel(MainGUI gui){this.gui=gui;rentalManager=gui.rentalManager;}
    private final RentalManager rentalManager;
    public void showActiveRentals(String userId){populateHistory(userId,true);}
    public void showHistory(String userId){populateHistory(userId,false);}
    private void populateHistory(String userId,boolean active){
        if(gui.currentUser==null || (!gui.staff()&&!gui.currentUser.getUserId().equals(userId)))throw new IllegalStateException("Access denied.");
        DefaultTableModel m=gui.model(gui.rentalTable);m.setRowCount(0);for(Rental r:rentalManager.getHistory(userId))if(!active||r.isActive())appendRental(m,r);
    }
    private void appendRental(DefaultTableModel m,Rental r){m.addRow(new Object[]{r.getRentalId(),gui.person(r.getReservation().getCustomer()),r.getReservation().getItem().getName(),r.getCheckoutTime().toLocalDate(),r.getDueDate().toLocalDate(),!r.isActive()?"Returned":LocalDateTime.now().isAfter(r.getDueDate())?"Overdue":"Active",gui.money(r.isActive()?r.getReservation().getEstimatedCost():r.getFeeBreakdown().getTotal())});}
    public JPanel reservationsTab(){JPanel p=gui.page(gui.staff()?"Reservation management":"My reservations",gui.staff()?"View bookings, create reservations and process pickups.":"Track your bookings or cancel a reservation before pickup.");gui.reservationTable=gui.table("Booking ID","Customer","Equipment","Start date","End date","Estimate","Status");p.add(gui.scroll(gui.reservationTable));JPanel a=gui.toolbar();a.add(gui.button("New reservation",true,()->gui.reserveDialog(null)));a.add(gui.button("Cancel reservation",false,this::cancelReservation));if(gui.staff())a.add(gui.button("Check out equipment",true,gui::checkout));p.add(a,BorderLayout.SOUTH);return p;}
    public JPanel rentalsTab(){JPanel p=gui.page(gui.staff()?"Rental operations":"My rentals & returns",gui.staff()?"Process returns, review fees and manage rental extensions.":"View due dates, rental history and extend eligible rentals. Staff process physical returns.");gui.rentalTable=gui.table("Rental ID","Customer","Equipment","Checked out","Due date","Status","Cost / total");p.add(gui.scroll(gui.rentalTable));JPanel a=gui.toolbar();a.add(gui.button("View rental details",false,this::rentalDetails));a.add(gui.button("Extend rental",true,this::extendRental));if(gui.staff())a.add(gui.button("Process return",true,gui::returnRental));p.add(a,BorderLayout.SOUTH);JPanel target=gui.staff()?gui.staffPanel:this;target.removeAll();target.setLayout(new BorderLayout());target.add(p);return target;}
    public void refreshReservations(){DefaultTableModel m=gui.model(gui.reservationTable);m.setRowCount(0);for(Reservation r:gui.reservationManager.getReservations())if(gui.owns(r))m.addRow(new Object[]{r.getReservationId(),gui.person(r.getCustomer()),r.getItem().getName(),r.getStartDate(),r.getEndDate(),gui.money(r.getEstimatedCost()),r.getReservationStatus()==ReservationStatus.NONE?"CANCELLED":r.getReservationStatus()});}
    public void refreshRentals(){if(!gui.staff()){showHistory(gui.currentUser.getUserId());return;}DefaultTableModel m=gui.model(gui.rentalTable);m.setRowCount(0);for(Rental r:rentalManager.getRentals())appendRental(m,r);}
    public void rentalDetails(){Rental r=gui.selectedRental();gui.info(r.getRentalId(),r.getReservation().getItem().getName()+"\nCheckout: "+r.getCheckoutTime().toLocalDate()+"\nDue: "+r.getDueDate().toLocalDate()+"\n"+(r.isActive()?"Estimated cost: "+gui.money(r.getReservation().getEstimatedCost()):"Returned: "+r.getReturnTime().toLocalDate()+"\n"+r.getFeeBreakdown().getItemizedSummary()));}
    public void extendRental(){Rental r=gui.selectedRental();if(!r.isActive())throw new IllegalArgumentException("Rental has already been returned.");String input=JOptionPane.showInputDialog(gui,"New due date (YYYY-MM-DD)",r.getDueDate().toLocalDate().plusDays(1));if(input==null)return;LocalDate end=LocalDate.parse(input.trim());Reservation res=r.getReservation();if(!end.isAfter(res.getEndDate()))throw new IllegalArgumentException("New due date must be later.");if(gui.reservationManager.hasConflict(res.getItem(),res.getEndDate().plusDays(1),end,res))throw new IllegalArgumentException("Another reservation conflicts with the extension.");if(!gui.confirm("Confirm extension","New estimated total: "+gui.money(gui.fees.estimateCost(res.getItem(),res.getStartDate(),end))))return;try{gui.rentalManager.extendRental(r.getRentalId(),end,LocalDateTime.now());gui.refreshAll();gui.notice("Rental extended to "+end+".");}catch(Exception e){throw new IllegalArgumentException(e.getMessage());}}
    public void cancelReservation(){Reservation r=gui.selectedReservation();if(gui.confirm("Cancel reservation","Cancel booking #"+r.getReservationId()+"?")){gui.reservationManager.updateStatus(r.getReservationId(),ReservationStatus.NONE);gui.refreshAll();gui.notice("Reservation cancelled.");}}
}
