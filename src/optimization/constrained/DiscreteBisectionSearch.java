/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.constrained;

import jsl.modeling.IterativeProcess;
import jsl.utilities.math.FunctionIfc;
import optimization.NonConverganceException;

/**
 * Bisection search, customized for working with step functions. This algorithm
 * assumes that the function whose root it is finding is set up to be monotonic
 * non-decreasing. The algorithm will terminate with x<sup>*</sup> = min {x:
 * f(x) &gt;= 0}.
 *
 * @author julianabright
 */
public class DiscreteBisectionSearch extends IterativeProcess<Integer> {

    protected double tolerance = 0.0001;
    protected int lowerEndPoint;
    protected int upperEndPoint;
    protected double fLower;
    protected double fUpper;
    protected FunctionIfc function;
    protected boolean nondecreasing;

    /**
     * Given a lower bound x, finds an interval of the form [2<sup>n-1</sup>x,
     * 2<sup>n</sum> x]. Convenience function, as this comes up a lot in A &amp;
     * S algorithms.
     *
     * @param function f(x), the function whose root is to be found.
     * @param lowerBound Must be such that f(lowerBound) is negative.
     * @return
     * @throws IllegalArgumentException if f(lowerBound) &gt;= 0.
     * @throws NonConverganceException If upper endpoint not found within 100 iterations.
     */
    public double findRoot(FunctionIfc function, int lowerBound) throws IllegalArgumentException, NonConverganceException {
        fLower = function.fx(lowerBound);
        if (fLower >= 0) {
            throw new IllegalArgumentException("Function must be strictly negative at x. You gave f(" + lowerBound + ") = " + function.fx(lowerBound));
        } else {
            this.function = function;
        }
        upperEndPoint = Math.max(lowerBound, 1);
        fUpper = function.fx(upperEndPoint);
        lowerEndPoint = lowerBound;
        int iters = 0;
        while (fUpper < 0) {
            lowerEndPoint = upperEndPoint;
            fLower = fUpper;
            upperEndPoint *= 2;
            fUpper = function.fx(upperEndPoint);
            iters++;
            if (iters > 100) {
                throw new NonConverganceException("Was not able to find bracketing interval.");
            }
        }
        this.run();
        return this.upperEndPoint;
    }

    /**
     * This function requires that [lowerBound, upperBound] bracket the root.
     *
     * @param function
     * @param lowerBound
     * @param upperBound
     * @return
     */
    public double findRoot(final FunctionIfc function, int lowerBound, int upperBound) {
        fLower = function.fx(lowerBound);
        fUpper = function.fx(upperBound);
        nondecreasing = fLower <= fUpper;
        if (fLower * fUpper > 0) {
            throw new IllegalArgumentException("Non-bracketing interval. You gave f(" + lowerBound + ") = " + fLower + " and f(" + upperBound + ") = " + fUpper);
        }
        if (!nondecreasing) {
            this.function = new FunctionIfc() {
                @Override
                public double fx(double x) {
                    return -function.fx(x);
                }
            };
            fLower = -fLower;
            fUpper = -fUpper;
        } else {
            this.function = function;
        }

        lowerEndPoint = lowerBound;
        upperEndPoint = upperBound;
        this.run();
        if (nondecreasing) {
            return this.upperEndPoint;
        } else {
            return this.lowerEndPoint;
        }
    }

    /**
     * Main phase terminates if search interval is 1 or 2 points. Actually,
     * search interval should always be 2 points at end of main phase.
     *
     * @return
     */
    @Override
    protected boolean hasNext() {
        return (upperEndPoint - lowerEndPoint) > 1;
    }

    @Override
    protected Integer next() {
        return (upperEndPoint + lowerEndPoint) / 2;
    }

    @Override
    protected void runStep() {
        int midPoint = this.next();
        double fMid = this.function.fx(midPoint);
        if (fMid < 0) {
            lowerEndPoint = midPoint;
            fLower = fMid;
        } else {
            upperEndPoint = midPoint;
            fUpper = fMid;
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
    }
}
