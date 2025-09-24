/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.CostData;
import inventory.QRItem;
import inventory.SKU;
import jsl.modeling.IterativeProcess;
import ltd.LTDModel;
import ltd.LTDModelData;
import ltd.LTDModelFactory;
import org.apache.commons.math3.analysis.UnivariateFunction;

/**
 * Base class for (r, Q) optimization algorithms (constrained and not)
 *
 * @author julianabright
 */
public abstract class QRIterativeProcess extends IterativeProcess<QROptimizationItem>
        implements TestCaseIfc {

    public static int DEFAULT_MAX_ITER = 1000;

    /**
     * Example 6.1 Axsater p. 135: Setup is pulled out here to make it easier to
     * change the example as the code is refactored. This is the example used in
     * most of the main() methods of the optimization classes.
     *
     * @return Properly set-up QROptimization Item
     */
    public static QROptimizationItem axsaterExample(String algorithm) {
        LTDModelData demand = new LTDModelData("NORMAL", 50, 400, 4, 0);
        LTDModel process = LTDModelFactory.getInstance().ltdModel(demand);
        CostData cost = new CostData(100, 15, 20, 2);
        QRItem cdItem = new QRItem(process, 50, 1000);
        SKU cdSKU = new SKU(cdItem, cost);
        QROptimizationItem cd = new QROptimizationItem(cdSKU, algorithm);
        System.out.println("Cost: " + cdSKU.getExpectedTotalCost());
        return cd;
    }
    protected int runs = 0;
    public static double DEFAULT_TOLERANCE = 1.0E-4;
    public static long MS_PER_HOUR = 3600 * 1000;
    protected QROptimizationItem item;
    protected double serviceLevel;
    protected int maxIter = 1000;
    protected double tol;
    protected boolean initialized = false;

    public QRIterativeProcess(String name) {
        this(name, DEFAULT_TOLERANCE);
    }

    public QRIterativeProcess(String name, double tolerance) {
        super(name);
        this.tol = tolerance;
        this.setMaximumExecutionTime(1 * MS_PER_HOUR);
    }

    public QRResults getResults() {
        long time = getEndExecutionTime() - getBeginExecutionTime();
        return new QRResults(time, getNumberStepsCompleted(), item, getAlgorithm());
    }

    @Override
    public long initialize(QROptimizationItem product) {
        long time = System.nanoTime();
        item = new QROptimizationItem(product, getAlgorithm(), tol);
        myCurrentStep = item;
        addLog();
        initialized = true;
        time = System.nanoTime() - time;
        return time;
    }

    public void setTolerance(double eps) {
        this.tol = eps;
    }

    public void setAlgorithmParameters(OptimizationParameters controls) {
        this.tol = controls.tolerance;
        this.setMaximumExecutionTime(controls.cpuTime);
        this.setMaxIter(controls.maxIterations);
    }

    public void resetAlgorithmParameters() {
        this.tol = DEFAULT_TOLERANCE;
        this.maxIter = DEFAULT_MAX_ITER;
        this.setMaximumExecutionTime(MS_PER_HOUR);
    }

    abstract public String getAlgorithm();

    @Override
    public QRResults optimize() throws NonConverganceException, IllegalStateException {
        return this.optimize(item.criticalRatio());
    }

    @Override
    public QRResults optimize(double serviceLevel) throws NonConverganceException, IllegalStateException {
        if (!initialized) {
            throw new IllegalStateException("Solver hasn't been initialized.");
        }
        this.incrementRuns();
        this.serviceLevel = serviceLevel;
        initialized = false;
        run();
        return getResults();
    }

    @Override
    protected void endIterations() {
        super.endIterations();
        deleteObservers();
    }

    protected void incrementRuns() {
        this.runs++;
    }

    public int getRuns() {
        return this.runs;
    }

    protected void addLog() {
//        ReportFactory logFactory = ReportFactory.getInstance();
//        AlgorithmCSVReport log = logFactory.makeReporter(getAlgorithm(),
//                getName(), getRuns());
//        this.addObserver(log);
    }

    /**
     * @return the maxIter
     */
    public int getMaxIter() {
        return maxIter;
    }

    /**
     * @param maxIter the maxIter to set
     */
    public void setMaxIter(int maxIter) {
        this.maxIter = maxIter;
    }

    /**
     * Function object used in rootfinding for r(Q). f(x) = RR(r, Q) - svc. In
     * unconstrained case, service level is critical ratio.
     */
    protected class RUpdater implements UnivariateFunction {

        @Override
        public double value(double x) {
            item.setReorderPoint(x);
            // NB: QRIterativeProcess.optimize() sets the
            // service level to the critical ratio, since that is the
            // optimal unconstrained service level. This way I can reuse
            // the code for Rosling's Lagrangian as well.
            return item.getExpectedReadyRate() - serviceLevel;
        }
    }
}
