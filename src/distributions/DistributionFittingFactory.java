package distributions;

import jsl.utilities.distributions.*;
import jslmods.PoissonLFD;

import static ltd.LTDModelFactory.Rules;

/**
 *
 */
public class DistributionFittingFactory {

    private double tol = 0.0001;
    private static DistributionFittingFactory instance = new DistributionFittingFactory();

    public static DistributionFittingFactory getInstance() {
        return instance;
    }

    protected DistributionFittingFactory() {
    }

    /**
     * Can the desired distribution be fitted to the moments provided?
     *
     * @param rule    See LTDModelFactory.Rules: the distribution to be fitted.
     * @param moments Arguments should be listed in the following order: [mean, variance, P(0), skewness, kurtosis...].
     *                P(0) should only be provided for zero-modified/inflated distributions. Unused higher moments
     *                will be silently ignored, e.g. only the first argument will will be used to fit a Poisson.
     * @return true if fitting is feasible, false otherwise.
     * @throws IllegalArgumentException if not enough arguments have been provided to fit the desired distribution, or if variance is negative.
     */
    public boolean canMatchMoments(Rules rule, double... moments) throws IllegalArgumentException {
        boolean isFeasible = false;
        switch (rule) {
            case EXPONENTIAL:
            case POISSON:
                isFeasible = this.isMeanPositive(moments);
                break;
            case GEOMETRIC:
                isFeasible = this.getMean(moments) >= 0;
            case BINOMIAL:
                isFeasible = this.canMatchBinomial(moments);
                break;
            case NEGATIVE_BINOMIAL:
                isFeasible = this.canMatchNegativeBinomial(moments);
                break;
            case NORMAL:
            case LOGNORMAL:
                isFeasible = this.isVariancePositive(moments);
                break;
            case GAMMA:
            case MTP:
                isFeasible = this.isMeanPositive(moments) && this.isVariancePositive(moments);
                break;
            default:
                isFeasible = true;
        }
        return isFeasible;
    }

    /**
     * Extracts the mean (stored in the first argument) from the distribution-fitting parameters/arguments.
     *
     * @param moments a vector of parameters, which may include P(0) in addition to moments, for distribution fitting. The mean should be the first parameter.
     * @return moments[0] (the value of the first argument), which represents the mean.
     * @throws IllegalArgumentException if no parameters are provided.
     */
    protected double getMean(double... moments) throws IllegalArgumentException {
        if (moments.length < 1) {
            throw new IllegalArgumentException("Must provide a mean.");
        } else {
            return moments[0];
        }
    }

    /**
     * Extracts the variance (stored in the second argument) from the distribution-fitting parameters/arguments.
     *
     * @param moments a vector of parameters, which may include P(0) in addition to moments, for distribution fitting. The variance should be the second parameter.
     * @return moments[1] (the value of the first argument), which represents the mean.
     * @throws IllegalArgumentException if only 1 argument is provided or if variance is negative
     */
    protected double getVariance(double... moments) throws IllegalArgumentException {
        if (moments.length < 2) {
            throw new IllegalArgumentException("Must provide a mean and a variance. You provided " + moments.length + " moments.");
        } else {
            double var = moments[1];
            if (var < 0) {
                throw new IllegalArgumentException(String.format("Variance must be non-negative. You provided %,.2f", var));
            }
            return var;
        }
    }

    /**
     * Extracts P(0), which holds how much to inflate the probability of 0 by, from the third distribution-fitting parameters/argument provided to the function.
     *
     * @param moments a vector of parameters, which may include P(0) in addition to moments, for distribution fitting.
     * @return moments[2] (the value of the first argument), which represents the mean.
     * @throws IllegalArgumentException if only 2 arguments are provided, or if P(0) is not between 0 and 1.
     */
    protected double getP0(double... moments) throws IllegalArgumentException {
        if (moments.length < 3) {
            throw new IllegalArgumentException("Must provide a 3 parameters: mean, variance, and P0. You provided " + moments.length + " parameters.");
        } else {
            double p0 = moments[2];
            if (0 <= p0 || p0 >= 1) {
                throw new IllegalArgumentException(
                        String.format("P(0) must be between 0 and 1. You provided P0 = %.3f", p0));
            }
            return moments[2];
        }
    }

