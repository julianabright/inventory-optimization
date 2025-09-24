/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.reporting;

import optimization.QRIterativeProcess;
import optimization.QROptimizationItem;

/**
 * When I get around to testing constrained enumeration, this is how I'll
 * monitor the interations.
 *
 * @author brightj
 */
public class ConstrainedEnumReport extends AlgorithmCSVReport {

    public ConstrainedEnumReport(String name) {
        super(name);
    }

    @Override
    protected void printInitialState(QROptimizationItem step, QRIterativeProcess nfz) {
        super.printInitialState(step, nfz);
        println("Step", "Q", "r", "C", "RR", "OC", "BC", "HC");
        setFloatPrecision(16);
    }

    @Override
    protected void printStep(QRIterativeProcess nfz, QROptimizationItem step) {
        println(nfz.getNumberStepsCompleted(),
                step.getReorderQuantity(),
                step.getReorderPoint(),
                step.getExpectedTotalCost(),
                step.getExpectedReadyRate(),
                step.getExpectedOrderingCost(),
                step.getExpectedBackorderCost(),
                step.getExpectedHoldingCost());
    }
}
