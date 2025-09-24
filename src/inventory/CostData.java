/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package inventory;

import java.util.Formatter;
import java.util.Locale;
import java.util.Objects;

/**
 * Information on inventory costs. The WS does not do any error checking. Note
 * that the client is expected to provide the actual period holding cost. A
 * holding interest rate must be converted to a dollar value on the client side
 * before calling the WS.
 *
 * @author brightj
 */
public class CostData {

    public static CostData makeWithServiceLevel(double orderingCost, double holdingCost, double serviceLevel) {
        double backorderCost = serviceLevel * holdingCost / (1 - serviceLevel);
        CostData costs = new CostData(orderingCost, holdingCost, backorderCost);
        return costs;
    }
    /**
     * The cost per order. This is fixed and does not depend on the size of the
     * order.
     */
    public final double orderingCost;
    /**
     * The cost to purchase one item. The webservice does not currently support
     * quantity discounts, or minimum and maximum purchase requirements.
     */
    public final double unitCost;
    /**
     * The cost to hold one item of inventory for one period. It is the client's
     * responsibility to precompute the holding cost from an interest rate if
     * necessary.
     */
    public final double holdingCost;
    /**
     * The cost per period for a backordered item.
     */
    public final double backorderCost; //per period
    /**
     * The critical ratio is svc/(svc+h), and is used in a lot of stuff.
     */
    public final double criticalRatio;

    public CostData() {
        this(1, 1, 1, 1);
    }

    public CostData(double orderingCost,
                    double holdingCost,
                    double backorderCost) {
        this(orderingCost, 1, backorderCost, holdingCost);
    }
    public CostData(double orderingCost,
            double unitCost,
            double backorderCost,
            double holdingCost) {
        this.orderingCost = orderingCost;
        this.unitCost = unitCost;
        this.holdingCost = holdingCost;
        this.backorderCost = backorderCost;
        this.criticalRatio = backorderCost / (holdingCost + backorderCost);
    }

    public String headers() {
        return "Per Period, K, c, HC, BC, CR";
    }

    @Override
    public String toString() {

        StringBuilder report = new StringBuilder();
        Formatter formatter = new Formatter(report, Locale.US);
        formatter.format(", %.3f", this.orderingCost);
        //formatter.format(", %.16f", this.unitCost);
        formatter.format(", %.3f", this.holdingCost);
        formatter.format(", %.3f", this.backorderCost);
        //formatter.format(", %.16f", this.criticalRatio);
        return report.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CostData costData = (CostData) o;
        return Double.compare(costData.orderingCost, orderingCost) == 0 &&
                Double.compare(costData.unitCost, unitCost) == 0 &&
                Double.compare(costData.holdingCost, holdingCost) == 0 &&
                Double.compare(costData.backorderCost, backorderCost) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderingCost, unitCost, holdingCost, backorderCost);
    }
}
