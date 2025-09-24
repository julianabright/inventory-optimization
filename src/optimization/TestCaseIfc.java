/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import optimization.constrained.ConstrainedOptimizationIfc;

/**
 * I needed a common type for all the algorithms in the experiments, given that
 * not all of them derive from QRIterativeProcess. Also, I needed a setup method.
 *
 * @author julianabright
 */
public interface TestCaseIfc extends QRSetupIfc,
        UnconstrainedOptimizationIfc, ConstrainedOptimizationIfc {
}
