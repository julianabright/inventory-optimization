/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package inventory;

import ltd.LTDModel;
import policy.PolicyData;

/**
 * A (t, S) policy can be modeled as an (r, Q) policy with r = S, Q =
 * meanDemand, and meanLeadtime of meanLeadtime + t. Since I designed the data
 * classes to be final, changing t requires constructing a whole new
 * LTDModelData object and then calling the factory to construct a new
 * distribution. The LTD mean and variance are going to change and I think it'd
 * be easy to for Adan's rule to fit a different family of distributions (e.g.
 * going from MixBin to MixNB.)
 *
 * Also I found this on Google:
 *
 * Liu, F. and Song, J.-S. (2012). Good and bad news about the (s, t) policy.
 * Manufacturing &amp; Service Operations Management, 14(1):42-49.
 *
 * Abstract
 *
 * This paper studies the optimization of the (S, T) inventory policy, where T
 * is the replenishment interval and S is the order-up-to level. First, we
 * demonstrate that <strong>the previously established joint convexity of the
 * long-run average cost is false</strong>. Hence, the optimization is not
 * straightforward. We then point out that the joint convexity concept depends
 * on whether S and T are continuous or discrete variables, and in some
 * situations it may not even be well defined. Nonetheless, we are able to
 * identify several useful properties of the cost function, such as
 * submodularity and coordinatewise convexity. Based on these properties, we
 * develop efficient algorithms to compute the optimal policy for continuous and
 * discrete demands.
 *
 * @author brightj
 */
public class PeriodicOrderUpTo extends QRItem {

    protected double t; //Review period

    public PeriodicOrderUpTo(LTDModel ltd, PolicyData policy) {
        super(ltd, policy);
        this.t = policy.reviewPeriod;
        this.r = policy.orderUpToLevel;
        this.q = ltd.getDemandMean() * this.t;
    }

    public void setReviewPeriod(double reviewPeriod) {
        if (reviewPeriod <= 0.0) {
            throw new IllegalArgumentException("Review period must be positive. You gave " + reviewPeriod + ".");
        }
//        double ratio = -this.r / ltd.getDemandMean();
//        if (reviewPeriod < ratio) {
//            String msg = "Invalid review period. A reorder point of "
//                    + this.r
//                    + " requires a review period of at least "
//                    + ratio
//                    + ".";
//            throw new IllegalArgumentException(msg);
//        }

        this.t = reviewPeriod;
        this.q = ltd.getDemandMean() * this.t;
        this.ltd.setLeadtime(this.t);
    }

    public void setOrderUpToLevel(double s) {
        if (s < 0) {
            throw new IllegalArgumentException("Order Up To levels must be nonnegative. You gave " + s + ".");
        }
        super.setReorderPoint(s);
    }

    @Override
    public void setPolicy(PolicyData policy) {
        this.setOrderUpToLevel(policy.orderUpToLevel);
        this.setReviewPeriod(policy.reviewPeriod);
    }

}
