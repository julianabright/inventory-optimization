/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.reporting;

import optimization.NeighborhoodSearch;
import optimization.QRIterativeProcess;
import optimization.QROptimizationItem;

/**
 * Reports the state of the exhaustive neighborhood search.
 * @author brightj
 */
public class NeighborhoodReport extends AlgorithmCSVReport {

    public NeighborhoodReport(String name) {
        super(name);
    }

    @Override
    protected void printInitialState(QROptimizationItem step, QRIterativeProcess nfz) {
        super.printInitialState(step, nfz);
        NeighborhoodSearch alg = (NeighborhoodSearch) nfz;
        double[][] corners = alg.getFourCorners();
        println(" ", " ", "rMin", "r0", "rMax");
        println(" ", " ", alg.getrMin(), alg.getrOpt(), alg.getrMax());
        println("Qmin", alg.getQmin(), corners[0][0], " ", corners[1][0]);
        println("Q0", alg.getQopt(), " ", alg.getcOpt(), " ");
        println("Qmax", alg.getQmax(), corners[0][1], " ", corners[1][1]);
        println();
        println("Brackets Optimum, ", alg.containsOptimum());
        double maxCost = Math.max(alg.getcOpt(),
                Math.max(corners[0][0],
                Math.max(corners[0][1],
                Math.max(corners[1][0], corners[1][1]))));
        double minCost = Math.min(alg.getcOpt(),
                Math.min(corners[0][0],
                Math.min(corners[0][1],
                Math.min(corners[1][0], corners[1][1]))));
        double pctDifference = (maxCost-minCost)/maxCost;
        println("Pct Difference", pctDifference);
        println();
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
