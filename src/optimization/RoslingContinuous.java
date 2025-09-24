/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.SKU;
import ltd.LTDModel;
import ltd.LTDModelData;
import ltd.LTDModelFactory;

/**
 * Rosling's algorithm for the continuous case. The fastest one we've got.
 *
 * @author julianabright
 */
public class RoslingContinuous extends QRIterativeProcess {

    protected double rPrev;
    protected double Qprev;
    protected double Cprev;
    private LTDModel orignalLTD;

    public RoslingContinuous(String name) {
        this(name, DEFAULT_TOLERANCE);
    }

    public RoslingContinuous(String name, double eps) {
        super(name, eps);
    }

    @Override
    public String getAlgorithm() {
        return "RC";
    }

    @Override
    public long initialize(QROptimizationItem product) {
        QROptimizationItem myProduct = product;
        orignalLTD = product.getLTDModel();
        if (this.getClass().getName().equalsIgnoreCase("optimization.RoslingContinuous")) {
            if (orignalLTD.getRule().equalsIgnoreCase("EXP_HIGH")
                    || orignalLTD.getRule().equalsIgnoreCase("EXP_LOW")) {
                LTDModelData ltd2 = new LTDModelData("EXP_GAMMA",
                        orignalLTD.getZeroFrequency(),
                        orignalLTD.getDemandMean(),
                        orignalLTD.getDemandVariance(),
                        orignalLTD.getLeadtimeMean(),
                        orignalLTD.getLeadtimeVariance());
                LTDModelFactory factory = LTDModelFactory.getInstance();
                LTDModel smoothed = factory.ltdModel(ltd2);
                myProduct = new QROptimizationItem(
                        new SKU(smoothed, product.getPolicy(), product.getCostData()),
                        product.algorithm, product.tolerance);
            }
        }
        return super.initialize(product);
    }

    @Override
    protected void initializeIterations() {
        super.initializeIterations();
        item.setReorderQuantity(item.getQLowerBound());
        this.Qprev = -1;
    }

    @Override
    protected boolean hasNext() {
        double Q = getCurrentStep().getReorderQuantity();
//        if (this.myStepCounter % 100 == 0) {
//            double deltaQ = Q - Qprev;
//            double C = getCurrentStep().getReorderQuantity();
//            double deltaC = Cprev - C;
//            double relative = deltaC / Cprev;
//            double pauseHere = 0;
//        }
        return (Math.abs(Qprev - Q) > tol);
    }

    @Override
    protected QROptimizationItem next() {
        this.Qprev = getCurrentStep().getReorderQuantity();
        this.rPrev = getCurrentStep().getReorderPoint();
        this.Cprev = getCurrentStep().getExpectedTotalCost();
        return getCurrentStep();
    }

    @Override
    protected void runStep() {
        QROptimizationItem step = next();
        double rn = updateR();
        step.setReorderPoint(rn);
        double Qn = updateQ();
        step.setReorderQuantity(Qn);
    }

    protected double updateQ() {
        return item.squareRootFormula();
    }

    protected double updateR() {
        QROptimizationItem step = getCurrentStep();
        step.setQandR(step.getReorderQuantity());
        return step.getReorderPoint();
    }

    public double getTolerance() {
        return tol;
    }

    @Override
    protected void endIterations() {
        item.setLTDModel(orignalLTD);
        if (this.getClass().getName().equalsIgnoreCase("optimization.RoslingContinuous")) {
            if (orignalLTD.getRule().equalsIgnoreCase("EXP_HIGH")
                    || orignalLTD.getRule().equalsIgnoreCase("EXP_LOW")) {
                int rOpt = (int) item.getReorderPoint();
                int Qopt = (int) item.getReorderQuantity();
                int Q = Qopt;
                int r = rOpt;
                double cost = Double.MAX_VALUE;
                for (int i = -1; i < 2; i++) {
                    Q = Qopt + i;
                    for (int j = -1; j < 2; j++) {
                        r = rOpt + j;
                        item.setQandR(r, Q);
                        if (item.getExpectedTotalCost() < cost) {
                            rOpt = (int) item.getReorderPoint();
                            Qopt = (int) item.getReorderQuantity();
                            cost = item.getExpectedTotalCost();
                        }
                    }
                }
                item.setReorderPoint(rOpt);
                item.setReorderQuantity(Qopt);
            }
        }
        super.endIterations();
    }

    public static void main(String[] args) throws NonConverganceException {

        System.out.println("Rosling Continuous Square Root");
        // Example 6.1 Axsater p. 135:
        QROptimizationItem cd = axsaterExample("RC");

        RoslingContinuous solver = new RoslingContinuous("Axsater Ex", 0.0001);

        long initTime = solver.initialize(cd);
        QRResults results = solver.optimize();

        System.out.println("\nFinal Results:");
        System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
        System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());

    }
}