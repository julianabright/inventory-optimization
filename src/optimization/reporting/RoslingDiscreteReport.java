/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.reporting;

import java.io.File;
import optimization.QRIterativeProcess;
import optimization.QROptimizationItem;
import optimization.RoslingContinuous;
import optimization.RoslingDiscretePaper;

/**
 * Extends RoslingReport to add info on the phase of the algorithm.
 *
 * @author brightj
 */
public class RoslingDiscreteReport extends RoslingReport {

    public RoslingDiscreteReport(String name) {
        super(name);
    }

    public RoslingDiscreteReport(File directory, String name) {
        super(directory, name);
    }

    public RoslingDiscreteReport(String name, String extension) {
        super(name, extension);
    }

    @Override
    protected void printInitialState(QROptimizationItem step, QRIterativeProcess nfz) {
        super.printInitialState(step, nfz);
        double tolerance = ((RoslingContinuous) nfz).getTolerance();
        setFloatPrecision(16);
        println("Precision", tolerance);
        println("Step", "Phase", "Q", "r", "Q+r", "C", "OC", "B(rn Qn)", "B(rn)",
                "B(rn + Qn)", "RR", "dC/dr", "dC/dQ", "More?");
    }

    @Override
    protected void printStep(QRIterativeProcess nfz, QROptimizationItem step) {
        double r = step.getReorderPoint();
        double Q = step.getReorderQuantity();
        double Br = step.getLTDModel().firstOrderLossFunction(r);
        double BrQ = step.getLTDModel().firstOrderLossFunction(r + Q);
        double h = step.getCostData().holdingCost;
        double b = step.getCostData().backorderCost;
        double dCdr = h - (h + b) * (1 - step.getExpectedReadyRate());
        double dCdQ = 0.5 * h - (step.getExpectedOrderingCost() + (h + b) * (step.getExpectedAmountBackordered() - BrQ)) / Q;
        int phase = 1;
        if (nfz instanceof RoslingDiscretePaper) {
            if (((RoslingDiscretePaper) nfz).isPhase1()) {
                phase = 2;
            }
        }
        println(nfz.getNumberStepsCompleted(),
                phase,
                step.getReorderQuantity(),
                step.getReorderPoint(),
                step.getReorderQuantity() + step.getReorderPoint(),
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
