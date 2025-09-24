/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package inventory;

import ltd.LTDModel;
import optimization.NonConverganceException;
import optimization.OptimizationParameters;
import policy.PolicyData;

/**
 * The subclass for an item following an (r, Q) policy.
 *
 * @author brightj
 */
public class QRItem extends Item {

    protected double q;
    protected double r;

    public QRItem(LTDModel ltd, double r, double q) {
        this(ltd, new double[]{r, q, 0.0, r + q});
    }

    public QRItem(LTDModel ltd, double[] parameters) {
        this(ltd, new PolicyData("QR", parameters));
    }

    public QRItem(LTDModel ltd, PolicyData policy) {
        super(ltd, policy);
        setReorderQuantity(policy.reorderQuantity);
        setReorderPoint(policy.reorderPoint);

    }

    //<editor-fold defaultstate="collapsed" desc="Getters and Setters for (r, Q)">
    @Override
    public double getReorderPoint() {
        return this.r;
    }

    @Override
    public double getReorderQuantity() {
        return this.q;
    }

    @Override
    public void setReorderPoint(double r) {
        if (r < -q) {
            String message = String.format("The reorder quantity is %.16f, so the reorder point must be greater than %.16f. You gave %.16f.", q, -q, r);
            throw new IllegalArgumentException(message);
        }
        this.r = r;
    }

    @Override
    public void setReorderQuantity(double q) {
        this.q = q;
        setReorderPoint(this.r);
    }

    public static boolean checkReorderPoint(double r, double q) {
        if (r < -q) {
            return false;
        }
        return true;
    }

    @Override
    public double getBaseStockLevel() {
        return this.getPolicy().orderUpToLevel;
    }

    @Override
    public void setBaseStockLevel(double s) {
        this.setReorderPoint(s - 1);
        this.setReorderQuantity(1);
    }

//</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="QR policy implementation of CorePerformanceIfc methods">
    @Override
    public double getExpectedAmountBackordered() {
        double g2r = ltd.secondOrderLossFunction(r);
        double g2rQ = ltd.getLTDModel().secondOrderLossFunction(r + q);
        return (g2r - g2rQ) / q;
    }

    @Override
    public double getExpectedInventoryOnHand() {
        double continuity = ltd.getContinuityCorrection();
        double mltd = ltd.getMean(); // mean demand during lead time
        // mean demand during lead time
        double b = getExpectedAmountBackordered(); // expected number of back orders
        // expected number of back orders
        double invL = 0.5 * (q + continuity) + r - mltd + b;
        return invL;
    }

    @Override
    public double getExpectedOrderSize() {
        return q;
    }

    @Override
    public double getExpectedReadyRate() {
        double g1r = ltd.firstOrderLossFunction(r);
        double g1rQ = ltd.firstOrderLossFunction(r + q);
        return 1.0 - ((g1r - g1rQ) / q);
    }

    @Override
    public double getExpectedSafetyStock() {
        return r - ltd.getMean();
    }

    @Override
    public double getProbNoStockoutDuringLeadtime() {
        return ltd.cdf(r);
    }
//</editor-fold>

    @Override
    public PolicyData getPolicy() {
        double[] parameters = {r, q, 0.0, r + q};
        return new PolicyData("QR", parameters);
    }

    @Override
    public void setPolicy(PolicyData policy) {
        this.r = policy.reorderPoint;
        this.q = policy.reorderQuantity;
    }

    /*
     * Only 1 level down: that is, the LTDModel object is reused (passed by reference). So is the CostData object, but it's immutable. The policy parameters (r, Q) are passed by value.
     */
    @Override
    public QRItem newInstance() {
        return new QRItem(this.getLTDModel(), this.getReorderPoint(),
                this.getReorderQuantity());
    }

    //<editor-fold defaultstate="collapsed" desc="Remains of a first attempt at impementing opt. algorithms.">
//    /**
//     * Implements the Strategy pattern. If no service level is specified or if
//     * the service level is not binding, then the unconstrained square-root
//     * algorithms from Rosling (1999) are used. For constrained problems, the
//     * Agrawal and Seshadri (2000) algorithm is used in the discrete case and
//     * Rosling (1999)'s Lagrangian square-root method is used in the continuous
//     * case.
//     *
//     * @return a PolicyData
//     */
//    public PolicyData optimize(OptimizationParameters param) throws NonConverganceException {
//        double origQ = this.q;
//        double origR = this.r;
//        double tol = 0.1;
//
//        try {
//            if (this.criticalRatio() < param.serviceLevel) {
//                // unconstrained optimization methods go here.
//                if (this.ltd.getContinuityCorrection() >= 0.999) {
//                    this.unconstrainedRoslingDiscrete(tol);
//                } else {
//                    this.unconstrainedRoslingContinuous(tol);
//                }
//            } else {
//                //constrained opt goes here.
//                if (this.ltd.getContinuityCorrection() >= 0.999) {
//                    this.ASAlgorithm();
//                } else {
//                    this.constrainedRoslingContinuous(tol);
//                }
//
//            }
//        } catch (NonConverganceException e) {
//            this.q = origQ;
//            this.r = origR;
//            throw new NonConverganceException(e.getMessage());
//        }
//        return this.getPolicy();
//    }
//
//    private double unconstrainedRoslingDiscrete(double tolerance) throws NonConverganceException {
//        throw new UnsupportedOperationException("Not yet implemented");
//    }
//
//    private double unconstrainedRoslingContinuous(double tolerance) throws NonConverganceException {
//        return unconstrainedRoslingContinuous(0.1);
//    }
//
//    /**
//     * Using the A&S algorithm
//     *
//     * @param readyRate
//     * @return
//     */
////    public double constrainedOptimization(double readyRate) throws NonConverganceException {
////
////        double eoq = this.economicOrderQuantity();
////    }
//    private double qrInit(double readyRate) {
//
//        double eoq = this.economicOrderQuantity();
//        this.setReorderPoint(eoq);
//        this.setReorderQuantity(eoq);
//
//        double lb = 1.0;
//        double ub = eoq;
//
//        while (this.getExpectedReadyRate() < readyRate) {
//            lb = ub;
//            ub = ub * 2;
//            this.setReorderPoint(ub);
//            this.setReorderQuantity(ub);
//        }
//
//        double tol = 0.0001;
//
//        // Yr. basic gradient descent bisection search
//        int n = 1 + (int) ((Math.log(ub - lb) - Math.log(tol)) / Math.log(2));
//        for (int i = 0; i < n; i++) {
//            double mid = (lb + ub) / 2;
//            double gradient = (ltd.firstOrderLossFunction(mid) - ltd.firstOrderLossFunction(2 * mid)) / (mid * mid)
//                    + ltd.cdf(mid, 2 * mid) / mid;
//            if (gradient > 0) { // lower half of interval
//                ub = mid;
//            } else if (gradient < 0) { //upper half of interval
//                lb = mid;
//            } else { // gradient = 0 so we've found minimum.
//                return mid;
//            }
//        }
//        return lb;
//    }
//
//    private double findRnContinuousRosling(double Qn) {
//        throw new UnsupportedOperationException("Not yet implemented");
//    }
//
//    private void ASAlgorithm() throws NonConverganceException {
//        throw new UnsupportedOperationException("Not yet implemented");
//    }
//
//    private void constrainedRoslingContinuous(double tol) throws NonConverganceException {
//        throw new UnsupportedOperationException("Not yet implemented");
//    }
//</editor-fold>
    public static void main(String[] args) {
    }
}
