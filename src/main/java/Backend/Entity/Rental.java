package Backend.Entity;

import java.time.LocalDateTime;

public class Rental {
    //Variables
    private final String rentalId;
    private final Reservation reservation;
    private final LocalDateTime checkoutTime;
    private LocalDateTime dueDate;
    private LocalDateTime returnTime;
    private FeeDetails feeDetails;

    //Constructor
    public Rental(String rentalId, Reservation reservation, LocalDateTime checkoutTime, LocalDateTime dueDate) {
        this.rentalId = rentalId;
        this.reservation = reservation;
        this.checkoutTime = checkoutTime;
        this.dueDate = dueDate;
    }

    //Getters & Setters
    public String getRentalId() {
        return rentalId;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public LocalDateTime getCheckoutTime() {
        return checkoutTime;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(LocalDateTime returnTime) {
        this.returnTime = returnTime;
    }

    public FeeDetails getFeeDetails() {
        return feeDetails;
    }

    public void setFeeDetails(FeeDetails feeDetails) {
        this.feeDetails = feeDetails;
    }

    //Methods
    public boolean isActive() {
        return returnTime == null;
    }

    public boolean isOverdue(LocalDateTime now) {
        return isActive() && now.isAfter(dueDate);
    }

    @Override
    public String toString() {
        return "Rental ID: " + rentalId
                + "\nItem: " + reservation.getItem().getName()
                + "\nChecked Out: " + checkoutTime
                + "\nDue: " + dueDate
                + "\nReturned: " + (returnTime == null ? "Not yet" : returnTime);
    }
}
