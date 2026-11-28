package Backend.Managers;

import Backend.Entity.Item;
import Backend.Entity.Reservation;
import Backend.Enumeration.ReservationStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationManager {
    private final List<Reservation> reservations;

    public ReservationManager() {
        this.reservations = new ArrayList<>();
    }

    public Reservation createReservation(String reservationId, String userId, Item item,
                                         LocalDate startDate, LocalDate endDate) throws RentalException {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            throw new RentalException("Reservation ID cannot be empty.");
        }
        if (userId == null || userId.trim().isEmpty()) {
            throw new RentalException("User ID cannot be empty.");
        }
        if (item == null) {
            throw new RentalException("Selected item cannot be null.");
        }
        if (!item.isAvailable()) {
            throw new RentalException("Item " + item.getName() + " is currently unavailable.");
        }
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new RentalException("Invalid dates: end date cannot be before start date.");
        }
        if (findReservationById(reservationId) != null) {
            throw new RentalException("Reservation ID " + reservationId + " already exists.");
        }
        if (!isItemAvailableForDates(item.getItemId(), startDate, endDate)) {
            throw new RentalException("Item is already reserved during those dates.");
        }

        Reservation newReservation = new Reservation(
                reservationId.trim(),
                userId.trim(),
                item.getItemId(),
                startDate,
                endDate,
                ReservationStatus.RESERVED
        );
        reservations.add(newReservation);
        item.setAvailable(false);
        return newReservation;
    }

    public void cancelReservation(String reservationId, Item item) throws RentalException {
        Reservation target = findReservationById(reservationId);
        if (target == null) {
            throw new RentalException("Reservation ID " + reservationId + " not found.");
        }
        if (target.getStatus() == ReservationStatus.COMPLETED) {
            throw new RentalException("Cannot cancel a completed reservation.");
        }

        target.setStatus(ReservationStatus.NONE);
        reservations.remove(target);
        if (item != null) {
            item.setAvailable(true);
        }
    }

    public void updateReservationStatus(String reservationId, ReservationStatus newStatus) throws RentalException {
        Reservation target = findReservationById(reservationId);
        if (target == null) {
            throw new RentalException("Reservation ID " + reservationId + " not found.");
        }
        if (newStatus == null) {
            throw new RentalException("Reservation status cannot be null.");
        }
        target.setStatus(newStatus);
    }

    public Reservation findReservationById(String reservationId) {
        if (reservationId == null) {
            return null;
        }
        for (Reservation r : reservations) {
            if (r.getReservationId().equalsIgnoreCase(reservationId.trim())) {
                return r;
            }
        }
        return null;
    }

    public List<Reservation> getReservationsByUser(String userId) {
        List<Reservation> userReservations = new ArrayList<>();
        if (userId == null) {
            return userReservations;
        }
        for (Reservation r : reservations) {
            if (r.getUserId().equalsIgnoreCase(userId.trim())) {
                userReservations.add(r);
            }
        }
        return userReservations;
    }

    public boolean isItemAvailableForDates(String itemId, LocalDate startDate, LocalDate endDate) {
        for (Reservation r : reservations) {
            if (r.getItemId().equalsIgnoreCase(itemId.trim())
                    && (r.getStatus() == ReservationStatus.RESERVED || r.getStatus() == ReservationStatus.ACTIVE)) {
                boolean overlaps = !endDate.isBefore(r.getStartDate()) && !startDate.isAfter(r.getEndDate());
                if (overlaps) {
                    return false;
                }
            }
        }
        return true;
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations);
    }
}
