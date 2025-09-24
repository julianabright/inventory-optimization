package inventory;

import ltd.LTDModel;
import ltd.LTDModelData;
import ltd.LTDModelFactory;
import policy.PolicyData;

/**
 * This is a (S) or base-stock policy, equivalent to an (s-1, 1) policy.
 *
 * @author brightj
 */
public class BaseStockItem extends Item {

    protected double s;
    /**
     * Incorporates the continuity correction (for discrete LTDs) into s, to
     * make the code easier to read.
     */
    protected double sLTD;

    public BaseStockItem(LTDModel ltd, int s) {
        this(ltd, new double[]{s - 1, 1, 1, 1, 0.0, s});
    }

    public BaseStockItem(LTDModel ltd, double[] parameters) {
        this(ltd, new PolicyData("S", parameters));
    }

    public BaseStockItem(LTDModel ltd, PolicyData policy) {
        super(ltd, policy);
        this.s = policy.orderUpToLevel;
        this.sLTD = this.s - ltd.getContinuityCorrection();
    }

    @Override
    public void setBaseStockLevel(double s) {
        if (s < 0) {
            throw new IllegalArgumentException("Base stock level must be nonnegative. You gave S=" + s + ".");
        }
        this.s = s;
        this.sLTD = this.s - ltd.getContinuityCorrection();
    }

    @Override
    public PolicyData getPolicy() {
        double[] parameters = {this.sLTD, 1, 0.0, this.s};
        return new PolicyData("S", parameters);
    }

    //<editor-fold defaultstate="collapsed" desc="QR policy implementation of CorePerformanceIfc methods">
    @Override
    public double getExpectedAmountBackordered() {
        return (ltd.firstOrderLossFunction(s));
    }

    @Override
    public double getExpectedInventoryOnHand() {
        double mltd = ltd.getMean(); // mean demand during lead time
        double b = getExpectedAmountBackordered(); // expected number of back orders
        double invL = this.s - mltd + b;
        return (invL);
    }

    @Override
    public double getExpectedReadyRate() {
        return ltd.cdf(this.sLTD);
    }

    @Override
    public double getExpectedOrderSize() {
        return 1.0;
    }

    @Override
    public double getExpectedSafetyStock() {
        return this.sLTD - ltd.getMean();
    }

    @Override
    public double getProbNoStockoutDuringLeadtime() {
        return ltd.cdf(this.sLTD);
    }
    //</editor-fold>

//    @Override
//    public double getExpectedTotalCost() {
//        double totalCost = getExpectedHoldingCost() + getExpectedBackorderCost();
//        return totalCost;
//    }
    @Override
    public double getBaseStockLevel() {
        return this.s;
    }

    @Override
    public void setPolicy(PolicyData policy) {
        this.s = policy.orderUpToLevel;
        this.sLTD = this.s - ltd.getContinuityCorrection();
    }

    public static void main(String[] args) {
        LTDModelData demand = new LTDModelData("POISSON", 3.6, 3.6, 0.5, 0);
        LTDModel process = LTDModelFactory.getInstance().ltdModel(demand);
        CostData cost = new CostData(0.15, 15, 1.75, 0.25);
        BaseStockItem cd = new BaseStockItem(process, 6);
        SKU cdSKU = new SKU(cd, cost);
        System.out.println("Cost: " + cdSKU.getExpectedTotalCost());

    }

    /**
     * A base stock policy is equivalent to an (r, q) policy with (r, Q) = (s-1,
     * 1).
     *
     * @return r = s - 1
     */
    @Override
    public double getReorderPoint() {
        return this.sLTD - 1;
    }

    /**
     * A base stock policy is equivalent to an (r, q) policy with (r, Q) = (s-1,
     * 1).
     *
     * @param r sets s=r+1
     */
    @Override
    public void setReorderPoint(double r) {
        this.setBaseStockLevel(r + 1);
    }

    /**
     * A base stock policy is equivalent to an (r, q) policy with (r, Q) = (s-1,
     * 1).
     *
     * @return q = 1;
     */
    @Override
    public double getReorderQuantity() {
        return 1;
    }

    /**
     * A base stock policy is equivalent to an (r, q) policy with (r, Q) = (s-1,
     * 1). Here, though, Q is interpreted as the base-stock level, so that any
     * positive integer can be supplied.
     *
     * @param q = s.
     */
    @Override
    public void setReorderQuantity(double q) {
        this.setBaseStockLevel(q);
    }
}
