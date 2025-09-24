/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.BaseStockItem;
import inventory.CostData;
import inventory.QRItem;
import inventory.SKU;
import ltd.LTDModel;
import optimization.constrained.ConstrainedOptimizationIfc;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Optimizing the base-stock policy is really easy.
 *
 * @author julianabright
 */
public class BaseStockMethods implements
        UnconstrainedOptimizationIfc, ConstrainedOptimizationIfc {

    private LTDModel ltd;
    protected SKU sku;
    private double s;
    protected CostData costs;

    /**
     * Finds the optimal base stock level given a service (ready-rate)
     * constraint. Per Agrawal and Seshadri (2000), when the service rate is
     * binding (that is, svc/(svc+h) &lt;= svc level), the minimum cost will occur
     * at the inverse CDF of (1 - svc level).
     *
     * @param product
     * @param serviceLevel
     * @return
     * @throws NonConverganceException
     */
    public BaseStockResults optimize(SKU product, double serviceLevel) throws NonConverganceException {

        if (serviceLevel < 0 || serviceLevel >= 1) {
            throw new IllegalArgumentException("S must be contained in (0,1). You gave " + serviceLevel + ".");
        }
        long initTime = this.initialize(product.getLTDModel(), product.getCosts());
        BaseStockResults results = this.optimize(serviceLevel);
        results.setInitializationTime(initTime);
        return results;
    }

    /**
     * This is the classic newsvendor model. We find the inverse CDF of the
     * critical ratio svc/(svc+h).
     *
     * @param product - an SKU to be optimized, whose getModel() is a
     * BaseStockItem
     * @return a PolicyData object set to optimal base stock level S*. As a side
     * effect sets the base stock level of product to s*.
     * @throws NonConverganceException
     */
    public BaseStockResults optimize(SKU product) throws NonConverganceException {

        long initTime = this.initialize(product.getLTDModel(), (int) product.getBaseStockLevel(), product.getCosts());
        BaseStockResults results = this.optimize();
        results.setInitializationTime(initTime);
        return results;

    }

    public long initialize(LTDModel ltd, CostData cost) {
        long time = System.nanoTime();
        long t = this.initialize(ltd, 1, cost);
        return System.nanoTime() - time;
    }

    public long initialize(LTDModel ltd, int s, CostData cost) {
        long time = System.nanoTime();
        this.ltd = ltd;
        this.costs = cost;
        this.s = s;
        BaseStockItem item = new BaseStockItem(ltd, s);
        this.sku = new SKU(item, cost);
        return System.nanoTime() - time;
    }

    @Override
    public BaseStockResults optimize() throws NonConverganceException {
        long start = System.nanoTime();

        try {
            //If LTD is on the integers, will return an integer. Otherwise, 
            //fractional s are feasible, so we leave it that way.
            this.s = ltd.invCDF(costs.criticalRatio);
        } catch (Exception ex) {
            this.sku.setBaseStockLevel(s);
            throw new NonConverganceException(ex.getMessage());
        }
        this.sku.setBaseStockLevel(s);
        long end = System.nanoTime() - start;
        return new BaseStockResults(end, 1, this.sku, getAlgorithm());
    }

    public String getAlgorithm() {
        return "S";
    }

    @Override
    public BaseStockResults optimize(double serviceLevel) throws NonConverganceException {
        if (serviceLevel < 0 || serviceLevel >= 1) {
            throw new IllegalArgumentException("S must be contained in (0,1). You gave " + serviceLevel + ".");
        }
        if (this.sku.criticalRatio() >= serviceLevel) { // service constraint isn't binding
            return this.optimize();
        } else {
            long start = System.nanoTime();
            try {
                //If LTD is on the integers, will return an integer. Otherwise, 
                //fractional s are feasible, so we leave it that way.
                s = ltd.invCDF(serviceLevel);
            } catch (Exception ex) {
                this.sku.setBaseStockLevel(s);
                throw new NonConverganceException(ex.getMessage());
            }
            this.sku.setBaseStockLevel(s);
            long end = System.nanoTime() - start;
            return new BaseStockResults(end, 1, this.sku, getAlgorithm());
        }

    }

    public static void main(String[] args) {
        //Example 6.5.A part 1 from Zipkin p. 217
        QROptimizationItem cd = RoslingDiscrete.zipkinExample("Base");
        cd.setModel(new BaseStockItem(cd.getLTDModel(), 6));
        double totalBaseStockCost =
                cd.getExpectedTotalCost() - cd.getExpectedOrderingCost();
        System.out.println("Cost: " + totalBaseStockCost);
        System.out.println("Critial ratio: " + cd.criticalRatio());
        BaseStockMethods solver = new BaseStockMethods();
        try {
            BaseStockResults results = solver.optimize(cd);
            SKU newCDs = results.getProduct();
            totalBaseStockCost =
                    newCDs.getExpectedTotalCost() - newCDs.getExpectedOrderingCost();
            System.out.println("Done");
            System.out.println("Cost: " + totalBaseStockCost);
            System.out.println("Base Stock Level: " + newCDs.getBaseStockLevel());
            System.out.println("Base Stock Level (orig): " + cd.getBaseStockLevel());
        } catch (Exception ex) {
            Logger.getLogger(QRItem.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex);
        }
        try {
            BaseStockResults results = solver.optimize(cd, 0.9);
            SKU newCDs = results.getProduct();
            totalBaseStockCost =
                    newCDs.getExpectedTotalCost() - newCDs.getExpectedOrderingCost();
            System.out.println("Done");
            System.out.println("Cost: " + totalBaseStockCost);
            System.out.println("Base Stock Level: " + newCDs.getBaseStockLevel());
            System.out.println("Base Stock Level (parameters): " + newCDs.getPolicy().orderUpToLevel);
        } catch (Exception ex) {
            Logger.getLogger(QRItem.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex);
        }
    }
}
