package Backend.Managers;

import Backend.Entity.Item;
import Backend.Entity.Reservation;
import Backend.Enumeration.ReservationStatus;
import Backend.SubClasses.User.Customer;

import java.time.LocalDate;
import java.util.List;

public class ReservationManager {
    private List<Reservation> reservations;

    //Methods
    public void reserve(Customer customer, Item item, LocalDate startDate, LocalDate endDate, ReservationStatus reservationStatus) {
        String resId = String.valueOf(reservations.size() + 1);
        Reservation newReservation = new Reservation(resId, customer, item, startDate, endDate, reservationStatus);
        reservations.add(newReservation);
    }

    public boolean isAvailable(Item item, LocalDate startDate, LocalDate endDate) {
        for (Reservation reservation: reservations) {
            if (reservation.getItem() == item && reservation.getStartDate() != startDate && reservation.getEndDate() != endDate) {
                return true;
            }
        }
        return false;
    }

    public Reservation findReservation(String id) {
        for (Reservation reservation: reservations) {
            if (reservation.getReservationId() == id) {
                return reservation;
            }
        }
        return null;
    }

    public void updateStatus(String id, ReservationStatus reservationStatus) {
        for (Reservation reservation: reservations) {
            if (reservation.getReservationId() == id) {
                reservation.setReservationStatus(reservationStatus);
            }
        }
    }




}
