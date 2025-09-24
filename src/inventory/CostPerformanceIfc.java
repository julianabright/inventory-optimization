/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package inventory;

/**
 * This interface describes the cost metrics that are calculated for each SKU.
 * See metrics.pdf for a more comprehensive description with formulae.
 *
 * @author brightj
 */
public interface CostPerformanceIfc extends PerformanceIfc{

    /**
     * The expected holding cost per period.
     *
     * @return Stored in results.holdingCost
     */
    public double getExpectedHoldingCost();

    /**
     * The expected cost of placing orders per time period
     *
     * @return Stored in results.orderCost
     */
    public double getExpectedOrderingCost();

    /**
     * The expected period backorder cost per unit per period.
     *
     * @return Stored in results.backorderCost
     */
    public double getExpectedBackorderCost();

    /**
     * The expected cost to purchase replenishments each period/
     *
     * @return Stored in results.unitCost
     */
    public double getExpectedUnitCost();

    /**
     * The expected holding cost for cycle stock per period
     *
     * @return Stored in results.cycleStockCost
     */
    public double getExpectedCycleStockCost();

    /**
     * The expected value of cycle stock
     *
     * @return Stored in results.cycleStockValue
     */
    public double getExpectedCycleStockValue();

    /**
     * The expected holding cost for safety stock per period
     *
     * @return Stored in results.safetyStockCost
     */
    public double getExpectedSafetyStockCost();

    /**
     * The expected value of safety stock.
     *
     * @return Stored in results.safetyStockValue
     */
    public double getExpectedSafetyStockValue();

    /**
     * The expected value of the inventory on hand
     *
     * @return Stored in results.inventoryValue
     */
    public double getExpectedInventoryValue();

    /**
     * The expected total cost; does not include unit purchasing costs.
     *
     * @return Stored in results.totalCost
     */
    public double getExpectedTotalCost();
}
