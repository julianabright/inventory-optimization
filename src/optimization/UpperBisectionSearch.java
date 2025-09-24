/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import jsl.utilities.math.FunctionIfc;
import optimization.constrained.DiscreteBisectionSearch;

/**
 * Bisection search, customized for working with step functions. This algorithm
 * assumes that the function whose root it is finding is set up to be monotonic
 * non-decreasing. The algorithm will terminate with x<sup>*</sup> = max {x:
 * f(x) &lt;= 0}. (I realized after refactoring that the unconstrained
 * discrete optimality condition is max r s.t. RR(r, Q) &lt; CR.)
 *
 * @author julianabright
 */
public class UpperBisectionSearch extends DiscreteBisectionSearch {

    @Override
    public double findRoot(FunctionIfc function, int lowerBound, int upperBound) {
        super.findRoot(function, lowerBound, upperBound);
        if (nondecreasing) {
            return this.lowerEndPoint;
        } else {
            return this.upperEndPoint;
        }
    }

    @Override
    protected void runStep() {
        int midPoint = this.next();
        double fMid = this.function.fx(midPoint);
        if (fMid <= 0) {
            lowerEndPoint = midPoint;
            fLower = fMid;
        } else {
            upperEndPoint = midPoint;
            fUpper = fMid;
        }
    }
}
