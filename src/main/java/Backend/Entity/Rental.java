package Backend.Entity;

import Backend.Enumeration.ItemCondition;
import Backend.Entity.Reservation;
import Backend.Entity.FeeDetails;
import java.time.LocalDateTime;

public class Rental implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private String rentalId;
    private Reservation reservation;
    private LocalDateTime checkoutTime;
    private LocalDateTime dueDate;
    private LocalDateTime returnTime;
    private ItemCondition conditionAtReturn;
    private FeeBreakdown feeBreakdown;

    public Rental(String rentalId, Reservation reservation, LocalDateTime checkoutTime, LocalDateTime dueDate) {
        this.rentalId = rentalId;
        this.reservation = reservation;
        this.checkoutTime = checkoutTime;
        this.dueDate = dueDate;
        this.returnTime = null; 
        this.conditionAtReturn = null;
        this.feeBreakdown = null;
}

public void markReturned(LocalDateTime t, ItemCondition c){
    this.returnTime = t;
    this.conditionAtReturn = c;
}

public boolean isActive(){
    return returnTime == null;
}
    public String getRentalId() { return rentalId; }
    public Reservation getReservation() { return reservation; }
    public LocalDateTime getCheckoutTime() { return checkoutTime; }
    public LocalDateTime getDueDate() { return dueDate; }
    public LocalDateTime getReturnTime() { return returnTime; }
    public ItemCondition getConditionAtReturn() { return conditionAtReturn; }
    
    public FeeBreakdown getFeeBreakdown() { return feeBreakdown; }
    public void setFeeBreakdown(FeeBreakdown feeBreakdown) { this.feeBreakdown = feeBreakdown; }
}
