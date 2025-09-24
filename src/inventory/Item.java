/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package inventory;

import ltd.LTDModel;
import policy.PolicyData;
import results.Results;

/**
 *
 * @author julianabright
 */
public abstract class Item implements PerformanceIfc, ParameterIfc {

    protected LTDModel ltd;
    protected PolicyData policy;

    public Item(LTDModel ltd, PolicyData policy) {
        this.ltd = ltd;
        this.policy = policy;
    }

    @Override
    public abstract double getExpectedAmountBackordered();

    @Override
    public abstract double getExpectedInventoryOnHand();

    @Override
    public abstract double getExpectedOrderSize();

    @Override
    public abstract double getExpectedReadyRate();

    @Override
    public abstract double getExpectedSafetyStock();

    @Override
    public LTDModel getLTDModel() {
        return ltd;
    }

    @Override
    public void setLTDModel(LTDModel ltd) {
        this.ltd = ltd;
    }


    //<editor-fold defaultstate="collapsed" desc="Basic performance metrics (abstract signatures) from CorePerformanceIfc">
    @Override
    public abstract double getProbNoStockoutDuringLeadtime();

    /**
     * Creates a new Item with the same LTDModel, policy type and parameters.
     *
     * @return
     */
    public Item newInstance() {
        SKUFactory factory = SKUFactory.getInstance();
        return factory.create(this.getLTDModel(), this.getPolicy());
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Derived performance metrics (implemented) from PerformanceIfc">
    @Override
    public double getExpectedBackorderWaitTime() {
        double d = ltd.getDemandMean();
        double b = this.getExpectedAmountBackordered(); // expected number of back orders
        return b / d;
    }

    @Override
    public double getExpectedCycleStock() {
        return getExpectedInventoryOnHand() - getExpectedSafetyStock();
    }

    @Override
    public double getExpectedNetInventory() {
        return getExpectedInventoryOnHand() - getExpectedAmountBackordered();
    }
    //</editor-fold>

    @Override
    public double getExpectedOrderFrequency() {
        double meanDemand = ltd.getDemandMean();
        return meanDemand / getExpectedOrderSize();
    }

    @Override
    public double getExpectedStockoutFrequency() {
        double d = ltd.getDemandMean();
        return d * getProbabilityNoInventory();
    }

    @Override
    public double getExpectedTimeBetweenOrders() {
        return 1.0 / getExpectedOrderFrequency();
    }

    @Override
    public double getExpectedTimeBetweenStockouts() {
        return 1.0 / getExpectedStockoutFrequency();
    }

    @Override
    public double getProbabilityNoInventory() {
        return 1.0 - getExpectedReadyRate();
    }

    @Override
    public Results getPerformance() {
        return new Results(this);
    }
}
