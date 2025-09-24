/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

/**
 * Unconstrained optimization interface. Works for all (2) SKU types.
 * @author julianabright
 */
public interface UnconstrainedOptimizationIfc {

    public OptimizationResults optimize() throws NonConverganceException;

}
