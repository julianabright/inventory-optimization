/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.reporting;

import java.io.File;
import optimization.QRIterativeProcess;
import optimization.QROptimizationItem;
import optimization.RoslingContinuous;

/**
 * Reports the state of Rosling-family algorithms at each step.
 * @author julianabright
 */
public class RoslingReport extends AlgorithmCSVReport {

    public RoslingReport(String name) {
        this(name, "csv");
    }

    public RoslingReport(File directory, String name) {
        super(directory, name);
        setFloatPrecision(16);
    }

    public RoslingReport(String name, String extension) {
        super(name, extension);
        setFloatPrecision(16);
    }

    @Override
    protected void printInitialState(QROptimizationItem step, QRIterativeProcess nfz) {
        super.printInitialState(step, nfz);
        double tolerance = ((RoslingContinuous) nfz).getTolerance();
        setFloatPrecision(16);
        println("Precision", tolerance);
        println("Step", "Q", "r", "C", "OC", "B(rn Qn)", "B(rn)", "B(rn + Qn)",
                "RR", "dC/dr", "dC/dQ", "More?");
    }

    @Override
    protected void printStep(QRIterativeProcess nfz, QROptimizationItem step) {
        double r = step.getReorderPoint();
        double Q = step.getReorderQuantity();
        double Br = step.getLTDModel().firstOrderLossFunction(r);
        double BrQ = step.getLTDModel().firstOrderLossFunction(r + Q);
        double h = step.getCostData().holdingCost;
        double b = step.getCostData().backorderCost;
        double dCdr = h - (h + b) * (1-step.getExpectedReadyRate());
        double dCdQ = 0.5*h - (step.getExpectedOrderingCost() + (h+b)*(step.getExpectedAmountBackordered() - BrQ))/Q;
        println(nfz.getNumberStepsCompleted(),
                step.getReorderQuantity(),
                step.getReorderPoint(),
                step.getExpectedTotalCost(),
                step.getExpectedOrderingCost(),
                step.getExpectedAmountBackordered(),
                Br,
                BrQ,
                step.getExpectedReadyRate(),
                dCdr,
                dCdQ,
                !nfz.isDone());
    }
}