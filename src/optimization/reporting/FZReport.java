/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.reporting;

import java.io.File;
import optimization.QRIterativeProcess;
import optimization.QROptimizationItem;

/**
 * Reports the state of an FZ-family algorithm.
 *
 * @author julianabright
 */
public class FZReport extends AlgorithmCSVReport {

    public FZReport(String name) {
        this(name, "csv");
    }

    public FZReport(File directory, String name) {
        super(directory, name);
        setFloatPrecision(16);
    }

    public FZReport(String name, String extension) {
        super(name, extension);
        setFloatPrecision(16);
    }

    @Override
    protected void printInitialState(QROptimizationItem step, QRIterativeProcess nfz) {
        super.printInitialState(step, nfz);
        println("Step", "Q", "r", "C", "OC", "BC", "HC", "C(r)", "C(r + Q + 1)", "r--?", "More?");
        setFloatPrecision(16);
    }

    @Override
    protected void printStep(QRIterativeProcess nfz, QROptimizationItem step) {
        println(nfz.getNumberStepsCompleted(),
                (int) step.getReorderQuantity(),
                (int) step.getReorderPoint(),
                step.getExpectedTotalCost(),
                step.getExpectedOrderingCost(),
                step.getExpectedBackorderCost(),
                step.getExpectedHoldingCost(),
                step.getLowerMarginalCost(),
                step.getUpperMarginalCost(),
                step.getLowerMarginalCost() < step.getUpperMarginalCost(),
                !nfz.isDone());
    }
}
