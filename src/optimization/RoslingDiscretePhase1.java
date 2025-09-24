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
 * Discrete counterpart of Rosling Continuous. Corresponds to phase 1 in his
 * report.
 *
 * @author brightj
 */
public class RoslingDiscretePhase1 extends RoslingContinuous {

    public RoslingDiscretePhase1(String name) {
        this(name, DEFAULT_TOLERANCE);
    }

    public RoslingDiscretePhase1(String name, double eps) {
        super(name, eps);
    }

    @Override
    protected void initializeIterations() {
        super.initializeIterations();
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
    @Override
    protected boolean hasNext() {
        boolean newQ = super.hasNext();
        double r = getCurrentStep().getReorderPoint();
        boolean newR = Math.abs(rPrev - r) > tol;
        return (newQ || newR);
//        Alternate Stopping Criterion (Phase 1):
//        double cost = getCurrentStep().getExpectedTotalCost();
//        boolean costConverged = Math.abs(Cprev - cost) > tol;
//        return costConverged;
    }

//    @Override
//    protected double updateR() {
//        double rn = super.updateR();
//        getCurrentStep().discretizeRGivenQ();
//        return getCurrentStep().getReorderPoint();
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

    @Override
    public String getAlgorithm() {
        return "RDP1";
    }

    public static void main(String[] args) throws NonConverganceException {

        String algorithm = "RDPhase1";
        // Example 6.5.2 Part A Zipkin p 224-225
        QROptimizationItem item = RoslingDiscrete.zipkinExample(algorithm);

        RoslingDiscretePhase1 solver = new RoslingDiscretePhase1("zipkin_ex");
        long initTime = solver.initialize(item);
        QRResults results = solver.optimize();

        System.out.println("\nFinal Results:");
        System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
        System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
        System.out.println("Iterations: " + results.getIterations());

        // New example to see how much is going on with updating rn
        System.out.println("");
        item = RoslingDiscrete.zipkinExample2(algorithm);
        solver.initialize(item);
        results = solver.optimize();

        System.out.println("\nFinal Results:");
        System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
        System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
        System.out.println("Iterations: " + results.getIterations());
        System.out.println("");

        PrintWriter check = null;
        try {
            check = new PrintWriter("zipkin2_check.csv");
            QROptimizationItem example = results.getProduct();
            int Q = (int) example.getReorderQuantity();
            int r = (int) example.getReorderPoint();
            for (int i = r - 10; i <= r + 10; i++) {
                check.print(", " + (i));
            }
            check.println();
            for (int i = Q - 10; i <= Q + 10; i++) {
                check.print(i);
                example.setReorderQuantity(i);
                for (int j = r - 5; j <= r + 5; j++) {
                    example.setReorderPoint(j);
                    check.print(", " + example.getExpectedTotalCost());
                }
                check.println();
//                if (i % 10 == 0) {
//                    System.out.print(i + " ");
//                }
                System.out.println(Q + i);
            }
        } catch (FileNotFoundException ex) {
            Logger.getLogger(RoslingDiscretePhase1.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            check.close();
        }
        System.out.println("");
        System.out.println("Example 3");
        // A test case that doesn't work. FedergruenZhengAlgorithm.java converges to
        // Q*=910, r*=427, and C(Q*, Q*)=1.257165. Other instances have much larger
        // differences in C(Q*, Q*) between algorithms.
        item = RoslingDiscrete.roslingDiscreteExample(algorithm);
        try {
            System.out.println("Example 3");
            long time = solver.initialize(item);
            results = solver.optimize();
            System.out.println("\nFinal Results:");
            System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
            System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
            System.out.println("Iterations: " + results.getIterations());
        } catch (NonConverganceException ex) {
            Logger.getLogger(RoslingDiscretePhase1.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex);
        }
        System.out.println("");
        item = RoslingDiscrete.roslingDiscreteExample2(algorithm);
        check = null;
        try {
            long time = solver.initialize(item);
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
            Logger.getLogger(RoslingDiscretePhase1.class.getName()).log(Level.SEVERE, null, ex);
        } catch (NonConverganceException ex) {
            Logger.getLogger(RoslingDiscretePhase1.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex);
        } finally {
            check.close();
        }
    }
}
