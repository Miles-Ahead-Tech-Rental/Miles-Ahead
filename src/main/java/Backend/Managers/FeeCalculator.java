package Backend.Managers;

import Backend.Entity.*;
import Backend.Enumeration.ItemCondition;
import Backend.Exceptions.RentalException;
import java.time.*;
import java.time.temporal.ChronoUnit;

public class FeeCalculator
{
    private double lateFeePerDay;
    private double repairFee;

    public FeeCalculator()
    {
        this(10.0, 50.0);
    }

    public FeeCalculator(double lateFeePerDay, double repairFee)
    {
        if (!Double.isFinite(lateFeePerDay) || !Double.isFinite(repairFee) || lateFeePerDay < 0 || repairFee < 0)
        {
            try {
                throw new RentalException("Fees must be nonnegative.");
            } catch (RentalException e) {
                throw new RuntimeException(e);
            }
        }

        this.lateFeePerDay = lateFeePerDay;
        this.repairFee = repairFee;
    }

    public double estimateCost(Item item, LocalDate start, LocalDate end)
    {
        if (item == null || start == null || end == null || end.isBefore(start))
        {
            try {
                throw new RentalException("Invalid rental dates.");
            } catch (RentalException e) {
                throw new RuntimeException(e);
            }
        }

        long days = ChronoUnit.DAYS.between(start, end) + 1;

        return round(item.getDailyRate() * days);
    }

    public FeeBreakdown calculateFinalFees(Rental rental, ItemCondition condition)
    {
        if (rental == null || rental.getReturnTime() == null || condition == null)
        {
            try {
                throw new RentalException("Return information is incomplete.");
            } catch (RentalException e) {
                throw new RuntimeException(e);
            }
        }

        double late = 0;

        if (rental.getReturnTime().isAfter(rental.getDueDate()))
        {
            Duration overdue = Duration.between(rental.getDueDate(), rental.getReturnTime());
            long days = overdue.toDays();

            if (overdue.compareTo(Duration.ofDays(days)) > 0)
            {
                days++;
            }

            late = days * lateFeePerDay;
        }

        double repair = condition == ItemCondition.DAMAGED ? repairFee : 0;

        return new FeeBreakdown(rental.getReservation().getEstimatedCost(), round(late), round(repair));
    }

    private double round(double amount)
    {
        return Math.round(amount * 100.0) / 100.0;
    }
}
