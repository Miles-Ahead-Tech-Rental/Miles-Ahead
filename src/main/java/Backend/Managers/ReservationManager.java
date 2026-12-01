package Backend.Managers;

import Backend.Entity.Item;
import Backend.Entity.Reservation;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;
import Backend.Enumeration.ReservationStatus;
import Backend.SubClasses.User.Customer;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationManager {
    private final List<Reservation> reservations = new ArrayList<>();
    private final FeeCalculator feeCalculator = new FeeCalculator();

    //Methods

    // Creates a reservation, or throws IllegalArgumentException explaining why it cannot be made
    public Reservation reserve(Customer customer, Item item, LocalDate startDate, LocalDate endDate, ReservationStatus reservationStatus) {
        if (customer == null || item == null || startDate == null || endDate == null || reservationStatus == null) {
            throw new IllegalArgumentException("Reservation information is incomplete.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Start date cannot be in the past.");
        }
        if (item.getItemCondition() == ItemCondition.DAMAGED) {
            throw new IllegalArgumentException("Item is damaged and cannot be reserved.");
        }
        // A rented item can still be reserved for other dates
        if (!item.isAvailable() && item.getItemStatus() != ItemStatus.RENTED) {
            throw new IllegalArgumentException("Item is marked unavailable.");
        }
        if (!isAvailable(item, startDate, endDate)) {
            throw new IllegalArgumentException("Item is already booked for some of those dates.");
        }

        String resId = String.valueOf(reservations.size() + 1);
        Reservation newReservation = new Reservation(resId, customer, item, startDate, endDate, reservationStatus);
        newReservation.setEstimatedCost(feeCalculator.estimateCost(item, startDate, endDate));
        reservations.add(newReservation);
        return newReservation;
    }

    // True if no open reservation for the item overlaps the date range (both ends included)
    public boolean isAvailable(Item item, LocalDate startDate, LocalDate endDate) {
        return isAvailable(item, startDate, endDate, null);
    }

    // Same check, skipping one reservation (used when extending that reservation)
    public boolean isAvailable(Item item, LocalDate startDate, LocalDate endDate, Reservation ignored) {
        if (item == null || startDate == null || endDate == null || endDate.isBefore(startDate)) {
            return false;
        }
        for (Reservation reservation: reservations) {
            boolean open = reservation.getReservationStatus() == ReservationStatus.RESERVED
                    || reservation.getReservationStatus() == ReservationStatus.ACTIVE;
            if (reservation != ignored && open
                    && reservation.getItem().getItemId().equalsIgnoreCase(item.getItemId())
                    && !startDate.isAfter(reservation.getEndDate())
                    && !endDate.isBefore(reservation.getStartDate())) {
                return false;
            }
        }
        return true;
    }

    public Reservation findReservation(String id) {
        if (id == null) {
            return null;
        }
        for (Reservation reservation: reservations) {
            if (reservation.getReservationId().equals(id.trim())) {
                return reservation;
            }
        }
        return null;
    }

    public List<Reservation> getReservations() {
        return List.copyOf(reservations);
    }

    public boolean updateStatus(String id, ReservationStatus reservationStatus) {
        Reservation reservation = findReservation(id);
        if (reservation == null || reservationStatus == null) {
            return false;
        }
        reservation.setReservationStatus(reservationStatus);
        return true;
    }

    // Cancels a reservation that has not been checked out. A cancelled reservation has status NONE.
    public boolean cancel(String id) {
        Reservation reservation = findReservation(id);
        if (reservation == null || reservation.getReservationStatus() != ReservationStatus.RESERVED) {
            return false;
        }
        reservation.setReservationStatus(ReservationStatus.NONE);
        return true;
    }
}
