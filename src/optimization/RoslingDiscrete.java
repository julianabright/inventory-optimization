/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.CostData;
import inventory.QRItem;
import inventory.SKU;
import java.util.logging.Level;
import java.util.logging.Logger;
import ltd.LTDModel;
import ltd.LTDModelData;
import ltd.LTDModelFactory;
import optimization.QROptimizationItem;

/**
 * Rosling's algorithm for the discrete case with an exhaustive neighborhood
 * search substituted for the original phase 2. Spoken "Neighborhood Rosling".
 *
 * @author brightj
 */
public class RoslingDiscrete implements TestCaseIfc {

    public static QROptimizationItem zipkinExample(String algorithm) {
        // Example 6.5.2 Part A Zipkin p 224-225
        LTDModelData demand = new LTDModelData("POISSON", 3.6, 3.6, 0.5, 0);
        LTDModel process = LTDModelFactory.getInstance().ltdModel(demand);
        CostData cost = new CostData(0.15, 15, 1.75, 0.25);
        QRItem cdItem = new QRItem(process, 4, 2);
        SKU cdSKU = new SKU(cdItem, cost);
        System.out.println("Cost: " + cdSKU.getExpectedTotalCost());
        QROptimizationItem cd = new QROptimizationItem(cdSKU, algorithm);
        return cd;
    }

    public static QROptimizationItem zipkinExample2(String algorithm) {
        // New example to see how much is going on with updating rn
        System.out.println("");
        System.out.println("Example 2");
        LTDModelData demand = new LTDModelData("NEGATIVE_BINOMIAL", 1000, 1100, 1, 0);
        LTDModel process = LTDModelFactory.getInstance().ltdModel(demand);
        CostData cost = new CostData(10000, 1, 10, .001);
        QRItem cdItem = new QRItem(process, 4, 2);
        SKU cdSKU = new SKU(cdItem, cost);
        System.out.println("Cost: " + cdSKU.getExpectedTotalCost());
        QROptimizationItem cd = new QROptimizationItem(cdSKU, algorithm);
        return cd;
    }

    public static QROptimizationItem roslingDiscreteExample(String algorithm) {
        System.out.println("Example 3");
        // A test case that doesn't work. FedergruenZhengAlgorithm.java converges to
        // Q*=910, r*=427, and C(Q*, Q*)=1.257165. Other instances have much larger
        // differences in C(Q*, Q*) between algorithms.
        double L = 9.527927847;
        double meanLTD = 581.8392695;
        double varLTD = 70495.46364;
        LTDModelData demand = new LTDModelData("EXP_HIGH", meanLTD / L, varLTD / L, L, 0.0);
        double K = 3.585147979;
        double c = 1.789911045;
        double h = 0.001648125;
        double b = 0.007045335;
        CostData cost = new CostData(K, c, b, h);
        LTDModel process = LTDModelFactory.getInstance().ltdModel(demand);
        QRItem problems = new QRItem(process, 4, 2);
        SKU probSKU = new SKU(problems, cost);
        QROptimizationItem example = new QROptimizationItem(probSKU, algorithm);
        return example;
    }

    public static QROptimizationItem roslingDiscreteExample2(String algorithm) {
        System.out.println("Example 4");
        double L = 9.319519401;
        double meanLTD = 53950.764966;
        double varLTD = 448111530.054162;
        LTDModelData demand = new LTDModelData("EXP_HIGH", meanLTD / L, varLTD / L, L, 0.0);
        double K = 0.884926845;
        double c = 39.42713574;
        double h = 0.0333581;
        double b = 0.142816731;
        CostData cost = new CostData(K, c, b, h);
        LTDModel process = LTDModelFactory.getInstance().ltdModel(demand);
        QRItem problems = new QRItem(process, 4, 2);
        QROptimizationItem example = new QROptimizationItem(problems, cost, algorithm);
        return example;
    }
    private int runs = 0;
    public static double DEFAULT_TOLERANCE = 1.0E-4;
    protected QROptimizationItem item;
    protected double serviceLevel;
    protected double tol;
    protected String name;
    private static RoslingDiscretePhase1 phase1;
    private static NeighborhoodSearch phase2;
    private boolean initialized;
    protected double Qneighborhood = 5;
    protected double rNeighborhood = 5;

    public RoslingDiscrete(String name) {
        this(name, DEFAULT_TOLERANCE);
    }

    public RoslingDiscrete(String name, double eps) {
        this.name = name;
        this.tol = eps;
        if (phase1 == null) {
            phase1 = new RoslingDiscretePhase1(name + "_rdi", eps);
        } else {
            phase1.setName(name + "_rdi");
        }
        if (phase2 == null) {
            phase2 = new NeighborhoodSearch(name + "_rnbh", eps);
        } else {
            phase2.setName(name + "_rnbh");
        }
    }

    public String getAlgorithm() {
        return "NRD";
    }

