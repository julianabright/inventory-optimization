/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

/**
 * This is current most-accurate algorithm. It is the standard FZ algorithm + a
 * neighborhood search at the end.
 *
 * @author julianabright
 */
public class NeighborhoodZipkin implements TestCaseIfc {

    protected int runs = 0;
    public static double DEFAULT_TOLERANCE = 1.0E-4;
    protected QROptimizationItem item;
    protected double serviceLevel;
    protected double tol;
    protected String name;
    private static ZipkinsFZ phase1;
    private static NeighborhoodSearch phase2;
    private boolean initialized;

    public NeighborhoodZipkin(String name) {
        this(name, DEFAULT_TOLERANCE);
    }

    public NeighborhoodZipkin(String name, double eps) {
        this.name = name;
        this.tol = eps;
        if (phase1 == null) {
            phase1 = new ZipkinsFZ(name + "_z");
        } else {
            phase1.setName(name + "_z");
            phase1.setMaxIter(10000);
        }
        if (phase2 == null) {
            phase2 = new NeighborhoodSearch(name + "_znbh", eps);
        } else {
            phase2.setName(name + "_znbh");
        }
    }

    private void incrementRuns() {
        this.runs++;
    }

    public int getRuns() {
        return this.runs;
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

    public String getAlgorithm() {
        return "NZFZ";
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
        double Qnbh = 0.01 * phase1Results.getProduct().getReorderQuantity();
        double rNbh = 0.01 * Math.abs(phase1Results.getProduct().getReorderPoint());
        int Qwidth = Math.max(((int) Qnbh) / 2, 5);
        int rWidth = Math.max(((int) rNbh) / 2, 5);
        int iter = (2 * Qwidth + 1) * (2 * rWidth + 1);
        long phase2Init = phase2.initialize(phase1Results.getProduct());
        phase2.setQNeighborhood(Qwidth);
        phase2.setrNeighborhood(rWidth);
        phase2.setMaxIter(iter + 1);
        QRResults phase2Results = phase2.optimize();
        item = phase2.getCurrentStep();
        long totalSolveTime = phase1Results.getSolveTime() + phase2Results.getSolveTime();
        long totalIterations = phase1Results.getIterations() + phase2Results.getIterations();
        return new QRResults(totalSolveTime, totalIterations, item, getAlgorithm());
    }

    public static void main(String[] args) throws NonConverganceException {

        // Example 6.1 Axsater p. 135
        System.out.println("Rosling Continuous Square Root");
        QROptimizationItem example = QRIterativeProcess.axsaterExample("NZ");

        NeighborhoodZipkin solver = new NeighborhoodZipkin("Axsater Ex", 0.0001);
        long initTime = solver.initialize(example);
        QRResults results = solver.optimize();

        System.out.println("\nFinal Results:");
        System.out.println("(Q, r) = (" + results.getProduct().getReorderQuantity() + ", " + results.getProduct().getReorderPoint() + ")");
        System.out.println("Cost: " + results.getProduct().getExpectedTotalCost());

    }
}
