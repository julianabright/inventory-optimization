package inventory;

import ltd.LTDModel;
import ltd.LTDModelData;
import policy.PolicyData;
import results.Results;

import java.util.Objects;

/**
 * This class represents a product + policy combination. The class knows its LTD
 * process and its costs.
 *
 * @author brightj
 */
public class SKU implements CostModelIfc, CostPerformanceIfc {

    protected CostData costs;
    protected Item model;

    public SKU(LTDModel ltd, CostData costs) {
        this(ltd, new PolicyData(1, 2), costs);
    }

    public SKU(LTDModel ltd, PolicyData policy, CostData costs) {
        this(SKUFactory.getInstance().create(ltd, policy), costs);
    }

    public SKU(Item item, CostData costs) {
        this.model = item.newInstance();
        this.costs = costs;
//        this(item.getLTDModel(), item.getPolicy(), costs);
    }

    @Override
    public CostData getCostData() {
        return getCosts();
    }

    /**
     * @return the costs
     */
    @Override
    public CostData getCosts() {
        return costs;
    }

    /**
     * @param costs the costs to set
     */
    @Override
    public void setCosts(CostData costs) {
        this.costs = costs;
    }

    /**
     * @return the model
     */
    @Override
    public Item getModel() {
        return model;
    }

    /**
     * @param model the model to set
     */
    @Override
    public void setModel(Item model) {
        this.model = model;
    }

    @Override
    public double criticalRatio() {
        return (getCosts().backorderCost / (getCosts().backorderCost + getCosts().holdingCost));
    }

    @Override
    public double economicOrderQuantity() {
        double k = getCosts().orderingCost;
        double muD = getModel().getLTDModel().getDemandMean();
        double h = getCosts().holdingCost;
        return Math.sqrt(2 * k * muD / h);
    }

    @Override
    public double getQLowerBound() {
        return this.economicOrderQuantity() / Math.sqrt(this.criticalRatio());
    }
//    public SimulationResults simulate(SimulationData controls) {
//        PolicyData p = this.getPolicy();
//        System.out.println("policy: " + p.policyName);
//        InventorySimulation s = SimulationFactory.getInstance().runSimulation(controls, ltd.getData(), p);
//        SimulationResults results = new SimulationResults(this, s);
//        return results;
//    }
    //abstract public PolicyData optimize();

    //<editor-fold defaultstate="collapsed" desc="Cost performance measures (implemented) from CostPerformanceIfc">
    @Override
    public double getExpectedHoldingCost() {
        double units = getModel().getExpectedInventoryOnHand();
        return (units * getCosts().holdingCost);
    }

    @Override
    public double getExpectedOrderingCost() {
        return (getCosts().orderingCost * getModel().getExpectedOrderFrequency());
    }

    @Override
    public double getExpectedUnitCost() {
        double units = getModel().getExpectedOrderFrequency() * getModel().getExpectedOrderSize();
        return (units * getCosts().unitCost);
    }

    @Override
    public double getExpectedBackorderCost() {
        double units = getModel().getExpectedAmountBackordered();
        double b = getCosts().backorderCost;
        return (units * b);
    }

    @Override
    public double getExpectedTotalCost() {
        double totalCost = getExpectedOrderingCost()
                + getExpectedHoldingCost()
                + getExpectedBackorderCost();
        return totalCost;
    }

    @Override
    public double getExpectedCycleStockCost() {
        return getModel().getExpectedCycleStock() * getCosts().holdingCost;
    }

    @Override
    public double getExpectedSafetyStockCost() {
        double cost;
        double safety = getModel().getExpectedSafetyStock();
        if (safety < 0.0) {
            cost = -1 * getCosts().backorderCost;
        } else {
            cost = getCosts().holdingCost;
        }
        return safety * cost;
    }

    @Override
    public double getExpectedCycleStockValue() {
        return getModel().getExpectedCycleStock() * getCosts().unitCost;
    }

    @Override
    public double getExpectedSafetyStockValue() {
        double safety = Math.max(getModel().getExpectedSafetyStock(), 0.0);
        return safety * getCosts().unitCost;
    }

    @Override
    public double getExpectedInventoryValue() {
        return (getExpectedCycleStockValue() + getExpectedSafetyStockValue());
    }
    //</editor-fold>

    @Override
    public double getExpectedBackorderWaitTime() {
        return this.model.getExpectedBackorderWaitTime();
    }

    @Override
    public double getExpectedCycleStock() {
        return this.model.getExpectedCycleStock();
    }

    @Override
    public double getExpectedNetInventory() {
        return this.model.getExpectedNetInventory();
    }

    @Override
    public double getExpectedOrderFrequency() {
        return this.model.getExpectedOrderFrequency();
    }

    @Override
    public double getExpectedStockoutFrequency() {
        return this.model.getExpectedStockoutFrequency();
    }

    @Override
    public double getExpectedTimeBetweenOrders() {
        return this.model.getExpectedTimeBetweenOrders();
    }

    @Override
    public double getExpectedTimeBetweenStockouts() {
        return this.model.getExpectedTimeBetweenStockouts();
    }

    @Override
    public double getProbabilityNoInventory() {
        return this.model.getProbabilityNoInventory();
    }

    @Override
    public Results getPerformance() {
        return new Results(this);
    }

    @Override
    public double getExpectedAmountBackordered() {
        return this.model.getExpectedAmountBackordered();
    }

    @Override
    public double getExpectedReadyRate() {
        return this.model.getExpectedReadyRate();
    }

    @Override
    public double getExpectedInventoryOnHand() {
        return this.model.getExpectedInventoryOnHand();
    }

    @Override
    public double getExpectedOrderSize() {
        return this.model.getExpectedOrderSize();
    }

    @Override
    public double getExpectedSafetyStock() {
        return this.model.getExpectedSafetyStock();
    }

    @Override
    public double getProbNoStockoutDuringLeadtime() {
        return this.model.getProbNoStockoutDuringLeadtime();
    }

    @Override
    public LTDModel getLTDModel() {
        return this.model.getLTDModel();
    }

    @Override
    public PolicyData getPolicy() {
        return this.model.getPolicy();
    }

    public SKU newInstance() {
        return new SKU(this.model, this.costs);
    }

    @Override
    public void setPolicy(PolicyData policy) {
        this.model.setPolicy(policy);
    }

    @Override
    public void setLTDModel(LTDModel ltd) {
        this.model.setLTDModel(ltd);
    }

    @Override
    public double getReorderPoint() {
        return this.model.getReorderPoint();
    }

    @Override
    public void setReorderPoint(double r) {
        this.model.setReorderPoint(r);
    }

    @Override
    public double getReorderQuantity() {
        return this.model.getReorderQuantity();
    }

    @Override
    public void setReorderQuantity(double q) {
        this.model.setReorderPoint(q);
    }

    @Override
    public double getBaseStockLevel() {
        return this.model.getBaseStockLevel();
    }

    @Override
    public void setBaseStockLevel(double s) {
        this.model.setBaseStockLevel(s);
    }

    @Override
    public String toString() {

        StringBuilder s =  new StringBuilder(this.getLTDModel().csv());
        s.append(this.getCosts()+", ");
        s.append(this.getReorderPoint()+", ");
        s.append(this.getReorderQuantity()+", ");
        return s.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SKU sku = (SKU) o;
        LTDModelData myData = getModel().getLTDModel().getData();
        LTDModelData theirData = ((SKU) o).getModel().getLTDModel().getData();
        return getCosts().equals(sku.getCosts()) &&
                myData.equals(theirData);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getCosts(), getModel());
    }
}
