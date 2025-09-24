/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package distributions;

import jsl.utilities.distributions.LossFunctionDistributionIfc;
import jsl.utilities.distributions.NegativeBinomial;
import jslmods.MixtureDistribution;

/**
 * * This class represents a mixture of 2 negative binomials and has a bunch of
 * static methods related to Adan's rule.
 *
 * @author brightj
 */
public class MixtureOfNegativeBinomial extends
        MixtureDistribution {

    public static boolean checkAdansRule(double mean, double variance) {
        double a = adansA(mean, variance);
        return !(a <= 0) && !(a >= 1);
    }

    public static MixtureOfNegativeBinomial adansRule(double mean, double variance) {
        double a = adansA(mean, variance);
        if (!checkAdansRule(mean, variance)) {
            throw new IllegalArgumentException("a must be between 0 and 1. Your mean " + mean + " and variance " + variance + "result in a = " + a + ".");
        }
        double r = adansK(a);
        double q = adansQ(a, r);
        double p = adansP(mean, r, q);
        return new MixtureOfNegativeBinomial(q, 1 - p, r);
    }

    /**
     * Calculates the value a for use in Adan's rule.
     *
     * @param mean
     * @param variance
     * @return a
     */
    public static double adansA(double mean, double variance) {
        double a = ((variance / mean) - 1.0) / mean;
        return a;
    }

    /**
     * Finds the value k for use in Adan's rule.
     *
     * @param a from the previous method.
     * @return k - the number of trials for e.g. NB or Bin distributions.
     */
    public static double adansK(double a) {//for number of trials
        return Math.floor(1.0 / a);
    }

    /**
     * Calculates the mixing fraction for the mixed negative binomial case in
     * Adan's rule.
     *
     * @param a from adansA above
     * @param k -number of trials
     * @return q, the mixing prob.
     */
    public static double adansQ(double a, double k) {//for mixture partials

        double q;
        double sqr1;

        sqr1 = Math.sqrt((1.0 + k) * (1.0 - a * k));
        q = (a * (1.0 + k) - sqr1) / (1.0 + a);
        return q;

    }

    /**
     * Calculates p, the prob. of success, for Adan's rule, Mixed Negative
     * Binomial case.
     *
     * @param mean LTD mean
     * @param k - the number of trials
     * @param q - the mixture prob.
     * @return p, the prob. of success.
     */
    public static double adansP(double mean, double k, double q) {//for probability of success
        return mean / (k + 1.0 - q + mean);
    }

    public MixtureOfNegativeBinomial() {
        this(0.5, 0.5, 1, 0.5, 1);
    }

    public MixtureOfNegativeBinomial(double[] parameters) {
        this(parameters[0], parameters[1], (int) parameters[2], parameters[3], (int) parameters[4]);
    }

    public MixtureOfNegativeBinomial(double mixProb, double p, double n) {
        this(mixProb, p, (int) n, p, (int) n + 1);
    }

    public MixtureOfNegativeBinomial(double p1, int n1, double p2, int n2) {
        this(0.5, p1, n1, p2, n2);
    }

    public MixtureOfNegativeBinomial(double mixProb, double p1, int n1, double p2, int n2) {
        this(mixProb, new NegativeBinomial(p1, n1), new NegativeBinomial(p2, n2));
    }

    public MixtureOfNegativeBinomial(double mixProb, LossFunctionDistributionIfc nb1, LossFunctionDistributionIfc nb2) {
        super(mixProb, nb1, nb2);
    }

    public void setParameters(double mixProb, double p1, int n1, double p2, int n2) {
        double[] param = {mixProb, p1, (double) n1, p2, (double) n2};
        setParameters(param);
    }
}