    /**
     * Tests the mean: is it positive?
     *
     * @param moments vector of distribution-fitting parameters. The mean should be the first parameter.
     * @return True if the mean is positive (which is required for LTD distributions), and false otherwise.
     * @throws IllegalArgumentException if no arguments are provided
     */
    public boolean isMeanPositive(double... moments) throws IllegalArgumentException {
        double mean = this.getMean(moments);
        return mean > 0;
    }

    /**
     * Tests the variance: is it non-negative?
     *
     * @param moments vector of distribution-fitting parameters. The variance should be the second parameter.
     * @return True if the variance is positive; false if variance = 0. (Negative variances raise an exception instead).
     * @throws IllegalArgumentException if only 1 argument is provided or variance is negative.
     */
    public boolean isVariancePositive(double... moments) throws IllegalArgumentException {
        double var = this.getVariance(moments);
        return var > 0;
    }


    /**
     * Given a mean and variance, a binomial distribution can be fitted if (1 - mean) &le; var &lt; mean.
     *
     * @param moments Desired mean and variance of fitted binomial distribution. The first argument must be the mean
     *                and the second must be the variance. Additional arguments will be silently ignored.
     * @return true if the mean and variance are positive and (1 - mean) &le; var &lt; mean; false otherwise.
     * @throws IllegalArgumentException if &lt; 2 arguments are provided or if the variance is negative.
     */
    public boolean canMatchBinomial(double... moments) throws IllegalArgumentException {
        double mean = this.getMean(moments);
        double var = this.getVariance(moments);
        boolean validN = var >= mean * (1 - mean);
        boolean validP = var < mean;

        return this.isMeanPositive(moments) && validP && validN;
    }

    /**
     * Given a mean and variance, a NegativeBinomial(p, r) distribution can be fitted if mean &lt; var if r is real.
     * The JSL, however, requires an integer r &ge; 1 for {@link jsl.utilities.distributions.NegativeBinomial#NegativeBinomial(double[])}
     * which means that mean &lt; var &le; mean(mean + 1).
     *
     * @param moments Desired mean and variance of fitted binomial distribution. The first argument must be the mean
     *                and the second must be the variance. Additional arguments will be silently ignored.
     * @return true if the mean and variance are positive and mean &lt; var &le; mean(mean + 1); false otherwise.
     * @throws IllegalArgumentException if &lt; 2 arguments are provided or if the variance is negative.
     */
    public boolean canMatchNegativeBinomial(double... moments) {
        double mean = this.getMean(moments);
        double var = this.getVariance(moments);

        return (this.isMeanPositive(moments)
                && this.isVariancePositive(moments)
                && var <= mean * (mean + 1)
                && mean < var);
    }

    /**
     * Computes the parameters (shape and scale) by matching to mean and
     * variance element[0] = shape element[1] = scale
     *
     * @param moments: mean must be > 0; var must be > 0
     * @return
     */
    public double[] getParametersFromMoments(Rules rule, double... moments) {
        double[] params = moments;
        if (canMatchMoments(rule, moments)) {
            switch (rule) {
                case GAMMA:
                    params = this.getGammaParametersFromMoments(moments);
                    break;
                case BINOMIAL:
                    params = this.getBinomialParametersFromMoments(moments);
                    break;
                case NEGATIVE_BINOMIAL:
                    params = this.getNegativeBinomialParametersFromMoments(moments);
                    break;
                case GEOMETRIC:
                    params = this.getGeometricParametersFromMoments(moments);
                    break;
                case POISSON:
                    params = this.getPoissonParametersFromMoments(moments);
                    break;
                case NORMAL:
                case LOGNORMAL:
                case EXPONENTIAL:
                default:
                    params = moments;
            }
        }
        return params;
    }

