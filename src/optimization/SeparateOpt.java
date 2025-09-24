/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

/**
 * If you wanted to optimize Q and r separately, you could. This finds r(Q) for
 * any Q >0. Currently used in in value experiments; I wouldn't want to leave it
 * in the final product for Invistics to keep using.
 *
 * @author brightj
 */
public class SeparateOpt extends QRIterativeProcess {

    private String whichOne = "SEP";
    protected boolean running;

    @Override
    public String getAlgorithm() {
        return whichOne;
    }

    public void setAlgorithm(String abbreviation) {
        whichOne = abbreviation;
    }

    @Override
    protected void initializeIterations() {
        super.initializeIterations();
        running = true;
    }

    @Override
    protected boolean hasNext() {
        return running;
    }

    @Override
    protected QROptimizationItem next() {
        return getCurrentStep();
    }

    @Override
    protected void runStep() {
        QROptimizationItem step = this.getCurrentStep();
        double Q = step.getReorderQuantity();
        step.setQandR(Q);
        running = false;
    }

    @Override
    protected void addLog() {
    }

    public SeparateOpt(String name) {
        super(name);
    }

    public SeparateOpt(String name, double tolerance) {
        super(name, tolerance);
    }
}
