/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

/**
 * Parameters to control optimization algorithms
 *
 * @author julianabright
 */
public class OptimizationParameters {


    public final long cpuTime;
    public final int maxIterations;
    public final double tolerance;


    public OptimizationParameters(long solveLimit, int iterationLimit, double numericalPrecision) {
        this.cpuTime = solveLimit;
        this.maxIterations = iterationLimit;
        this.tolerance = numericalPrecision;
    }

}
