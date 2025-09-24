/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

/**
 * It doesn't say so, but it's an unconstrained algorithm. This exhaustively
 * searches a neighborhood about some starting point. The half-width in r and Q
 * are input parameters.
 *
 * @author brightj
 */
public class NeighborhoodSearch extends QRIterativeProcess {

    protected double Qopt;
    protected double rOpt;
    protected double cOpt;
    protected double QNeighborhood;
    protected double rNeighborhood;
    protected double Qmin;
    protected double Qmax;
    protected double rMax;
    protected double rMin;
    protected double centerPoint;
    /**
     * corners holds value of C(r,Q) at corners of neighborhood. The subscripts
     * refer to r and Q in order. corners[0][1] = C(rMin, Qmax) and
     * corners[1][0] = C(rMax, Qmin).
     */
    protected double[][] corners;
    private boolean unconstrained;

    @Override
    public String getAlgorithm() {
        return "NBH";
    }

    @Override
    public QRResults optimize(double serviceLevel) throws NonConverganceException, IllegalStateException {
        this.unconstrained = serviceLevel <= item.criticalRatio();
        return super.optimize(serviceLevel);
    }

    @Override
    protected void initializeIterations() {
        this.Qopt = item.getReorderQuantity();
        this.rOpt = item.getReorderPoint();
        this.cOpt = item.getExpectedTotalCost();
        this.centerPoint = item.getExpectedTotalCost();
        this.Qmin = Math.max(item.getReorderQuantity() - QNeighborhood, 1);
        this.Qmax = item.getReorderQuantity() + QNeighborhood;
        this.rMin = item.getReorderPoint() - rNeighborhood;
        this.rMax = item.getReorderPoint() + rNeighborhood;
        item.setQandR(rMin, Qmin);
        this.corners = new double[2][2];
        this.corners[0][0] = item.getExpectedTotalCost();
        myCurrentStep = item;
        super.initializeIterations();
    }

    @Override
    protected boolean hasNext() {
        QROptimizationItem step = getCurrentStep();
        return (step.getReorderQuantity() < Qmax) || (step.getReorderPoint() < rMax);
    }

    @Override
    protected QROptimizationItem next() {
        QROptimizationItem step = getCurrentStep();
        double r = step.getReorderPoint();
        if (r >= rMax) {
            double Q = step.getReorderQuantity() + 1;
            step.setReorderQuantity(Q);
            r = Math.max(rMin, -Q);
        } else {
            r += 1;
        }
        step.setReorderPoint(r);
        return step;
    }

    @Override
    protected void runStep() {
        QROptimizationItem step = next();
        if (step.getExpectedTotalCost() < cOpt) {
//            if (unconstrained || step.getExpectedReadyRate() >= serviceLevel) {
                rOpt = step.getReorderPoint();
                Qopt = step.getReorderQuantity();
                cOpt = step.getExpectedTotalCost();
//            }
        }
    }

    @Override
    protected void endIterations() {
        item.setQandR(rOpt, Qopt);
        super.endIterations();
    }

    public double[][] getFourCorners() {
        double Q = item.getReorderQuantity();
        double r = item.getReorderPoint();
        item.setQandR(rMax, Qmax);
        corners[1][1] = item.getExpectedTotalCost();
        item.setQandR(rMax, Qmin);
        corners[1][0] = item.getExpectedTotalCost();
        item.setQandR(rMin, Qmax);
        corners[0][1] = item.getExpectedTotalCost();
        item.setQandR(rMin, Qmin);
        corners[0][0] = item.getExpectedTotalCost();
        return corners;
    }

    public boolean containsOptimum() {
        corners = getFourCorners();
        boolean centerSmallest = true;
        for (double[] row : corners) {
            for (double corner : row) {
                centerSmallest &= (centerPoint < corner);
            }
        }
        return centerSmallest;
    }

    public NeighborhoodSearch(String name) {
        super(name);
    }

    public NeighborhoodSearch(String name, double tolerance) {
        super(name, tolerance);
    }

    /**
     * @return the Qopt
     */
    public double getQopt() {
        return Qopt;
    }

    /**
     * @param Qopt the Qopt to set
     */
    public void setQopt(double Qopt) {
        this.Qopt = Qopt;
    }

    /**
     * @return the rOpt
     */
    public double getrOpt() {
        return rOpt;
    }

    /**
     * @param rOpt the rOpt to set
     */
    public void setrOpt(double rOpt) {
        this.rOpt = rOpt;
    }

    /**
     * @return the cOpt
     */
    public double getcOpt() {
        return cOpt;
    }

    /**
     * @param cOpt the cOpt to set
     */
    public void setcOpt(double cOpt) {
        this.cOpt = cOpt;
    }

    /**
     * @return the QNeighborhood
     */
    public double getQNeighborhood() {
        return QNeighborhood;
    }

    /**
     * @param QNeighborhood the QNeighborhood to set
     */
    public void setQNeighborhood(double QNeighborhood) {
        this.QNeighborhood = QNeighborhood;
    }

    /**
     * @return the rNeighborhood
     */
    public double getrNeighborhood() {
        return rNeighborhood;
    }

    /**
     * @param rNeighborhood the rNeighborhood to set
     */
    public void setrNeighborhood(double rNeighborhood) {
        this.rNeighborhood = rNeighborhood;
    }

    /**
     * @return the Qmin
     */
    public double getQmin() {
        return Qmin;
    }

    /**
     * @param Qmin the Qmin to set
     */
    public void setQmin(double Qmin) {
        this.Qmin = Qmin;
    }

    /**
     * @return the Qmax
     */
    public double getQmax() {
        return Qmax;
    }

    /**
     * @param Qmax the Qmax to set
     */
    public void setQmax(double Qmax) {
        this.Qmax = Qmax;
    }

    /**
     * @return the rMax
     */
    public double getrMax() {
        return rMax;
    }

    /**
     * @param rMax the rMax to set
     */
    public void setrMax(double rMax) {
        this.rMax = rMax;
    }

    /**
     * @return the rMin
     */
    public double getrMin() {
        return rMin;
    }

    /**
     * @param rMin the rMin to set
     */
    public void setrMin(double rMin) {
        this.rMin = rMin;
    }
}
