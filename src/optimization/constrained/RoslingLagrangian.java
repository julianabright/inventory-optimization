/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.constrained;

import optimization.QROptimizationItem;
import optimization.RoslingContinuous;
import optimization.constrained.ConstrainedOptimizationIfc;

/**
 * Rosling also gave a Lagrangian optimization algorithm for the continuous
 * constrained case. It's really similar to Yano's gradient descent algorithm,
 * but with backorder costs added. Not properly implemented yet.
 *
 * @author brightj
 */
public class RoslingLagrangian extends RoslingContinuous implements ConstrainedOptimizationIfc {

    protected double Qmax;
    protected double cMax;
    protected double cMin;
    protected double Qmin;
    protected double runningCostRate;

    public RoslingLagrangian(String name) {
        super(name);
    }

    public RoslingLagrangian(String name, double eps) {
        super(name, eps);
    }

    @Override
    protected void initializeIterations() {
        super.initializeIterations();
        Qmax = Double.POSITIVE_INFINITY;
        cMax = Double.POSITIVE_INFINITY;
        Qmin = 0.0;
        cMin = 0.0;
        double Q0 = item.getQLowerBound();
        item.setReorderQuantity(Q0);
        runningCostRate = item.getCostData().backorderCost
                + item.getCostData().holdingCost;
    }

    @Override
    protected boolean hasNext() {
        return (cMax - cMin) / cMin < tol;
    }

    @Override
    protected void runStep() {
        QROptimizationItem step = next();
        double lambda = 0;
        double r = super.updateR();
        if (item.getExpectedReadyRate() > item.criticalRatio()) {
            double Q = step.getReorderQuantity();
            lambda = Q * runningCostRate * (step.getExpectedReadyRate() - step.criticalRatio()) / step.getLTDModel().cdf(r, r + Q);
        } else {
            double svc = serviceLevel;
            serviceLevel = step.criticalRatio();
            r = super.updateR();
            serviceLevel = svc;
        }
    }
}
