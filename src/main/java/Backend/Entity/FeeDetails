package Backend.Entity;

public class FeeDetails
{
    // Variables
    private double baseCost;
    private double latePenalty;
    private double repairCharge;

    public FeeDetails(double baseCost, double latePenalty, double repairCharge)
    {
        this.baseCost = baseCost;
        this.latePenalty = latePenalty;
        this.repairCharge = repairCharge;
    }

    public double getBaseCost()
    {
        return baseCost;
    }

    public double getLatePenalty()
    {
        return latePenalty;
    }

    public double getRepairCharge()
    {
        return repairCharge;
    }

    public double getTotal()
    {
        return calculateTotal();
    }

    public double calculateTotal()
    {
        return baseCost + latePenalty + repairCharge;
    }

    public String getItemizedSummary()
    {
        return String.format("Base cost: $%.2f%nLate penalty: $%.2f%nRepair charge: $%.2f%nTotal: $%.2f",
                baseCost, latePenalty, repairCharge, getTotal());
    }
}
