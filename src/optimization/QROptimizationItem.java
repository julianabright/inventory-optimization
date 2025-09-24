/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.CostData;
import inventory.QRItem;
import inventory.SKU;
import jsl.utilities.math.FunctionIfc;
import ltd.LTDModel;
import optimization.constrained.DiscreteBisectionSearch;
import org.apache.commons.math3.analysis.UnivariateFunction;
import org.apache.commons.math3.analysis.solvers.BisectionSolver;
import policy.PolicyData;

/**
 * Inner class representing the SKU being optimized. It has a lot of extra
 * methods for things used in the various algorithms, which aren't needed for
 * performance metrics.
 */
public class QROptimizationItem extends SKU {

    protected static int MAX_ITERATIONS = 500;
    public final String algorithm;
    protected double serviceLevel;
    protected static BisectionSolver rQ = new BisectionSolver();
    protected static DiscreteBisectionSearch discreteRQConstrained = new DiscreteBisectionSearch();
    protected static UpperBisectionSearch discreteRQUnconstrained = new UpperBisectionSearch();
    protected RUpdater rUpdate = new RUpdater();
    protected double tolerance;
    protected boolean discrete;
    protected DiscreteBisectionSearch discreteRQ;

    public QROptimizationItem(QRItem product, CostData cost, String algorithm) {
        this(product.getLTDModel(),
                product.getPolicy(),
                cost,
                algorithm,
                cost.criticalRatio,
                QRIterativeProcess.DEFAULT_TOLERANCE);
    }

    public QROptimizationItem(SKU product, String algorithm) {
        this(product, algorithm, QRIterativeProcess.DEFAULT_TOLERANCE);
    }

    public QROptimizationItem(SKU product, String algorithm, double tolerance) {
        this(product, algorithm, product.criticalRatio(), tolerance);
        if (this.discrete) {
            this.discreteRQ = discreteRQUnconstrained;
        }
    }

    public QROptimizationItem(SKU product, String algorithm, double serviceLevel, double tolerance) {
        this(product.getLTDModel(), product.getPolicy(), product.getCosts(),
                algorithm, serviceLevel, tolerance);
    }

    public QROptimizationItem(LTDModel ltd, PolicyData policy, CostData cost, String algorithm, double serviceLevel, double tolerance) {
        super(ltd, policy, cost);
        this.algorithm = algorithm;
        this.serviceLevel = serviceLevel;
        this.tolerance = tolerance;
        this.discrete = this.getLTDModel().getContinuityCorrection() > tolerance;
        if (this.discrete) {
            discreteRQ = discreteRQConstrained;
        }
    }

    public void initializeR() {
        double sopt = getLTDModel().invCDF(criticalRatio());
        setReorderPoint(sopt - 1);
        setReorderQuantity(1);
    }

    public double getOptimalBaseStock() {
        return getLTDModel().invCDF(criticalRatio());
    }

    public double deltaCostRate(double x) {
        return costs.holdingCost * getLTDModel().cdf(x) - costs.backorderCost * getLTDModel().complementaryCDF(x);
    }

    public double getLowerMarginalCost() {
        double expBackorders = getLTDModel().firstOrderLossFunction(this.getReorderPoint());
        double expOnHand = this.getReorderPoint() - getLTDModel().getMean() + expBackorders;
        return costs.holdingCost * expOnHand + costs.backorderCost * expBackorders;
    }

    public double getUpperMarginalCost() {
        double nextS = this.getReorderPoint() + this.getReorderQuantity() + 1;
        double expBackorders = getLTDModel().firstOrderLossFunction(nextS);
        double expOnHand = nextS - getLTDModel().getMean() + expBackorders;
        return costs.holdingCost * expOnHand + costs.backorderCost * expBackorders;
    }

    public double squareRootFormula() {
        double bbar = getExpectedAmountBackordered();
        double q = this.getReorderQuantity();
        double R = this.getReorderPoint() + this.getReorderQuantity();
        double folf = getLTDModel().firstOrderLossFunction(R);
        double muD = getLTDModel().getDemandMean();
        double K = this.getCostData().orderingCost;
        double b = this.getCostData().backorderCost;
        double h = this.getCostData().holdingCost;
        double x = (muD * K + (b + h) * q * (bbar - folf)) * 2 / h;
        return Math.sqrt(x);
    }

    @Override
    public String toString() {
        return this.algorithm;
    }

    public String csv(){
        return this.algorithm + ", " + super.toString();
    }

    public double getServiceLevel() {
        return serviceLevel;
    }

    public void setServiceLevel(double svc) {
        this.serviceLevel = svc;
    }

    public void setQandR(double Q) {
        double r = this.getReorderPoint();
        double[] rInterval = bracketR();
        if (this.discrete) {
            r = discreteRQ.findRoot(rUpdate, (int) rInterval[0], (int) rInterval[1]);
//            System.out.println(discreteRQ.getClass().getName());
        } else {
            r = rQ.solve(MAX_ITERATIONS, rUpdate, rInterval[0], rInterval[1]);
        }
        this.model.setPolicy(new PolicyData(r, Q));
    }

    /**
     * Sets reorderPoint r and reorderQuantity Q simultaneously without errors.
     *
     * @param r if r &lt; -Q, sets r = -Q.
     * @param Q
     */
    public void setQandR(double r, double Q) {
        setQandR(r, Q, true);
    }

