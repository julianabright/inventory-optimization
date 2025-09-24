/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.constrained;

import inventory.CostData;
import jsl.utilities.math.FunctionIfc;
import ltd.LTDModel;
import ltd.LTDModelData;
import ltd.LTDModelFactory;
import optimization.*;
import policy.PolicyData;

import java.util.Formatter;

/**
 * This class initializes an Agrawal and Seshadri algorithm. Specifically, the
 * class determines which of the intervals to search, including finding Ql,
 * which requires some fair amound of computation.
 *
 * @author julianabright
 */
public class AgrawalSeshadriDiscrete implements QRSetupIfc, ConstrainedOptimizationIfc {

    public static PolicyData max(PolicyData... policies) {
        PolicyData maxQ = policies[0];
        for (PolicyData policy : policies) {
            if (policy.reorderQuantity > maxQ.reorderQuantity) {
                maxQ = policy;
            }
        }
        return maxQ;
    }
    public static int DEFAULT_MAX_ITER = 1000;
    public static double DEFAULT_TOLERANCE = 1.0E-4;
    public static long MS_PER_HOUR = 3600 * 1000;
    protected double tolerance = 0.0001;
    protected QROptimizationItem item;
    protected FunctionIfc QrFinder = new FunctionIfc() {
        @Override
        public double fx(double x) {
            item.setQandR(x);
            return item.getReorderQuantity() - item.getReorderPoint();
        }
    };
    protected QForRFinder QGivenRFinder = new QForRFinder();
    protected DiscreteBisectionSearch discreteBisection = new DiscreteBisectionSearch();
    protected DichotomousQlSearch QlFinder = new DichotomousQlSearch();
    protected PolicyData EOQ;
    protected PolicyData Qr;
    protected PolicyData Ql;
    protected PolicyData Q0;
    protected PolicyData QMin;
    protected double QMax;
    protected PolicyData best;
    private boolean initialized;
    protected String name;
    protected String phases;
    protected String bestPhase;

    public AgrawalSeshadriDiscrete() {
        this(null);
    }

    public AgrawalSeshadriDiscrete(String name) {
        this.name = name;
    }

    @Override
    public long initialize(QROptimizationItem product) {
        long time = System.nanoTime();
        item = new QROptimizationItem(product, "ASD", tolerance);
        item.setConstrained();
        initialized = true;
        time = System.nanoTime() - time;
        return time;
    }

    public void setTolerance(double tolerance) {
        this.tolerance = tolerance;
    }

    @Override
    public OptimizationResults optimize(double serviceLevel) throws NonConverganceException {
        long time = System.nanoTime();
        item.setServiceLevel(serviceLevel);
        if (!initialized) {
            throw new IllegalStateException("Solver has not been initialized.");
        }
        long iterations = run();
        item.setQandR(best.reorderPoint, best.reorderQuantity);
        initialized = false;
        time = System.nanoTime() - time;
        OptimizationResults results = new QRResults(time, iterations, item, "ASD");
        return results;
    }

    protected long run() throws IllegalArgumentException, NonConverganceException {
        phases = "I";
        long iterations = 1;
        item.setQandR(1);
        QMin = item.getPolicy();
        best = QMin;
        iterations += this.findEOQBound();
        iterations += this.findQr();
        iterations += this.findQ0();
        iterations += this.findQl();
        iterations += this.findQMin();
        this.findQMax();
        if (isDisjointSearches()) {
            double Q = QMin.reorderQuantity;
            iterations += QSearch(Q, 4 * Q, "Q+");
            iterations += QSearch(Q0.reorderQuantity, QMax, "-");
        } else {
            iterations += QSearch(QMin.reorderQuantity, QMax, "Q+");
        }
        return iterations;
    }

    /**
     *
     * @return Number of iterations (evaluations of r(Q))
     */
    protected int findEOQBound() {
        double eoq = item.economicOrderQuantity();
        double discreteEOQ = Math.max((int) eoq, 1);
        item.setQandR(discreteEOQ);
        EOQ = item.getPolicy();
        return 1;
    }

    protected long findQr() {
        long iterations = 0;
        item.setQandR(EOQ.reorderQuantity, EOQ.reorderPoint);
        if (EOQ.reorderPoint <= EOQ.reorderQuantity) {
            Qr = EOQ;
        } else {
            int Q = (int) (EOQ.reorderQuantity + tolerance);
            double QrValue;
            try {
                QrValue = discreteBisection.findRoot(QrFinder, Q);
                iterations = discreteBisection.getNumberStepsCompleted() + 1;
                item.setQandR(QrValue);
                Qr = item.getPolicy();
            } catch (IllegalArgumentException ex) {
                Qr = EOQ;
            } catch (NonConverganceException ex) {
                iterations = discreteBisection.getNumberStepsCompleted();
                Qr = EOQ;
            }
        }
        return iterations;
    }

    protected long findQ0() throws IllegalArgumentException, NonConverganceException {
        QGivenRFinder.setTarget(0);
        item.setQandR(Qr.reorderQuantity);
        long iterations = 1;
        if ((int) (item.getReorderPoint() + tolerance) > 0) {
            double Q = discreteBisection.findRoot(QGivenRFinder, (int) Qr.reorderQuantity);
            iterations += discreteBisection.getNumberStepsCompleted();
            item.setQandR(0, Q);
        }
        Q0 = item.getPolicy();
        return iterations;
    }

