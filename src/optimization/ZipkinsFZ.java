/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

/**
 * This is FZ's algorithm straight out of Zipkin. It is more numerically stable
 * than the version in FZ's paper -- mainly due to lower rounding error, I think
 * we decided.
 *
 * @author julianabright
 */
public class ZipkinsFZ extends QRIterativeProcess {

    public ZipkinsFZ(String name) {
        super(name);
    }

    @Override
    protected void initializeIterations() {
        myCurrentStep = item;
        double Q = Math.floor(myCurrentStep.getQLowerBound());
        if (Q <= 1.0) {
            myCurrentStep.setReorderQuantity(1.0);
            myCurrentStep.initializeR();
        } else {
            myCurrentStep.setQandR(Q);
        }
        super.initializeIterations();
    }

    @Override
    protected boolean hasNext() {
        boolean cR = myCurrentStep.getExpectedTotalCost() > myCurrentStep.getLowerMarginalCost();
        boolean cQr = myCurrentStep.getExpectedTotalCost() > myCurrentStep.getUpperMarginalCost();
        return (cR || cQr);
    }

    @Override
    protected QROptimizationItem next() {
        return myCurrentStep;
    }

    @Override
    protected void runStep() {
        double cR = myCurrentStep.getLowerMarginalCost();
        double cQr = myCurrentStep.getUpperMarginalCost();
        double r = myCurrentStep.getReorderPoint();
        double Q = myCurrentStep.getReorderQuantity();
        myCurrentStep.setReorderQuantity(Q + 1);
        if (cR <= cQr) {
            myCurrentStep.setReorderPoint(r - 1);
        }
//        if (this.myStepCounter % 100 == 1) {
//            double C = myCurrentStep.getExpectedTotalCost();
//            double rNext = myCurrentStep.getReorderPoint();
//            double Qnext = myCurrentStep.getReorderQuantity();
//        }
    }

    @Override
    public String getAlgorithm() {
        return "ZFZ";
    }
}
