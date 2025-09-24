package policy;

/**
 * This interface contains all the performance measures that subclasses of
 * inventory.SKU must implement. The other performance measures are derived from
 * these and do not depend on the exact policy.
 *
 * @author brightj
 */
public interface CorePerformanceIfc {

    /**
     * The average number of units backordered during replenishment leadtime.
     * The webservice assumes that backorders are allowed.
     *
     * @return Stored in results.backorder
     */
    public double getExpectedAmountBackordered();

    /**
     * In this webservice, the ready rate is defined to be the fraction of the
     * time that there is positive stock on hand -- i.e. P(Inventory on hand >
     * 0). Some authors call this metric the fill rate.
     *
     * @return Stored in results.readyRate
     */
    public double getExpectedReadyRate();

    /**
     * Expected Inventory on hand is the positive part of the net inventory
     * level -- i.e. it is the amount of stock available for the next customer
     * to walk in the door.
     *
     * @return Stored in results.inventoryOnHand
     */
    public double getExpectedInventoryOnHand();

    /**
     * How large are the reorders expected to be? This metric is used more
     * heavily to evaluate (s, S) policies or (R, s, S) policies than (Q, R)
     * policies.
     *
     * @return Stored in results.orderSize
     */
    public double getExpectedOrderSize();

    /**
     * Just before a replenishment order arrives, how much stock is expected to
     * be on hand?
     *
     * @return Stored in results.safetyStock
     */
    public double getExpectedSafetyStock();

    /**
     *
     * The probability that a stockout will not occur between placing a
     * replenishment order and its arrival. For continuous review policies like
     * (Q, R), this is always the reorder point or safety stock level.
     *
     * @return Stored in results.probNoLeadtimeStockouts
     */
    public double getProbNoStockoutDuringLeadtime();
}
