/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package results;

import optimization.OptimizationResults;
import policy.PolicyData;

/**
 *
 * @author julianabright
 */
public class OptimalResults extends Results{

    public final PolicyData optimalPolicy;
    public final String algorithm;
    public final long iterations;
    public final double initializationTime;
    public final double solveTime;
    public final double totalTime;

    public OptimalResults(OptimizationResults results) {
        super(results.getProduct());
        optimalPolicy = results.getProduct().getPolicy();
        algorithm = results.getAlgorithm();
        iterations = results.getIterations();
        initializationTime = results.getInitializationTime()/1000000.0;
        solveTime = results.getSolveTime()/1000000.0;
        totalTime = results.getTotalTime()/1000000.0;
    }

}