    protected long findQl() {
        QlFinder.initialize(item, Q0.reorderQuantity);
        QlFinder.run();
        Ql = QlFinder.getCurrentStep().getPolicy();
        return QlFinder.getNumberStepsCompleted();
    }

    protected long findQMin() {
        double Q = 1;
        long iterations = 0;
        if (Qr.reorderQuantity > Math.max(EOQ.reorderQuantity, Ql.reorderQuantity)) {
            if (Math.min(EOQ.reorderPoint, Ql.reorderPoint) > 2 * Qr.reorderPoint) {
                item.setQandR(Q);
                if (item.getReorderPoint() > 2 * Qr.reorderPoint) {
                    QGivenRFinder.setTarget(2 * Qr.reorderPoint);
                    Q = discreteBisection.findRoot(QGivenRFinder, 1, (int) (Qr.reorderQuantity + tolerance));
                    iterations += discreteBisection.getNumberStepsCompleted();
                    item.setQandR(Q);
                    iterations++;
                    QMin = item.getPolicy();
                }
            } else {
                QMin = max(EOQ, Ql);
            }
        } else {
            QMin = max(EOQ, Ql);
        }
        return iterations;
    }

    protected boolean isDisjointSearches() {
        PolicyData rqStart = max(EOQ, Ql, Qr);
        return (4 * rqStart.reorderQuantity < Q0.reorderQuantity - 1);
    }

    protected double findQMax() {
        if (item.getServiceLevel() < 0.625) {
            double LTDMean = item.getLTDModel().getMean();
            if (Q0.reorderQuantity <= LTDMean / 4) {
                QMax = 4 * Q0.reorderQuantity;
            } else if (Q0.reorderQuantity <= 4 * LTDMean) {
                QMax = 16 * LTDMean;
            } else {
                QMax = 4 * Q0.reorderQuantity;
            }
        } else {
            QMax = 4 * Q0.reorderQuantity;
        }
        return QMax;
    }
//    protected double findQMax() {
//        PolicyData rqStart = max(EOQ, Ql, Qr);
//        if (4 * rqStart.reorderQuantity < Q0.reorderQuantity - 1) {
//            return 4 * rqStart.reorderQuantity;
//        } else {
//            return 4 * Q0.reorderQuantity;
//        }
//    }

    protected int QSearch(double lower, double upper, String phase) {
        item.setQandR(best.reorderPoint, best.reorderQuantity);
        double bestCost = item.getAgrawalSeshadriCost();
        for (int Q = (int) lower; Q <= (int) upper; Q++) {
            double cost = item.getAgrawalSeshadriCost(Q);
            if (cost < bestCost) {
                best = item.getPolicy();
                bestCost = cost;
                bestPhase = phase;
            }
        }
        return (int) upper - (int) lower;
    }

    public String getPhases() {
        return phases;
    }

    public String getBestPhase() {
        return bestPhase;
    }

    public String getAlgorithm() {
        return "ASD";
    }

    public static String headers() {
        return ", r(EOQ), EOQ, r(Qr), Qr, r(Ql), Ql, r(Q0), Q0, Svc, Intervals, OptPhase";
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        Formatter formatter = new Formatter(sb);
        formatter.format(", %f, %f, %f, %f, %f, %f, %f, %f, %f, %s, %s",
                EOQ.reorderPoint,
                EOQ.reorderQuantity,
                Qr.reorderPoint,
                Qr.reorderQuantity,
                Ql.reorderPoint,
                Ql.reorderQuantity,
                Q0.reorderPoint,
                Q0.reorderQuantity,
                item.getServiceLevel(),
                phases,
                bestPhase);
        return sb.toString();
    }

    protected class QForRFinder implements FunctionIfc {

        protected double target = 0;

        public QForRFinder() {
            this(0);
        }

        public QForRFinder(double r) {
            this.target = r;
        }

        @Override
        public double fx(double x) {
            item.setQandR(x);
            return (this.getTarget() - item.getReorderPoint());
        }

        /**
         * @return the target
         */
        public double getTarget() {
            return this.target;
        }

        /**
         * @param target the target to set
         */
        public void setTarget(double target) {
            this.target = target;
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws NonConverganceException {
        double muD = 1.266674;
        double varD = 3.90542;
        double muL = 10.5271;
        double varL = 0;
        double p0 = 0;

        LTDModelData ltdData = new LTDModelData("ZMADREXT", muD, varD, muL, varL);
        LTDModel ltd = LTDModelFactory.getInstance().ltdModel(ltdData);

        double K = 4.768749;
        double c = 265.6748;
        double h = 0.2279391;
        double b = 0.2071053;
        double svc = 0.9;

        CostData costs = new CostData(K, c, b, h);
        PolicyData policy = new PolicyData(0, 1);
        QROptimizationItem product = new QROptimizationItem(ltd, policy, costs,
                "ASD", svc, QRIterativeProcess.DEFAULT_TOLERANCE);

        AgrawalSeshadriDiscrete solver = new AgrawalSeshadriDiscrete();
        long initTime = solver.initialize(product);
        long time = System.nanoTime();
        OptimizationResults results = solver.optimize(svc);
        time = System.nanoTime() - time;

        System.out.println("Results");
        System.out.println(QRResults.headers());
        System.out.println(results);
        System.out.println("Solve as measured outside: " + time);
    }
}
