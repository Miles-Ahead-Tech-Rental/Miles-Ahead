package Backend.Managers;

import Backend.Entity.*;
import Backend.Enumeration.*;
import Backend.SubClasses.User.Customer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationManager {
    private final List<Reservation> reservations = new ArrayList<>();

    public Reservation reserve(Customer customer, Item item, LocalDate startDate, LocalDate endDate, ReservationStatus status) {
        if (customer == null || startDate == null || startDate.isBefore(LocalDate.now()) || status != ReservationStatus.RESERVED)
            throw new IllegalArgumentException("Choose a customer and valid future or current dates.");
        if (!isAvailable(item, startDate, endDate)) throw new IllegalArgumentException("Equipment is unavailable for those dates.");
        Reservation r = new Reservation(String.valueOf(reservations.size() + 1), customer, item, startDate, endDate, status);
        r.setEstimatedCost(new FeeCalculator().estimateCost(item, startDate, endDate));
        reservations.add(r);
        return r;
    }

    public Reservation reserve(Customer customer, Item item, LocalDate start, LocalDate end) { return reserve(customer,item,start,end,ReservationStatus.RESERVED); }
    void restore(List<Reservation> values) { reservations.clear(); reservations.addAll(values); }
    public boolean isAvailable(Item item, LocalDate start, LocalDate end) {
        return item != null && start != null && end != null && !end.isBefore(start)
                && item.getItemCondition() != ItemCondition.DAMAGED
                && (item.isAvailable() || item.getItemStatus() == ItemStatus.RENTED)
                && !hasConflict(item, start, end, null);
    }

    public boolean hasConflict(Item item, LocalDate start, LocalDate end, Reservation excluded) {
        for (Reservation r : reservations) {
            if (r != excluded && r.getItem().getItemId().equalsIgnoreCase(item.getItemId())
                    && (r.getReservationStatus() == ReservationStatus.RESERVED || r.getReservationStatus() == ReservationStatus.ACTIVE)
                    && !end.isBefore(r.getStartDate()) && !start.isAfter(r.getEndDate())) return true;
        }
        return false;
    }

    public Reservation findReservation(String id) {
        for (Reservation r : reservations) if (r.getReservationId().equals(id)) return r;
        return null;
    }

    public List<Reservation> getReservations() { return List.copyOf(reservations); }

    public void updateStatus(String id, ReservationStatus status) {
        Reservation r = findReservation(id);
        if (r == null) throw new IllegalArgumentException("Reservation not found.");
        if (r.getReservationStatus() != ReservationStatus.RESERVED || status != ReservationStatus.NONE)
            throw new IllegalArgumentException("Only pending reservations can be cancelled. Use checkout or return for rental status.");
        r.setReservationStatus(status);
    }
}
