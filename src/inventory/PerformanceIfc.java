/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package inventory;

import policy.CorePerformanceIfc;
import results.Results;

/**
 * The methods in this interface implement metrics that are derived from those
 * in CorePerformanceIfc independently of the policy type. They also do not
 * require any cost information.
 *
 * @author brightj
 */
public interface PerformanceIfc extends CorePerformanceIfc{

    /**
     * How long it takes to fill a backorder
     *
     * @return Stored in results.waitTime
     */
    public double getExpectedBackorderWaitTime();

    /**
     * The number of items that are expected to be demanded between orders.
     *
     * @return Stored in results.cycleStock
     */
    public double getExpectedCycleStock();

    /**
     * The expected number of items in stock or backordered - i.e. the expected
     * inventory level.
     *
     * @return Stored in results.netInventory
     */
    public double getExpectedNetInventory();

    /**
     * The expected number of orders per time period.
     *
     * @return Stored in results.orderFrequency
     */
    public double getExpectedOrderFrequency();

    /**
     * The expected number of times that stockouts occur per period
     *
     * @return Stored in results.stockoutFrequency
     */
    public double getExpectedStockoutFrequency();

    /**
     * The expected number of time periods between orders; reciprocal of order
     * frequency.
     *
     * @return Stored in results.timeBetweenOrders
     */
    public double getExpectedTimeBetweenOrders();

    /**
     * The expected number of times that stockouts occur per period; reciprocal
     * of stockout frequency.
     *
     * @return Stored in results.stockoutFrequency
     */
    public double getExpectedTimeBetweenStockouts();

    /**
     * The probability that no inventory is on hand
     *
     * @return Stored in results.probNoInventory
     */
    public double getProbabilityNoInventory();

    /**
     * This calculates the value of all the metrics in this interface and its
     * parents, CorePerformanceIfc and CostPerformanceIfc.
     *
     * @return A results.Results object
     */
    public Results getPerformance();
}