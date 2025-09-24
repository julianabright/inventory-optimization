/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package distributions;

import jsl.utilities.distributions.Binomial;
import jsl.utilities.distributions.LossFunctionDistributionIfc;
import jslmods.MixtureDistribution;

/**
 * This class represents a mixture of 2 binomials and has a bunch of static
 * methods related to Adan's rule.
 *
 * @author brightj
 */
public class MixtureOfBinomial extends MixtureDistribution {

    public static boolean checkAdansRule(double mean, double variance) {
        double a = adansA(mean, variance);
        return !(-1 <= a) && !(a >= 0);
    }

    public static MixtureOfBinomial adansRule(double mean, double variance) {
        double a = adansA(mean, variance);
        if (!checkAdansRule(mean, variance)) {
            throw new IllegalArgumentException("a must be between -1 and 0. Your mean " + mean + " and variance " + variance + "result in a = " + a + ".");
        }
        double n = adansK(a);
        double q = adansQ(a, n);
        double p = adansP(mean, n, q);
        return new MixtureOfBinomial(q, p, n);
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
     * Finds the value k for use in Adan's rule.
     *
     * @param a from the previous method.
     * @return k - the number of trials for e.g. NB or Bin distributions.
     */
    public static double adansK(double a) {//for number of trials
        return Math.floor(-1.0 / a);
    }

    /**
     * Calculates the mixing fraction for the mixed binomial case in Adan's
     * rule.
     *
     * @param a from adansA above
     * @param k -number of trials
     * @return q, the mixing prob.
     */
    public static double adansQ(double a, double k) {//for mixture partials

        double q;
        double sqr1;

        sqr1 = Math.sqrt(-a * k * (1.0 + k) - k);
        q = (1.0 + a * (1.0 + k) + sqr1) / (1.0 + a);

        return q;

    }

    /**
     * Calculates p, the prob. of success, for Adan's rule, Mixed Binomial case.
     *
     * @param mean LTD mean
     * @param k - the number of trials
     * @param q - the mixture prob.
     * @return p, the prob. of success.
     */
    public static double adansP(double mean, double k, double q) {//for probability of success
        return mean / (k + 1.0 - q);
    }

    public MixtureOfBinomial() {
        this(0.5, 0.5, 1, 0.5, 1);
    }

    public MixtureOfBinomial(double[] parameters) {
        this(parameters[0], parameters[1], (int) parameters[2], parameters[3], (int) parameters[4]);
    }

    public MixtureOfBinomial(double p1, int n1, double p2, int n2) {
        this(0.5, p1, n1, p2, n2);
    }

    public MixtureOfBinomial(double mixProb, double p, double n) {
        this(mixProb, p, (int) n, p, (int) n + 1);
    }

    public MixtureOfBinomial(double mixProb, double p1, int n1, double p2, int n2) {
        this(mixProb, new Binomial(p1, n1), new Binomial(p2, n2));
    }

    public MixtureOfBinomial(double mixProb, LossFunctionDistributionIfc b1, LossFunctionDistributionIfc b2) {
        super(mixProb, b1, b2);
    }

    public void setParameters(double mixProb, double p1, int n1, double p2, int n2) {
        double[] param = {mixProb, p1, (double) n1, p2, (double) n2};
        setParameters(param);
    }

    public static void main(String[] args) {
        MixtureOfBinomial b = new MixtureOfBinomial();
        b.pdf(0);

    }
}