    /**
     * Sets reorderPoint r and reorderQuantity Q simultaneously.
     *
     * @param r
     * @param Q
     * @param fix If false, throws an error when r &lt; -Q. Otherwise, set r =
     * max(r, -Q).
     */
    public void setQandR(double r, double Q, boolean fix) {
        if (!fix && r < -Q) {
            String message = String.format("The reorder quantity is %.16f, so the reorder point must be greater than %.16f. You gave %.16f.", Q, -Q, r);
            throw new IllegalArgumentException(message);
        } else {
            this.setPolicy(new PolicyData(Math.max(r, -Q), Q));
        }
    }

    protected double[] bracketR() {
        double rMin = this.getReorderPoint();
        double rMax = Math.max(this.getReorderPoint(), 1);
        if (rUpdate.value(rMin) < 0) {
            while (rUpdate.value(rMax) < 0) {
                rMax *= 2;
            }
        } else {
            rMin = -this.getReorderQuantity();
        }
        return new double[]{rMin, rMax};
    }

    protected void discretizeRGivenQ() {
        int rn = (int) this.getReorderPoint();
        int step = 1;
        while (rUpdate.value(rn + step) < 0) {
//                r += step;
            step *= 2;
//                double omega = getCurrentStep().criticalRatio();
//                double c = getCurrentStep().getExpectedTotalCost();
//                double rr = getCurrentStep().getExpectedReadyRate();
//                System.out.print("r : " + r + ", " + "");
            double pause = 0;
        }
        while (step > 0) {
            if (rUpdate.value(rn + step) < 0) {
                rn += step;
            } else {
                step = step / 2;
            }
        }
        this.setReorderPoint(rn);
    }

    public double getAgrawalSeshadriH() {
        double term1 = this.getServiceLevel() * this.getExpectedAmountBackordered();
        double term2 = (1 - this.getServiceLevel()) * this.getExpectedInventoryOnHand();
        return term1 + term2;
    }

    public double getAgrawalSeshadriH(double Q) {
        this.setQandR(Q);
        return getAgrawalSeshadriH();
    }

    public double getQlObjectiveFunction() {
        double K1 = getCostData().orderingCost / (getCostData().backorderCost + getCostData().holdingCost);
        double HQ = this.getAgrawalSeshadriH();
        double term1 = this.getExpectedOrderFrequency() * K1;
        double term3 = (this.serviceLevel - this.criticalRatio())
                * (this.getReorderQuantity()
                + this.getLTDModel().getContinuityCorrection()) / 2;
        return term1 + HQ + term3;
    }

    public double getQlObjectiveFunction(double Q) {
        this.setQandR(Q);
        return getQlObjectiveFunction();
    }

    /**
     * C<sub>con</sub>(Q) in Agrawal and Seshadri (2000).
     *
     * @return
     */
    public double getAgrawalSeshadriCost() {
        // This call has to go first because it sets r(Q) in the call stack.
        double most = getQlObjectiveFunction();
        double rest = (this.serviceLevel - this.criticalRatio()) * getReorderPoint();
        return most + rest;
    }

    /**
     * C<sub>con</sub>(Q) in Agrawal and Seshadri (2000).
     *
     * @param Q reorder quantity
     * @return
     */
    public double getAgrawalSeshadriCost(double Q) {
        // This call has to go first because it sets r(Q) in the call stack.
        double most = getQlObjectiveFunction(Q);
        double rest = (this.serviceLevel - this.criticalRatio()) * getReorderPoint();
        return most + rest;
    }

    @Override
    public QROptimizationItem newInstance() {
        return new QROptimizationItem(this, algorithm, serviceLevel, tolerance);
    }

    public void setCriticalRatioToServiceLevel(double serviceLevel) {
        setServiceLevel(serviceLevel);
        double adjServiceLevel = serviceLevel + Math.min(0.03, 0.5 * (1 - serviceLevel));
        double h = this.costs.holdingCost;
        double b = adjServiceLevel * h / (1 - adjServiceLevel);
        CostData newCosts = new CostData(costs.orderingCost,
                costs.unitCost, b, h);
        this.costs = newCosts;
    }

    public void setConstrained() {
        discreteRQ = discreteRQConstrained;
    }

    public void setUnconstrained() {
        discreteRQ = discreteRQUnconstrained;
    }

    /**
     * @return the r
     */
    public double getReorderPoint() {
        return this.model.getPolicy().reorderPoint;
    }

    public void setReorderPoint(double r) {
        this.setQandR(r, this.getReorderQuantity());
    }

    /**
     * @return the Q
     */
    public double getReorderQuantity() {
        return this.model.getPolicy().reorderQuantity;
    }

    public void setReorderQuantity(double Q) {
        this.setQandR(this.getReorderPoint(), Q);
    }

    protected class RUpdater implements UnivariateFunction, FunctionIfc {

        @Override
        public double value(double x) {
            setReorderPoint(x);
            return getExpectedReadyRate() - getServiceLevel();
        }

        @Override
        public double fx(double x) {
            setReorderPoint(x);
            return getExpectedReadyRate() - getServiceLevel();
        }
    }
}
