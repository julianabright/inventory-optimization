/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.constrained;

import optimization.NonConverganceException;
import optimization.OptimizationResults;

/**
 * What it says on the tin.
 *
 * @author julianabright
 */
public interface ConstrainedOptimizationIfc {

    /**
     * Finds the least-cost inventory control policy subject to a service level
     * (ready rate) constraint. As a side effect, the parameters of the SKU
     * object are set to the optimal parameters.
     *
     * @param serviceLevel - The minimum acceptable ready rate.
     * @return
     * @throws NonConverganceException If the algorithm takes too long to
     * converge.
     */
    public OptimizationResults optimize(double serviceLevel)
            throws NonConverganceException;
}
