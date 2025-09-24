/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package policy;

/**
 * So originally this was meant to be attached to a separate Policy object. All
 * it does is hold data, and mostly, I just use policy-specific methods, since
 * the policy parameters vary so much.
 *
 * Also, I'm not sure if it does anything besides hold data.
 *
 * @author jxb076
 */
public class PolicyData implements PolicyDataIfc {

    /**
     * The number of items at which a replenishment order is placed. Used by all
     * policy types. Equivalent to the safety stock level in an (s, S) model or
     * the base stock level in an (S) policy.
     */
    //public final double reorderPoint;
    public double reorderPoint;
    /**
     * The number of items in an order. Used by (Q, R), (T, Q, R), and (nQ, R)
     * policies.
     */
    public final double reorderQuantity;
    /**
     * The inventory position that should result from an order. Used by (s, S)
     * and (T, s, S) policies.
     */
    public final double orderUpToLevel;
    /**
     * How often a decision to order or not is made (in time periods). Used by
     * (T, S), (T, s, S) and (T, Q, R) policies.
     */
    public final double reviewPeriod;
    /**
     * A string with the name of the inventory control policy type. Allowed
     * values are: <dl> <dt>"QR"</dt> <dd> Continuous review policy. When the
     * number of items on hand hits R, order Q units. </dd> <dt>"S"</dt> <dd>
     * Base stock policy, continuous review. Equivalent to a QR policy with Q =
     * 1 and R = S.</dd> <dt>"TS"</dt> <dd> (Not implemented yet). Base stock
     * policy, periodic review. Every T periods, order enough items to bring the
     * inventory position back up to S. </dd> <dt>"nQR"</dt> <dd> (Not
     * implemented yet). Continuous review policy. When the number of items on
     * hand drops below R, place n orders of Q units to get back above R.</dd>
     * <dt>"sS"</dt> <dd> (Not implemented yet). Continuous review policy. When
     * the number of items on hand drops below s, order enough to return to an
     * inventory position of S.</dd> <dt>"TsS"</dt> <dd> (Not implemented yet).
     * Periodic review version of an (s, S) policy.</dd> <dt>"TQR"</dt> <dd>
     * (Not implemented yet). Periodic review version of a (Q, R) policy.</dd>
     * </dl>
     */
    public final String policyName;

    public PolicyData() {
        this(new double[]{0.0, 1.0, 0.0, 1.0});
    }

    public PolicyData(double r) {
        this("S", new double[]{r, 1.0, 0.0, r + 1.0});
    }

    public PolicyData(double r, double q) {
        this(new double[]{r, q, 0.0, r + q});
    }

    /**
     *
     * @param parameters
     */
    public PolicyData(double... parameters) {
        this("QR", parameters);
    }

    /**
     *
     * @param policyName
     * @param parameters
     */
    public PolicyData(String policyName, double... parameters) {
        this.policyName = policyName.toUpperCase();
        this.reorderPoint = parameters[0];
        this.reorderQuantity = parameters[1];
        this.reviewPeriod = parameters[2];
        this.orderUpToLevel = parameters[3];
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof PolicyData) {
            PolicyData o = (PolicyData) obj;
            int review = Double.compare(this.reviewPeriod, o.reviewPeriod);
            return (this.reorderPoint == o.reorderPoint
                    && this.policyName.equalsIgnoreCase(o.policyName)
                    && this.reorderQuantity == o.reorderQuantity
                    && review == 0
                    && this.orderUpToLevel == o.orderUpToLevel);
        }
        return false;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 79 * hash + (int) (Double.doubleToLongBits(this.reorderPoint) ^ (Double.doubleToLongBits(this.reorderPoint) >>> 32));
        hash = 79 * hash + (int) (Double.doubleToLongBits(this.reorderQuantity) ^ (Double.doubleToLongBits(this.reorderQuantity) >>> 32));
        hash = 79 * hash + (int) (Double.doubleToLongBits(this.orderUpToLevel) ^ (Double.doubleToLongBits(this.orderUpToLevel) >>> 32));
        hash = 79 * hash + (int) (Double.doubleToLongBits(this.reviewPeriod) ^ (Double.doubleToLongBits(this.reviewPeriod) >>> 32));
        hash = 79 * hash + (this.policyName != null ? this.policyName.hashCode() : 0);
        return hash;
    }

    @Override
    public double getReorderPoint() {
        return reorderPoint;
    }

    @Override
    public double getReorderQuantity() {
        return reorderQuantity;
    }

    @Override
    public double getOrderUpToLevel() {
        return orderUpToLevel;
    }

    @Override
    public double getReviewPeriod() {
        return reviewPeriod;
    }

    @Override
    public String getPolicyName() {
        return policyName;
    }
}
