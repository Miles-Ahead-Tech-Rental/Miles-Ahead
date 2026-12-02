package Backend.Entity;

public class FeeBreakdown extends FeeDetails {
    private static final long serialVersionUID = 1L;
    public FeeBreakdown(double baseCost,double latePenalty,double repairCharge){super(baseCost,latePenalty,repairCharge);}
}
