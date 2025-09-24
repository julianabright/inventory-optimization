/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.CostData;
import inventory.QRItem;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.logging.Level;
import java.util.logging.Logger;
import ltd.LTDModel;
import ltd.LTDModelData;
import ltd.LTDModelFactory;

/**
 * Rosling's algorithm, implemented directly from his paper. Phase 2 is a
 * neighborhood search in R = Q + r.
 *
 * @author brightj
 */
public class RoslingDiscretePaper extends RoslingContinuous {

    protected boolean phase1 = true;
//    protected double cR; //C(rn + Qn), end phase 1
//    protected double CrnPrev; //C(r(n-1)) = C(rn + 1), in phase 2

    public RoslingDiscretePaper(String name) {
        this(name, DEFAULT_TOLERANCE);
    }

    public RoslingDiscretePaper(String name, double eps) {
        super(name, eps);
    }

    @Override
    protected void initializeIterations() {
        super.initializeIterations();
        phase1 = true;
        int Q = (int) item.getReorderQuantity();
        item.setReorderQuantity(Q);
    }

    /**
     * Phase 1 convergence criterion: r<sub>n</sub> == r<sub>n-1</sub> and
     * Q<sub>n</sub> == Q<sub>n-1</sub>. Alternately, has code (commented out)
     * for using |C(rn, Qn) - C(r<sub>n-1</sub>, Q<sub>n-1</sub>)| &lt; tol.
     *
     * Comes from Rosling's usage of R = r + Q.
     *
     * @return
     */
    protected boolean hasNextR() {
        boolean newQ = super.hasNext();
        double r = getCurrentStep().getReorderPoint();
        boolean newR = Math.abs(rPrev - r) > tol;
        return (newQ || newR);
//        Alternate Stopping Criterion (Phase 1):
//        double cost = getCurrentStep().getExpectedTotalCost();
//        boolean costConverged = Math.abs(Cprev - cost) > tol;
//        return costConverged;
    }

    @Override
    protected boolean hasNext() {
        return phase1 || canImprove();
    }

//    @Override
//    protected NFZItem next() {
//        NFZItem step = super.next();
//        //Setup for phase 2
////        if (phase1 && !hasNextR()) {
////            phase1 = false;
////        }
//        return step;
//    }
    @Override
    protected void runStep() {
        if (isPhase1()) {
            // Phase 1. Probably more elegant to have 2 iterative processes,
            // but then I'd have issues with reporting.
            //
            // I've stuck the code to deal with integerizing rn, Qn formulae in
            // updateR() and updateQ(), which were provided as hooks for the purpose.
            super.runStep();
            phase1 = hasNextR();
            if (!isPhase1()) {
//                NFZItem step = getCurrentStep();
//                System.out.println("\nPhase 1 Results:");
//                System.out.println("(Q, r) = (" + step.getReorderQuantity() + ", " + step.getReorderPoint() + ")");
//                System.out.println("Cost: " + step.getExpectedTotalCost());
//                System.out.println("Iterations: " + getNumberStepsCompleted());
            }
        } else {
            // Phase 2:
            QROptimizationItem step = next();
            double r = step.getReorderPoint();
            double Q = step.getReorderQuantity();
            step.setQandR(r - 1, Q + 1);
        }
    }

    /**
     * So upon rereading, I think I misinterpreted Rosling's addendum. So here's
     * a better version. We make sure to reset r and Q back to their original
     * values at the end, to prevent side effects.
     *
     * @return true if optimality conditions aren't met (see Rosling's addendum
     * page 10 and discussion above. He cites FZ 1992.
     *
     */
    protected boolean canImprove() {
        QROptimizationItem step = getCurrentStep();

        double cost = step.getExpectedTotalCost();
        double r = step.getReorderPoint();
        double Q = step.getReorderQuantity();
        step.setQandR(r - 1, Q + 1);
        double newCost = step.getExpectedTotalCost();
        step.setQandR(r, Q);
        return (newCost < cost);
    }

//    @Override
//    protected double updateR() {
//        double rn = super.updateR();
//        int r = (int) rn;
//        while (rUpdate.value(r + 1) <= 0) {
//            r++;
//            double omega = getCurrentStep().criticalRatio();
//            double c = getCurrentStep().getExpectedTotalCost();
//            double rr = getCurrentStep().getExpectedReadyRate();
////            System.out.print("r : " + r + ", " + "");
//            double pause = 0;
//        }
//        System.out.println("");
//        return r;
//    }
//    @Override
//    protected double updateR() {
//        double rn = super.updateR();
//        QROptimizationItem step = getCurrentStep();
//        step.discretizeRGivenQ();
//        return step.getReorderPoint();
//    }
    @Override
    protected double updateQ() {
        double Qn = super.updateQ();
        double squareQTest = Qn * Qn;
        int Q = 1 + (int) Qn;
        while (Q * (Q - 1) >= squareQTest) {
            Q--;
//            System.out.println("Qn: " + Q);
        }
        return Q;
    }