    private void incrementRuns() {
        this.runs++;
    }

    @Override
    public long initialize(QROptimizationItem product) {
        long time = System.nanoTime();
        phase1.initialize(product);
        item = phase1.item;
        this.incrementRuns();
        initialized = true;
        time = System.nanoTime() - time;
        return time;
    }

    @Override
    public QRResults optimize() throws NonConverganceException, IllegalStateException {
        return this.optimize(item.criticalRatio());
    }

    @Override
    public QRResults optimize(double serviceLevel) throws NonConverganceException, IllegalStateException {
        if (!initialized) {
            throw new IllegalStateException("Solver hasn't been initialized.");
        }
        long time = System.nanoTime();
        this.serviceLevel = serviceLevel;
        initialized = false;
        QRResults phase1Results = phase1.optimize();
        long phase2Init = phase2.initialize(phase1Results.getProduct());
        phase2.setQNeighborhood(Qneighborhood);
        phase2.setrNeighborhood(rNeighborhood);
        QRResults phase2Results = phase2.optimize();
        item = phase2.getCurrentStep();
        long totalSolveTime = phase1Results.getSolveTime() + phase2Results.getSolveTime();
        long totalIterations = phase1Results.getIterations() + phase2Results.getIterations();
        return new QRResults(totalSolveTime, totalIterations, item, getAlgorithm());
    }

    public static void main(String[] args) throws NonConverganceException {
        QROptimizationItem cd = zipkinExample("RD");

        RoslingDiscrete solver = new RoslingDiscrete("zipkin_ex");
        long initTime = solver.initialize(cd);
        QRResults results = solver.optimize();

        System.out.println("\nFinal Results:");
        System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
        System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
        System.out.println("Iterations: " + results.getIterations());
        cd = zipkinExample2("RD");

        solver.initialize(cd);
        results = solver.optimize();

        System.out.println("\nFinal Results:");
        System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
        System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
        System.out.println("Iterations: " + results.getIterations());
        System.out.println("");

//        PrintWriter check = null;
//        try {
//            check = new PrintWriter("zipkin2_check.csv");
//            QRItem example = results.getProduct();
//            int Q = (int) example.getReorderQuantity();
//            int r = (int) example.getReorderPoint();
//            for (int i = r - 10; i <= r + 10; i++) {
//                check.print(", " + (i));
//            }
//            check.println();
//            for (int i = Q - 10; i <= Q + 10; i++) {
//                check.print(i);
//                example.setReorderQuantity(i);
//                for (int j = r - 5; j <= r + 5; j++) {
//                    example.setReorderPoint(j);
//                    check.print(", " + example.getExpectedTotalCost());
//                }
//                check.println();
////                if (i % 10 == 0) {
////                    System.out.print(i + " ");
////                }
//                System.out.println(Q + i);
//            }
//        } catch (FileNotFoundException ex) {
//            Logger.getLogger(RoslingDiscrete.class.getName()).log(Level.SEVERE, null, ex);
//        } finally {
//            check.close();
//        }
        System.out.println("");
        QROptimizationItem rdExample = roslingDiscreteExample("RD");
        try {
            System.out.println("Example 3");
            long time = solver.initialize(rdExample);
            results = solver.optimize();
            System.out.println("\nFinal Results:");
            System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
            System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
            System.out.println("Iterations: " + results.getIterations());
        } catch (NonConverganceException ex) {
            Logger.getLogger(RoslingDiscrete.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex);
        }
        System.out.println("");
        rdExample = roslingDiscreteExample2("RD");
//        check = null;
//        try {
        long time = solver.initialize(rdExample);
        results = solver.optimize();
//        problems = results.getProduct();
//            check = new PrintWriter("zipkin4_check.csv");
        System.out.println("\nFinal Results:");
        System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
        System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());
        System.out.println("Iterations: " + results.getIterations());
//            int Q = (int) problems.getReorderQuantity();
//            int r = (int) problems.getReorderPoint();
//            for (int i = r + 40; i <= r + 140; i++) {
//                check.print(", " + (i));
//            }
//            check.println();
//            for (int i = Q + 90; i <= Q + 200; i++) {
//                check.print((i));
//                problems.setReorderQuantity(i);
//                for (int j = r + 40; j <= r + 140; j++) {
//                    problems.setReorderPoint(j);
//                    check.print(", " + problems.getExpectedTotalCost());
//                }
//                check.println();
//                if (i % 10 == 0) {
//                    System.out.print(i + " ");
//                }
////                System.out.println(Q + i);
//            }
//        } catch (FileNotFoundException ex) {
//            Logger.getLogger(RoslingDiscrete.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (NonConverganceException ex) {
//            Logger.getLogger(RoslingDiscrete.class.getName()).log(Level.SEVERE, null, ex);
//            System.out.println(ex);
//        } finally {
//            check.close();
//        }
    }
}