    /**
     * Fits a Poisson distribution to the provided mean.
     *
     * @param moments vector of distribution-fitting parameters. The mean will be fitted to the value of first argument,
     *                moments[0]
     * @return parameters = [rate], an array with a single element, where rate = mean = moments[0]
     * @throws IllegalArgumentException if no arguments provided or if mean &le; 0 (i.e. a Poisson distribution cannot be fitted).
     */
    protected double[] getPoissonParametersFromMoments(double... moments) throws IllegalArgumentException {
        double[] params;
        if (canMatchMoments(Rules.POISSON, moments)) {
            params = new double[]{this.getMean()};
        } else {
            String msg = String.format("You provided mean = %.2f", moments[0]);
            throw new IllegalArgumentException("The mean must be > 0. " + msg);
        }
        return params;
    }

    /**
     * Fits a Geometric distribution to the provided mean.
     *
     * @param moments vector of distribution-fitting parameters. The mean will be fitted to the value of first argument,
     *                moments[0]
     * @return parameters = [p], an array with a single element, where p = 1/(1 + mean)
     * @throws IllegalArgumentException if no arguments provided or if mean is negative (i.e. a Geometric distribution cannot be fitted).
     */
    protected double[] getGeometricParametersFromMoments(double... moments) {
        double[] params;
        if (canMatchMoments(Rules.GEOMETRIC, moments)) {
            double mean = this.getMean(moments);
            double p = 1 / (1 + mean);
            params = new double[]{p};
        } else {
            String msg = String.format("You provided mean = %.2f", this.getMean(moments));
            throw new IllegalArgumentException("The mean must be >= 0. " + msg);
        }
        return params;
    }

    /**
     * Fits a Negative Binomial distribution to the provided mean and variance.
     *
     * @param moments vector of distribution-fitting parameters. The mean will be fitted to the value of first argument,
     *                moments[0], and the variance to moments[1].
     * @return parameters = {p, r}, an array of doubles, where p = mean/var and r = mean<sup>2</sup>/(var - mean).
     * @throws IllegalArgumentException if parameters cannot be fit; i.e. mean &le; 0, variance &le; 0, mean &ge; var,
     *                                  or var &ge;mean(mean + 1)
     */
    protected double[] getNegativeBinomialParametersFromMoments(double... moments) throws IllegalArgumentException {
        double[] params;
        double mean = this.getMean(moments);
        double var = this.getVariance(moments);
        double p = mean / var;
        double q = 1 - p;
        double r = mean * p / q;
        // r is converted to an integer in the constructor NegativeBinomial(double[] parameters)
        params = new double[]{p, r + tol};
        if (!canMatchMoments(Rules.NEGATIVE_BINOMIAL, moments)) {
            String msg = "";
            String inputs = areMomentsNegative(moments);
            if (mean >= var) {
                msg = String.format("Variance too small; fitted p > 1 (calculated value p = %.3f). ", p);
            }
            if (var > mean * (mean + 1)) {
                msg += String.format("Variance too large; fitted n < 1 (calculated value n = %.2f). ", r);
            }
            msg += "To fit an NB(p, r) distribution from an array of parameters," +
                    " the JSL requires that mean < variance <= mean * (mean + 1). ";
            throw new IllegalArgumentException(msg + inputs);
        }
        return params;
    }

