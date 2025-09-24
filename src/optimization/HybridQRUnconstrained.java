/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

/**
 *
 * @author julianabright
 */
public class HybridQRUnconstrained implements TestCaseIfc {

    private int runs = 0;
    public static double DEFAULT_TOLERANCE = 1.0E-4;
    public static long DEFAULT_TIME = 1000;
    protected QROptimizationItem item;
    protected double serviceLevel;
    protected double tol;
    protected String name;
    private static ZipkinsFZ phase1a;
    private static RoslingContinuous phase1b;
    private static NeighborhoodSearch neighborhood;
    private boolean initialized;

    public HybridQRUnconstrained(String name) {
        this(name, DEFAULT_TOLERANCE);
    }

    public HybridQRUnconstrained(String name, double eps) {
        this.name = name;
        this.tol = eps;
        if (phase1a == null) {
            phase1a = new ZipkinsFZ(name + "_zfz");
            phase1a.setMaximumExecutionTime(DEFAULT_TIME);
        } else {
            phase1a.setName(name + "_zfz");
        }
        if (phase1b == null) {
            phase1b = new RoslingContinuous(name + "_rc", eps);
        } else {
            phase1b.setName(name + "_rc");
        }
        if (neighborhood == null) {
            neighborhood = new NeighborhoodSearch(name + "_rnbh", eps);
            neighborhood.setQNeighborhood(5);
            neighborhood.setrNeighborhood(5);
        } else {
            neighborhood.setName(name + "_rnbh");
        }
    }

    public String getAlgorithm() {
        return "HYBRID_UNCONSTRAINED";
    }

    private void incrementRuns() {
        this.runs++;
    }

    public void setAlgorithmParameters(OptimizationParameters controls){
        phase1a.setMaxIter(controls.maxIterations);
        phase1b.setMaxIter(controls.maxIterations);
        phase1a.setMaximumExecutionTime(controls.cpuTime);
        phase1b.setMaximumExecutionTime(controls.cpuTime);
        phase1a.setTolerance(tol);
        phase1b.setTolerance(tol);
    }

    public void resetAlgorithmParameters(){
        phase1a.resetAlgorithmParameters();
        phase1a.setMaximumExecutionTime(DEFAULT_TIME);
        phase1b.resetAlgorithmParameters();
    }


    @Override
    public long initialize(QROptimizationItem product) {
        long time = System.nanoTime();
        phase1a.initialize(product);
        item = phase1a.item;
        phase1b.initialize(product);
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
        QRResults phase1Results = phase1a.optimize();
        double Qnbh = 0.01 * phase1Results.getProduct().getReorderQuantity();
        double rNbh = 0.01 * Math.abs(phase1Results.getProduct().getReorderPoint());
        int Qwidth = Math.max(((int) Qnbh) / 2, 5);
        int rWidth = Math.max(((int) rNbh) / 2, 5);
        if (phase1a.getElapsedExecutionTime() > phase1a.getMaximumAllowedExecutionTime()) {
            phase1Results = phase1b.optimize(serviceLevel);
            Qwidth = 2;
            rWidth = 2;
        }
        int iter = (2 * Qwidth + 1) * (2 * rWidth + 1);
        long neighborhoodInit = neighborhood.initialize(phase1Results.getProduct());
        neighborhood.setQNeighborhood(Qwidth);
        neighborhood.setrNeighborhood(rWidth);
        neighborhood.setMaxIter(iter + 1);
        QRResults phase2Results = neighborhood.optimize();
        item = neighborhood.getCurrentStep();
        time = System.nanoTime() - time;
        long totalSolveTime = time - neighborhoodInit;
        long totalIterations = phase1Results.getIterations() + phase2Results.getIterations();
        return new QRResults(totalSolveTime, totalIterations, item, getAlgorithm());
    }
}
