/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.BaseStockItem;
import inventory.SKU;
import java.util.Formatter;

/**
 * Reports the results of optimization algorithm. Pretty much just overrides the
 * toString() methods. There's probably a more polymorphic way to do this.
 *
 *
 * @author julianabright
 */
public class BaseStockResults extends OptimizationResults {

    public BaseStockResults(long solveTime, long iterations,
            SKU product, String algorithm) {
        super(solveTime, iterations, product, algorithm);
    }

    @Override
    public SKU getProduct() {
        return super.getProduct();
    }

    @Override
    public void setProduct(SKU product) {
        this.product = product;
    }

    @Override
    public String shortResults() {
        StringBuilder sb = new StringBuilder();
        Formatter formatter = new Formatter(sb);
        formatter.format("%s, %s, %.0f, %.10f, %,d, %,d",
                getProduct().getLTDModel().getRule(),
                getAlgorithm(),
                getProduct().getBaseStockLevel(),
                getProduct().getExpectedTotalCost(),
                getSolveTime(),
                getTotalTime());
        return sb.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        Formatter formatter = new Formatter(sb);
        formatter.format(", %s, %f, %.16f, %.16f, %.16f, %.16f, %.16f, %d",
                getAlgorithm(),
                getProduct().getBaseStockLevel(),
                getProduct().getExpectedTotalCost(),
                getProduct().getExpectedAmountBackordered(),
                getProduct().getExpectedInventoryOnHand(),
                getProduct().getExpectedReadyRate(),
                getProduct().getExpectedOrderFrequency(),
                getIterations());
        formatter.format(", %d, %d, %d",
                getInitializationTime(),
                getSolveTime(),
                getTotalTime());
        return sb.toString();
    }
}
