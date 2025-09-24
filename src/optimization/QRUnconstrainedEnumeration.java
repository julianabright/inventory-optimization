/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.BaseStockItem;
import inventory.CostData;
import inventory.QRItem;
import inventory.SKU;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.LinkedList;
import java.util.List;
import ltd.LTDModel;
import optimization.BaseStockMethods;
import optimization.NonConverganceException;
import optimization.QRResults;
import optimization.TestCaseIfc;
import optimization.UnconstrainedOptimizationIfc;
import policy.PolicyData;

/**
 * These are old implementations of the optimization algorithms. Not yet deleted
 * because I may still try to salvage code from the constrained classes.
 *
 * This class is still being used as the standard of comparison for low-variance
 * test cases in the computational experiment ("UE").
 *
 * @author julianabright
 */
public class QRUnconstrainedEnumeration implements UnconstrainedOptimizationIfc, TestCaseIfc {

    protected double b;
    protected double h;
    protected double k;
    protected LTDModel ltd;
    protected double muD;
    protected double criticalRatio;
    protected SKU base;
    protected BaseStockMethods solver;
    protected QROptimizationItem item;
    protected double qLB;
    protected double EOQ;
    protected Iteration best;
    protected List<Iteration> iterations;
    protected int number = 0;
    protected String name;
    protected File folder;

    public QRUnconstrainedEnumeration() {
        solver = new BaseStockMethods();
    }

    public void setName(String name) {
        this.name = name;
    }

    public void makeDirectory(String dirName) {
        File f = new File(dirName);
        f.mkdir();
        folder = f;
    }

    protected double getTotalCost(double q, double r) {
        setPolicy(r, q);
        return this.item.getExpectedTotalCost();
    }

    @Override
    public long initialize(QROptimizationItem product) {
        number++;
        long time = System.nanoTime();
        iterations = new LinkedList<Iteration>();
        best = null;
        CostData costs = product.getCostData();
        k = costs.orderingCost;
        b = costs.backorderCost;
        h = costs.holdingCost;
        ltd = product.getLTDModel();
        criticalRatio = product.criticalRatio();
        muD = ltd.getDemandMean();
        BaseStockItem baseItem = new BaseStockItem(ltd, 1);
        base = new SKU(baseItem, costs);
        item = product.newInstance();
        qLB = item.getQLowerBound();
        EOQ = product.economicOrderQuantity();
        time = System.nanoTime() - time;
        return time;
    }

    protected double getReadyRate(double q, double r) {
        setPolicy(r, q);
        return item.getExpectedReadyRate();
    }

    /**
     * Based on bounds from Zipkin ch. 6, theorem 6.5.1. Note that the upper
     * bound is really loose. We start at Q<sub>LB</sub> and go up to the upper
     * bound defined in eq. 6.5.6. r is enumerated from -Q until it has
     * increased 10 times.
     *
     * @return
     * @throws NonConverganceException
     */
    @Override
    public QRResults optimize() throws NonConverganceException {
        long time = System.nanoTime();
        int maxIncreases = 10;
        double sopt = ltd.invCDF(criticalRatio);
        int rMax = (int) Math.ceil(sopt);

        double squareMaximalApprox = ltd.getVariance() / (criticalRatio * (1 - criticalRatio));
        double qUB = Math.sqrt(qLB * qLB + squareMaximalApprox);

        int qMin = (int) qLB;
        if (qMin < 1) {
            qMin = 1;
        }
        int qMax = (int) Math.ceil(qUB);
        Iteration prevIteration = new Iteration(qMin, -qMin);
        best = prevIteration;

        try {
            File f = new File(folder, name + number + ".csv");
            PrintWriter output = new PrintWriter(f);
            output.println(qLB + ", " + qUB);
            output.println();
            printHeaders(output, qMax, rMax);
            for (int Q = qMin; Q <= qMax; Q++) {
                int nIncreases = 0;
                double r = -Q;
                startRow(Q, qMax - Q, output);
                while ((nIncreases < maxIncreases) && (r <= rMax)) {
                    Iteration iter = new Iteration(Q, r);
                    printIteration(Q, r, output);
                    if (getTotalCost(Q, r) < best.cost) {
                        best = iter;
                    }
                    if (getTotalCost(Q, r) > prevIteration.cost) {
                        nIncreases++;
                    }
                    iterations.add(iter);
                    prevIteration = iter;
                    r++;
                }
                output.println("");
            }
            output.close();
        } catch (FileNotFoundException e) {
            System.out.println(e);
        }
        time = System.nanoTime() - time;
        setPolicy(best.Q, best.r);
        return new QRResults(time, iterations.size(), item, toString());
    }

    protected void printIteration(double Q, double r, PrintWriter output) {
        setPolicy(r, Q);
        double c = item.getExpectedTotalCost();
        output.format(", %.16f", c);
    }

    private void startRow(int Q, int spaces, PrintWriter output) {
        output.print(Q);
        for (int i = 0; i < spaces; i++) {
            output.print(",");
        }
    }

    @Override
    public String toString() {
        return "UE";
    }

    protected void printHeaders(PrintWriter output, int qMax, int rMax) {
        output.print("Q");
        for (int i = -qMax; i <= rMax; i++) {
            output.print(", " + i);
        }
        output.println();
    }

    @Override
    public QRResults optimize(double serviceLevel) throws NonConverganceException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setPolicy(double r, double q) {
        PolicyData policy = new PolicyData(r, q);
        item.setPolicy(policy);
    }

    public class Iteration {

        public final double Q;
        public final double r;
        public final double cost;
        public final double readyRate;
        public final long createTime;

        public Iteration(double Q, double r) {
            createTime = System.nanoTime();
            this.Q = Q;
            this.r = r;
            this.cost = getTotalCost(Q, r);
            this.readyRate = getReadyRate(Q, r);
        }

        public String headers() {
            return "Q, r, C(Q, r), RR(Q, r), t (ns)";
        }

        @Override
        public String toString() {
            long time = System.nanoTime() - createTime;
            return Q + ", " + r + ", " + cost + ", " + readyRate + ", " + time;
        }
    }
}
