package Backend.Entity;

public class FeeDetails implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private double baseCost;
    private double latePenalty;
    private double repairCharge;
    private double total;

    public FeeDetails(double baseCost, double latePenalty, double repairCharge)
    {
        this.baseCost = baseCost;
        this.latePenalty = latePenalty;
        this.repairCharge = repairCharge;
        this.total = baseCost + latePenalty + repairCharge;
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
        return total;
    }

    public String getItemizedSummary()
    {
        return String.format("Base cost: $%.2f%nLate penalty: $%.2f%nRepair charge: $%.2f%nTotal: $%.2f",
                baseCost, latePenalty, repairCharge, getTotal());
    }
}
