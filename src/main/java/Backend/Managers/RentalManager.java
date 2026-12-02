package Backend.Managers;

import Backend.Entity.FeeBreakdown;
import Backend.Entity.Item;
import Backend.Entity.Rental;
import Backend.Entity.Reservation;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;
import Backend.Enumeration.ReservationStatus;
import Backend.Exceptions.RentalException;
import Backend.SubClasses.User.Customer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class RentalManager {
    private final List<Rental> rentals = new ArrayList<>();
    private final FeeCalculator feeCalculator;
    private ReservationManager reservations;
    public void setReservationManager(ReservationManager manager) { reservations = manager; }
    void restore(List<Rental> values) { rentals.clear(); rentals.addAll(values); }
    public Rental checkout(String reservationId) throws RentalException { return checkOut(reservations.findReservation(reservationId), LocalDateTime.now()); }
    public FeeBreakdown processReturn(String rentalId, ItemCondition condition) throws RentalException { return returnItem(rentalId,condition,LocalDateTime.now()); }
    public List<Rental> getHistory(String userId) { return rentals.stream().filter(r -> r.getReservation().getCustomer().getUserId().equals(userId)).toList(); }

    public RentalManager() throws RentalException {
        this(new FeeCalculator());
    }

    public RentalManager(FeeCalculator feeCalculator) throws RentalException {
        if (feeCalculator == null) {
            throw new RentalException("A fee calculator is required.");
        }
        this.feeCalculator = feeCalculator;
    }


    public Rental checkOut(Reservation reservation, LocalDateTime checkoutTime) throws RentalException {
        if (reservation == null || checkoutTime == null) {
            throw new RentalException("Checkout information is incomplete.");
        }
        if (reservation.getReservationStatus() != ReservationStatus.RESERVED) {
            throw new RentalException("Only a reserved reservation can be checked out.");
        }

        Item item = reservation.getItem();
        LocalDate startDate = reservation.getStartDate();
        LocalDate endDate = reservation.getEndDate();
        if (reservation.getCustomer() == null || item == null || startDate == null || endDate == null) {
            throw new RentalException("Reservation is incomplete.");
        }

        LocalDate checkoutDate = checkoutTime.toLocalDate();
        if (checkoutDate.isBefore(startDate) || checkoutDate.isAfter(endDate)) {
            throw new RentalException("Checkout must be within the reserved dates.");
        }
        if (!item.isAvailable() || item.getItemStatus() != ItemStatus.AVAILABLE
                || item.getItemCondition() == ItemCondition.DAMAGED) {
            throw new RentalException("Item is not available for rent.");
        }

        reservation.setEstimatedCost(feeCalculator.estimateCost(item, startDate, endDate));

        String rentalId = String.format("RNT-%03d", rentals.size() + 1);
        // The item is due by the end of the last reserved day
        Rental rental = new Rental(rentalId, reservation, checkoutTime, endDate.atTime(LocalTime.MAX));

        reservation.setReservationStatus(ReservationStatus.ACTIVE);
        item.setItemStatus(ItemStatus.RENTED);
        item.setAvailable(false);
        rentals.add(rental);
        return rental;
    }

    public FeeBreakdown returnItem(String rentalId, ItemCondition condition, LocalDateTime returnTime)
            throws RentalException {
        Rental rental = getActiveRental(rentalId);
        if (condition == null || returnTime == null) {
            throw new RentalException("Return information is incomplete.");
        }
        if (returnTime.isBefore(rental.getCheckoutTime())) {
            throw new RentalException("Return time cannot be before checkout time.");
        }

        rental.markReturned(returnTime, condition);
        FeeBreakdown fees = feeCalculator.calculateFinalFees(rental, condition);
        rental.setFeeBreakdown(fees);

        Reservation reservation = rental.getReservation();
        reservation.setReservationStatus(ReservationStatus.COMPLETED);

        Item item = reservation.getItem();
        item.setItemCondition(condition);
        item.setItemStatus(ItemStatus.AVAILABLE);

        item.setAvailable(condition != ItemCondition.DAMAGED);
        return fees;
    }


    public Rental extendRental(String rentalId, LocalDate newEndDate, LocalDateTime requestTime)
            throws RentalException {
        Rental rental = getActiveRental(rentalId);
        if (newEndDate == null || requestTime == null) {
            throw new RentalException("Extension information is incomplete.");
        }
        if (isOverdue(rental, requestTime)) {
            throw new RentalException("An overdue rental cannot be extended.");
        }

        Reservation reservation = rental.getReservation();
        if (!newEndDate.isAfter(reservation.getEndDate())) {
            throw new RentalException("New end date must be after the current end date.");
        }

        double newCost = feeCalculator.estimateCost(reservation.getItem(), reservation.getStartDate(), newEndDate);
        reservation.setEndDate(newEndDate);
        reservation.setEstimatedCost(newCost);

        Rental extended = new Rental(rental.getRentalId(), reservation, rental.getCheckoutTime(),
                newEndDate.atTime(LocalTime.MAX));
        rentals.set(rentals.indexOf(rental), extended);
        return extended;
    }

    public Rental findRental(String rentalId) {
        if (rentalId == null) {
            return null;
        }
        for (Rental rental : rentals) {
            if (rental.getRentalId().equalsIgnoreCase(rentalId.trim())) {
                return rental;
            }
        }
        return null;
    }

    public List<Rental> getRentals() { return List.copyOf(rentals); }

    public List<Rental> getActiveRentals() {
        List<Rental> activeRentals = new ArrayList<>();
        for (Rental rental : rentals) {
            if (rental.isActive()) {
                activeRentals.add(rental);
            }
        }
        return activeRentals;
    }

    public List<Rental> getOverdueRentals(LocalDateTime now) throws RentalException {
        if (now == null) {
            throw new RentalException("A current time is required.");
        }
        List<Rental> overdueRentals = new ArrayList<>();
        for (Rental rental : rentals) {
            if (isOverdue(rental, now)) {
                overdueRentals.add(rental);
            }
        }
        return overdueRentals;
    }

    public List<Rental> getRentalHistory(Customer customer) {
        List<Rental> history = new ArrayList<>();
        if (customer == null) {
            return history;
        }
        for (Rental rental : rentals) {
            if (rental.getReservation().getCustomer().getUserId().equals(customer.getUserId())) {
                history.add(rental);
            }
        }
        return history;
    }

    private boolean isOverdue(Rental rental, LocalDateTime now) {
        return rental.isActive() && now.isAfter(rental.getDueDate());
    }

    private Rental getActiveRental(String rentalId) throws RentalException {
        Rental rental = findRental(rentalId);
        if (rental == null) {
            throw new RentalException("Rental not found.");
        }
        if (!rental.isActive()) {
            throw new RentalException("Rental has already been returned.");
        }
        return rental;
    }
}
