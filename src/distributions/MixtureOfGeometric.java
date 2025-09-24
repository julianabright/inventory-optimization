/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package distributions;

import jsl.utilities.distributions.Geometric;
import jsl.utilities.distributions.LossFunctionDistributionIfc;
import jslmods.MixtureDistribution;

/**
 * This class represents a mixture of 2 geometric dists and has a bunch of
 * static methods related to Adan's rule.
 *
 * @author brightj
 */
public class MixtureOfGeometric extends
        MixtureDistribution {

    public static boolean checkAdansRule(double mean, double variance) {
        double a = adansA(mean, variance);
        return !(a < 1);
    }

    public static MixtureOfGeometric adansRule(double mean, double variance) {
        double a = adansA(mean, variance);
        if (!checkAdansRule(mean, variance)) {
            throw new IllegalArgumentException("a must be at least 1. Your mean " + mean + " and variance " + variance + "result in a = " + a + ".");
        }
        double q = adansQ(a);
        double p1 = adansP(mean, q);
        double p2 = adansP(mean, 1 - q);
        return new MixtureOfGeometric(q, 1 - p1, 1 - p2);
    }

    /**
     * Calculates the value a for use in Adan's rule.
     *
     * @param mean
     * @param variance
     * @return a
     */
    public static double adansA(double mean, double variance) {
        double a = (variance / mean - 1.0) / mean;
        return a;
    }

    /**
     * Calculates the mixing fraction for the mixed geometric case in Adan's
     * rule.
     *
     * @param a from adansA above
     * @return q, the mixing prob.
     */
    public static double adansQ(double a) {//for mixture partials

        double q;
        double sqr1;

        sqr1 = Math.sqrt(a * a - 1);
        q = 1.0 / (1 + a + sqr1);
        return q;

    }

    /**
     * Calculates p, the prob. of success, for Adan's rule, Mixed Geometric
     * case. But see find_p1 below.
     *
     * @param mean LTD mean

     * @param q - the mixture prob.
     * @return p, the prob. of success. In find_p1 and find_p2 below, return 1-p
     * instead.
     */
    public static double adansP(double mean, double q) {//for probability of success
        double ratio = mean / q;
        return (ratio / (2 + ratio));
    }

    public MixtureOfGeometric() {
        this(0.5, 0.5, 0.5);
    }

    public MixtureOfGeometric(double[] parameters) {
        this(parameters[0], parameters[1], parameters[2]);
    }

    public MixtureOfGeometric(double mixProb, double p1, double p2) {
        this(mixProb, new Geometric(p1), new Geometric(p2));
    }

    public MixtureOfGeometric(double mixProb, LossFunctionDistributionIfc g1, LossFunctionDistributionIfc g2) {
        super(mixProb, g1, g2);
    }
}