    /**
     * @return the phase1
     */
    public boolean isPhase1() {
        return phase1;
    }

    @Override
    public String getAlgorithm() {
        return "RDP";
    }

    public static void main(String[] args) throws NonConverganceException {

        String algorithm = "RDP";
        // Example 6.5.2 Part A Zipkin p 224-225
        QROptimizationItem example = RoslingDiscrete.zipkinExample(algorithm);

        RoslingDiscretePaper solver = new RoslingDiscretePaper("zipkin_ex");
        long initTime = solver.initialize(example);
        QRResults results = solver.optimize();

        System.out.println("\nFinal Results:");
        System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
        System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
        System.out.println("Iterations: " + results.getIterations());

        // New example to see how much is going on with updating rn
        System.out.println("");
        System.out.println("Example 2");
        example = RoslingDiscrete.zipkinExample2(algorithm);

        solver.initialize(example);
        results = solver.optimize();

        System.out.println("\nFinal Results:");
        System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
        System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
        System.out.println("Iterations: " + results.getIterations());
        System.out.println("");

        PrintWriter check = null;
        try {
            check = new PrintWriter("zipkin2_check.csv");
            QROptimizationItem item = results.getProduct();
            int Q = (int) item.getReorderQuantity();
            int r = (int) item.getReorderPoint();
            for (int i = r - 10; i <= r + 10; i++) {
                check.print(", " + (i));
            }
            check.println();
            for (int i = Q - 10; i <= Q + 10; i++) {
                check.print(i);
                item.setReorderQuantity(i);
                for (int j = r - 5; j <= r + 5; j++) {
                    item.setReorderPoint(j);
                    check.print(", " + item.getExpectedTotalCost());
                }
                check.println();
//                if (i % 10 == 0) {
//                    System.out.print(i + " ");
//                }
                System.out.println(Q + i);
            }
        } catch (FileNotFoundException ex) {
            Logger.getLogger(RoslingDiscretePaper.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            check.close();
        }
        System.out.println("");
        System.out.println("Example 3");
        // A test case that doesn't work. FedergruenZhengAlgorithm.java converges to
        // Q*=910, r*=427, and C(Q*, Q*)=1.257165. Other instances have much larger
        // differences in C(Q*, Q*) between algorithms.
        example = RoslingDiscrete.roslingDiscreteExample(algorithm);
        try {
            System.out.println("Example 3");
            long time = solver.initialize(example);
            results = solver.optimize();
            System.out.println("\nFinal Results:");
            System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
            System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
            System.out.println("Iterations: " + results.getIterations());
        } catch (NonConverganceException ex) {
            Logger.getLogger(RoslingDiscretePaper.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex);
        }
        System.out.println("");
        System.out.println("Example 4");
        example = RoslingDiscrete.roslingDiscreteExample2(algorithm);
        check = null;
        try {
            long time = solver.initialize(example);
            results = solver.optimize();
            QROptimizationItem problems = results.getProduct();
            check = new PrintWriter("zipkin4_check.csv");
            System.out.println("\nFinal Results:");
            System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
            System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
            System.out.println("Iterations: " + results.getIterations());
            int Q = (int) problems.getReorderQuantity();
            int r = (int) problems.getReorderPoint();
            for (int i = r + 40; i <= r + 140; i++) {
                check.print(", " + (i));
            }
            check.println();
            for (int i = Q + 90; i <= Q + 200; i++) {
                check.print((i));
                problems.setReorderQuantity(i);
                for (int j = r + 40; j <= r + 140; j++) {
                    problems.setReorderPoint(j);
                    check.print(", " + problems.getExpectedTotalCost());
                }
                check.println();
                if (i % 10 == 0) {
                    System.out.print(i + " ");
                }
//                System.out.println(Q + i);
            }
        } catch (FileNotFoundException ex) {
            Logger.getLogger(RoslingDiscretePaper.class.getName()).log(Level.SEVERE, null, ex);
        } catch (NonConverganceException ex) {
            Logger.getLogger(RoslingDiscretePaper.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex);
        } finally {
            check.close();
        }
    }
}