    /**
     * Computes the parameters (shape and scale) by matching to mean and
     * variance element[0] = shape element[1] = scale
     *
     * @param moments: vector of distribution-fitting parameters. The mean will be fitted to the value of first argument,
     *                 moments[0], and the variance to moments[1].
     * @return parameters = {p, r}, an array of doubles, where p = mean/var and r = mean<sup>2</sup>/(var - mean)
     * @throws IllegalArgumentException if parameters cannot be fit; i.e. mean &le; 0, variance &le; 0,
     */
    public double[] getGammaParametersFromMoments(double... moments) throws IllegalArgumentException {
        double[] param = new double[2];
        double mean = this.getMean(moments);
        double var = this.getVariance(moments);
        String msg = this.areMomentsNegative(moments);
        double shape = (mean * mean) / (var);
        double scale = var / mean;

        param[0] = shape;
        param[1] = scale;

        return param;
    }

    /**
     * Fits a Binomial distribution to the provided mean and variance.
     *
     * @param moments vector of distribution-fitting parameters. The mean will be fitted to the value of first argument,
     *                moments[0], and the variance to moments[1].
     * @return parameters = {p, n}, an array of doubles, where p = var/mean and n = mean<sup>2</sup>/(mean - var).
     * @throws IllegalArgumentException if parameters cannot be fit; i.e. mean &le; 0, variance &le; 0, mean &le; var,
     *                                  or var &lt;mean(1 - mean)
     */
    public double[] getBinomialParametersFromMoments(double... moments) {
        double mean = this.getMean(moments);
        double var = this.getVariance(moments);
        double n = mean * mean / (mean - var);
        // round to nearest integer
        int trials = (int) (n + tol);
        double p = mean / trials;
        double[] params = new double[]{p, trials};
        if (!canMatchBinomial(moments)) {
            String msg = "";
            String inputs = areMomentsNegative(moments);
            if (var < mean * (1 - mean)) {
                msg = String.format("Variance too small; fitted n < 1 (calculated value n = %d [%.3f]). ", trials, n);
            }
            if (var >= mean) {
                msg += String.format("Variance too large; fitted p > 1 (calculated value p = %.3f). ", p);
            }
            msg += "To fit a B(n, p) distribution from an array of parameters," +
                    " the JSL requires that mean(1 - mean) <= variance < mean. ";
            throw new IllegalArgumentException(msg + inputs);

        }
        return params;
    }

    /**
     * Checks to see if moments are positive; if mean or variance is &le; 0, throws an exception.
     *
     * @param moments vector of distribution-fitting parameters. The mean will be checked against to the value of first
     *                argument, moments[0], and the variance against moments[1].
     * @return A message string giving the values provided for the mean and variance.
     * @throws IllegalArgumentException if mean &le; 0 or or var &le; 0.
     */
    protected String areMomentsNegative(double... moments) throws IllegalArgumentException {
        double mean = this.getMean(moments);
        double var = this.getVariance(moments);
        String inputs = String.format("You provided mean = %.2f and variance = %,.2f. ", mean, var);
        String msg = "";
        if (!this.isMeanPositive(moments)) {
            msg = "The mean must be > 0. ";
        }
        if (!this.isVariancePositive(moments)) {
            msg += "The variance must be > 0. ";
        }
        if (msg.length() >= 1) {
            throw new IllegalArgumentException(msg + inputs);
        }
        return inputs;
    }


    public LossFunctionDistributionIfc createFromMoments(Rules rule, double... moments) {
        double[] params = this.getParametersFromMoments(rule, moments);
        LossFunctionDistributionIfc distribution;
        switch (rule) {

            case BINOMIAL:
                distribution = new Binomial(params);
                break;
            case NEGATIVE_BINOMIAL:
                distribution = new NegativeBinomial(params);
                break;
            case GEOMETRIC:
                distribution = new Geometric(params);
                break;
            case POISSON:
                distribution = new PoissonLFD(params);
                break;
            case NORMAL:
                distribution = new Normal(params);
                break;
            case LOGNORMAL:
                distribution = new Lognormal(params);
                break;
            case EXPONENTIAL:
                distribution = new Exponential(params);
                break;
            case GAMMA:
            default:
                distribution = new Gamma(params);
        }
        return distribution;
    }
}
