package Backend.Entity;

import Backend.Enumeration.ReservationStatus;
import Backend.SubClasses.User.Customer;

import java.time.LocalDate;

public class Reservation implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    public void setStatus(ReservationStatus status) { setReservationStatus(status); }

    private String reservationId;
    private Customer customer;
    private Item item;
    private LocalDate startDate;
    private LocalDate endDate;
    private double estimatedCost;
    private ReservationStatus reservationStatus;

    public Reservation(String reservationId, Customer customer, Item item, LocalDate startDate, LocalDate endDate, ReservationStatus reservationStatus) {
        this.reservationId = reservationId;
        this.customer = customer;
        this.item = item;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reservationStatus = reservationStatus;
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public double getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(double estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public ReservationStatus getReservationStatus() {
        return reservationStatus;
    }

    public void setReservationStatus(ReservationStatus reservationStatus) {
        this.reservationStatus = reservationStatus;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "reservationId='" + reservationId + '\'' +
                ", customer=" + customer +
                ", item=" + item +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", estimatedCost=" + estimatedCost +
                ", reservationStatus=" + reservationStatus +
                '}';
    }
}
