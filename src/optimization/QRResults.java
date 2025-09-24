/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.CostData;
import ltd.LTDModelData;

import java.util.Formatter;

/**
 * Reports the results of optimization algorithm. Pretty much just overrides the
 * toString() methods. There's probably a more polymorphic way to do this.
 *
 *
 * @author julianabright
 */
public class QRResults extends OptimizationResults {

    public static String headers() {
        String s = "Case, Rule, Name, Leadtime, LTD Mean, LTD Variance, "
                + "K, i (annual), c, h (day), svc (day), CR, Qlb, "
                + "Algorithm, Q*, r*, C*, Backorder, On Hand, Ready Rate, Order Frequency, Iterations, Init Time (ns), Solve (ns), Total (ns)";
        /**
         * @return the QRItem representing product with optimized (r, Q) values.
         */
        return s;
    }
//    protected QRItem product;

    public QRResults(long solveTime, long iterations, QROptimizationItem product, String algorithm) {
        super(solveTime, iterations, product, algorithm);
    }

    /**
     * @return the QRItem representing product with optimized (r, Q) values.
     */
    @Override
    public QROptimizationItem getProduct() {
        return (QROptimizationItem) this.product;
    }

    /**
     * @param product the product to set
     */
    public void setProduct(QROptimizationItem product) {
        this.product = product;
    }

    @Override
    public String shortResults() {
        StringBuilder sb = new StringBuilder();
        Formatter formatter = new Formatter(sb);
        formatter.format("%s, %s, %.1f, %.0f, %.0f, %.10f, %,d, %,d", getProduct().getLTDModel().getRule(), getAlgorithm(), getProduct().getQLowerBound(), getProduct().getReorderQuantity(), getProduct().getReorderPoint(), getProduct().getExpectedTotalCost(), getSolveTime(), getTotalTime());
        return sb.toString();
    }

    /**
     * Returns the headers for input parameter columns: (muD, varD, muL, varL,
     * K, h, svc)
     *
     * @return
     */
    public String getCaseHeaders() {
        String s = "muD, varD, muL, varL, K, h, svc";
        return s;
    }

    public String getCaseParameters() {
        LTDModelData ltd = getProduct().getLTDModel().getData();
        CostData costs = getProduct().getCostData();
        StringBuilder sb = new StringBuilder();
        Formatter formatter = new Formatter(sb);
        formatter.format("%.7f, %.7f, %.7f, %.7f, %.3f, %.7f, %.7f",
                ltd.demandMean, ltd.demandVariance, ltd.leadtimeMean,
                ltd.leadtimeVariance, costs.orderingCost, costs.holdingCost,
                costs.backorderCost);
        return sb.toString();
    }

    /**
     * Returns the headers for optimal policy: columns Q* and r*.
     *
     * @return
     */
    public String getPolicyHeaders() {
        String s = ", rOpt, Qopt";
        return s;
    }

    public String getPolicyResults() {
        StringBuilder sb = new StringBuilder();
        Formatter formatter = new Formatter(sb);
        formatter.format(", %.3f, %.3f",
                getProduct().getReorderPoint(), getProduct().getReorderQuantity());
        return sb.toString();
    }

    /**
     * Returns cost and ready rate only.
     *
     * @return
     */
    public String getMinimalHeaders() {
        String s = ", Copt, RRopt";
        return s;
    }

    public String getMinimalPerformance() {
        StringBuilder sb = new StringBuilder();
        Formatter formatter = new Formatter(sb);
        formatter.format(", %.10f, %.10f",
                getProduct().getExpectedTotalCost(), getProduct().getExpectedReadyRate());
        return sb.toString();
    }

    public String basicHeaders(){
        String s = this.getCaseHeaders() + this.getPolicyHeaders() + this.getMinimalHeaders();
        return s;
    }

    public String basicResults(){
        String s = this.getCaseParameters()
                + this.getPolicyResults() + this.getMinimalPerformance();
        return s;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        Formatter formatter = new Formatter(sb);
        formatter.format(", %s, %f, %f, %.16f, %.16f, %.16f, %.16f, %.16f, %d", getAlgorithm(), getProduct().getReorderQuantity(), getProduct().getReorderPoint(), getProduct().getExpectedTotalCost(), getProduct().getExpectedAmountBackordered(), getProduct().getExpectedInventoryOnHand(), getProduct().getExpectedReadyRate(), getProduct().getExpectedOrderFrequency(), getIterations());
        formatter.format(", %d, %d, %d", getInitializationTime(), getSolveTime(), getTotalTime());
        return sb.toString();
    }
}
