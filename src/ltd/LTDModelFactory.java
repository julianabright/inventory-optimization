package ltd;


import distributions.*;
import jsl.utilities.distributions.LossFunctionDistributionIfc;
import jsl.utilities.distributions.MTP;
import jsl.utilities.distributions.Normal;
import jsl.utilities.distributions.Poisson;
//import jslmods.Gamma;
//import jslmods.*;

/**
 * This class sets up a leadtime demand (LTD) model from parameters of leadtime
 * and demand distributions. Several distribution choosing rules are implemented
 * or a distribution can be chosen directly.
 *
 * This is a singleton factory class and is meant to be the only way to
 * instantiate LTDModel objects.
 *
 * There are also a bunch of utility functions for use by the different rules.
 *
 * @author brightj
 */
public class LTDModelFactory {

    private double tol = 0.0001;
    private static LTDModelFactory instance = new LTDModelFactory();

    public enum Rules {

        ADAN("Adan's Rule"),
        GADR("Gamma Adan's Rule"),
        ZMADR("Zero-Modified Adan's Rule", 3),
        ZMADREXT("Extended Zero-Modified Adan's Rule", 3),
        SILVER("Silver's Rule"),
        NORMAL("Normal Distribution"),
        LOGNORMAL("Lognormal Distribution"),
        GAMMA("Gamma Distribution"),
        EXPONENTIAL("Exponential Distribution", 1),
        BINOMIAL("Binomial Distribution"),
        NEGATIVE_BINOMIAL("Negative Binomial Distribution"),
        GEOMETRIC("Geometric Distribution", 1),
        POISSON("PoissonLFD Distribution", 1),
        ZMBIN("Zero-Modified Binomial Distribution", 3),
        ZMNB("Zero-Modified Negative Binomial Distribution", 3),
        ZMPOI("Zero-Modified PoissonLFD Distribution"),
        MTP("Mixture of Two PoissonLFD Distributions"),
        EXP_LOW("LV-MLN"),
        EXP_HIGH("HV-MLN"),
        EXP_GAMMA("Gamma with better output"),
        DRP("Unconstrained DRP logic"),
        SMOOTH("Continuous Demand: Silver's Rule"),
        CONSTANT("Constant value: a Degenerate Distribution", 1),
        DEFAULT("Default: Extended Zero-Modified Adan's Rule", 3);

        String display;
        int nParameters = 2;

        Rules(String displayName) {
            this.display = displayName;
        }

        Rules(String displayName, int nParameters) {
            this.display = displayName;
            this.nParameters = nParameters;
        }

        public static Rules getRule(String rawName) {
            String ruleName = rawName.toUpperCase();
            try {
                return (Rules.valueOf(ruleName));
            } catch (IllegalArgumentException e) {
                return GAMMA;
            }
        }

        @Override
        public String toString() {
            return this.display;
        }

        public int getNParameters() {
            return this.nParameters;
        }
    }

    public static LTDModelFactory getInstance() {
        return instance;
    }

    protected DistributionFittingFactory ltdFitter;

    protected LTDModelFactory() {
        this.ltdFitter = DistributionFittingFactory.getInstance();
    }

    /**
     * Makes an LTDModel using the Gamma distribution
     *
     * @param moments Order: (muD, varD, muL, varL)
     * @return
     */
    public LTDModel ltdModel(double... moments) {
        return this.ltdModel("GAMMA", moments[0], moments[1], moments[2], moments[3]);
    }

    /**
     * Makes an LTDModel using the leadtime and demand moments directly.
     *
     * @param rule
     * @param demandMean
     * @param demandVar
     * @param leadtimeMean
     * @param leadtimeVar
     * @return
     */
    public LTDModel ltdModel(String rule, double demandMean, double demandVar, double leadtimeMean, double leadtimeVar) {
        LTDModelData data = new LTDModelData(rule, demandMean, demandVar, leadtimeMean, leadtimeVar);
        return ltdModel(data);
    }

    /**
     * Use this to change the rule for an LTDModel.
     *
     * @param rule
     * @param ltd
     * @return
     */
    public LTDModel ltdModel(String rule, LTDModel ltd) {
        return this.ltdModel(rule, ltd.getData());
    }

    /**
     * Creates a new LTDModel using a different rule for the same data.
     *
     * @param rule
     * @param data
     * @return
     */
    public LTDModel ltdModel(String rule, LTDModelData data) {
        LTDModelData newData = new LTDModelData(rule, data.demandMean, data.demandVariance, data.leadtimeMean, data.leadtimeVariance);
        return ltdModel(newData);
    }

    /**
     * Creates a leadtime demand (LTD) model from parameters of leadtime and
     * demand distributions.
     *
     * @param data - Parameters of the leadtime and demand distributions in a
     * handy LTDModelData object.
     * @return A fully-set-up LTDModel object.
     */
    public LTDModel ltdModel(LTDModelData data) {

        LTDModel ltd;
        String rule = data.rule.toUpperCase();
        double ltdMean = getLTDMean(data);
        double ltdVariance = getLTDVariance(data);
        double f0 = data.p0;
        LossFunctionDistributionIfc ltdDistribution = ltdDistribution(rule, ltdMean, ltdVariance, f0);

        Rules myRule = Rules.getRule(rule);
        ltd = new LTDModel(data, ltdDistribution);

        return ltd;
    }

    public LossFunctionDistributionIfc ltdDistribution(String rule,
            double mean, double variance, double f0) {
        LossFunctionDistributionIfc ltd;
        Rules fitting = Rules.getRule(rule);
        switch (fitting) {
            case EXP_LOW:
            case EXP_HIGH:
//                ltd = silversRule(mean, variance);
//                ltd = unmixedAdansRule(mean, variance);
                ltd = extendedZeroModifiedAdansRule(f0, mean, variance);
                break;
            case ADAN:
                ltd = adansRule(mean, variance);
                break;
            case ZMADR:
                ltd = zeroModifiedAdansRule(f0, mean, variance);
                break;
            case DEFAULT:
            case ZMADREXT:
                ltd = extendedZeroModifiedAdansRule(f0, mean, variance);
                break;
            case SMOOTH:
            case SILVER:
                ltd = silversRule(mean, variance);
                break;
            case NORMAL:
            case LOGNORMAL:
            case GAMMA:
            case EXPONENTIAL:
            case BINOMIAL:
            case NEGATIVE_BINOMIAL:
            case GEOMETRIC:
            case POISSON:
                ltd = ltdFitter.createFromMoments(fitting, mean, variance);
                break;
            case MTP:
                ltd = mixtureTwoPoissonDistribution(mean, variance);
            case ZMBIN:
                ltd = zeroModifiedBinomialDistribution(f0, mean, variance);
                break;
            case ZMNB:
                ltd = zeroModifiedNegativeBinomialDistribution(f0, mean, variance);
                break;
            case ZMPOI:
                ltd = zeroModifiedPoissonDistribution(f0, mean, variance);
                break;
            default:
                ltd = ltdFitter.createFromMoments(Rules.GAMMA, mean, variance);
        }
        return ltd;
    }

    /**
     * These functions set up the LTD distribution for each rule.
     *
     * @param mean
     * @param variance
     * @return A LossFunctionDistributionIfc object to add to the LTDModel.
     *
     * Adan's rule:
     */
    public LossFunctionDistributionIfc adansRule(double mean, double variance) {

        LossFunctionDistributionIfc ltdModel;

        double a = (getVarianceMeanRatio(mean, variance) - 1.0) / mean;

        if (a <= -1.0) {//Moment matching won't work
            ltdModel = ltdFitter.createFromMoments(Rules.GAMMA, mean, variance);
        } else if (a < -tol) {//use mixture of binomial
            ltdModel = MixtureOfBinomial.adansRule(mean, variance);
        } else if (a < tol) {//use PoissonLFD
            ltdModel = new Poisson(mean);
        } else if (a < 1.0) {//use mixture of negative binomial
            ltdModel = MixtureOfNegativeBinomial.adansRule(mean, variance);
        } else {//if a>=1 use mixture of geometric
            ltdModel = MixtureOfGeometric.adansRule(mean, variance);
        }
        return ltdModel;
    }

    /**
     * These functions set up the LTD distribution for each rule.
     *
     * @param mean
     * @param variance
     * @return A LossFunctionDistributionIfc object to add to the LTDModel.
     *
     * Adan's rule:
     */
    public LossFunctionDistributionIfc unmixedAdansRule(double mean, double variance) {

        LossFunctionDistributionIfc ltdModel;

        double a = (getVarianceMeanRatio(mean, variance) - 1.0) / mean;

        if (a <= -1.0) {//Moment matching won't work
            ltdModel = ltdFitter.createFromMoments(Rules.GAMMA, mean, variance);
        } else if (a < -tol) {//use regular binomial
            ltdModel = ltdFitter.createFromMoments(Rules.BINOMIAL, mean, variance);
        } else if (a < tol) {//use PoissonLFD
            ltdModel = ltdFitter.createFromMoments(Rules.POISSON, mean, variance);
        } else if (a < 1.0) {//use negative binomial
            ltdModel = ltdFitter.createFromMoments(Rules.NEGATIVE_BINOMIAL, mean, variance);
        } else {//if a>=1 use geometric
            ltdModel = ltdFitter.createFromMoments(Rules.GEOMETRIC, mean, variance);
        }
        return ltdModel;
    }

    public LossFunctionDistributionIfc zeroModifiedAdansRule(double f0, double mean, double variance) {
        LossFunctionDistributionIfc ltd0 = adansRule(mean, variance);

        return ZeroModifiedDistribution.modifyDistribution(f0, ltd0);
    }

    public LossFunctionDistributionIfc extendedZeroModifiedAdansRule(double f0, double mean, double variance) {
        if (f0 < 0.5) {
            return adansRule(mean, variance);
        } else {
            return zeroModifiedAdansRule(f0, mean, variance);
        }
    }

    /**
     * Silver's rule
     *
     * Use a normal distribution if coefficient of variation is below 0.5 and a
     * gamma distribution if above. The CV is stdev/mean.
     *
     * @param mean of the LTD (not of demand or leadtime)
     * @param variance of the LTD (not of demand or leadtime).
     * @return
     */
    public LossFunctionDistributionIfc silversRule(double mean, double variance) {
        if (getCoefficientOfVariation(mean, variance) > 0.5) {
            return ltdFitter.createFromMoments(Rules.GAMMA, mean, variance);
        } else {
            return new Normal(mean, variance);
        }
    }

    /**
     * Zero Modified Negative Binomial distribution
     *
     * The zero-modified negative binomial distribution is a mixture of a
     * degenerate distribution at 0 and a negative binomial distribution.
     *
     * Rule string: "zmnb"
     *
     * @param f0 the frequency of zero demand in the data.
     * @param mean of the LTD (not of demand or leadtime)
     * @param variance of the LTD (not of demand or leadtime).
     * @return an ZM-Negative Binomial distribution with appropriate parameters
     * //TODO
     */
    public LossFunctionDistributionIfc zeroModifiedNegativeBinomialDistribution(double f0, double mean, double variance) {
        LossFunctionDistributionIfc ltd = ltdFitter.createFromMoments(Rules.NEGATIVE_BINOMIAL, mean, variance);
        ltd = ZeroModifiedDistribution.modifyDistribution(f0, ltd);
        return ltd;
    }

    //<editor-fold defaultstate="collapsed" desc="comment">
    //    /**
    //     * Binomial distribution
    //     *
    //     * Rule string: "binomial" or "bin"
    //     *
    //     * @param mean of the LTD (not of demand or leadtime)
    //     * @param variance of the LTD (not of demand or leadtime).
    //     * @return an Negative Binomial(r, p) distribution with p=1-variance/mean
    //     * and n=mean * mean / (mean - variance).
    //     */
    //    public LossFunctionDistributionIfc binomialDistribution(double mean, double variance) {
    //        double p = 1.0 - variance / mean;
    //        double n = mean * mean / (mean - variance);
    //        return new Binomial(p, (int) (n + 0.5));
    //    }
    //
    //    /**
    //     * Geometric distribution
    //     *
    //     * Rule string: "geometric", "geom", or "geo"
    //     *
    //     * @param mean of the LTD (not of demand or leadtime)
    //     * @param variance of the LTD (not of demand or leadtime).
    //     * @return a Geometric(p) distribution with p=1 / (mean + 1). The LTD
    //     * variance isn't used at all. Note that this geometric dist. starts from 0.
    //     */
    //    public LossFunctionDistributionIfc geometricDistribution(double mean, double variance) {
    //        return new Geometric(1.0 / (mean + 1.0));
    //    }
    //</editor-fold>
    /**
     * Zero Modified Binomial distribution
     *
     * The zero-modified binomial distribution is a mixture of a degenerate
     * distribution at 0 and a binomial distribution.
     *
     * Rule string: "zmbin"
     *
     * @param mean of the LTD (not of demand or leadtime)
     * @param variance of the LTD (not of demand or leadtime).
     * @return an ZM-Binomial distribution with appropriate parameters //TODO
     */
    public LossFunctionDistributionIfc zeroModifiedBinomialDistribution(double f0, double mean, double variance) {
        LossFunctionDistributionIfc ltd = ltdFitter.createFromMoments(Rules.BINOMIAL, mean, variance);
        ltd = ZeroModifiedDistribution.modifyDistribution(f0, ltd);
        return ltd;
    }

    /**
     * Zero Modified PoissonLFD distribution
     *
     * The zero-modified poisson distribution is a mixture of a degenerate
     * distribution at 0 and a poisson distribution.
     *
     * Rule string: "zmp"
     *
     * @param mean of the LTD (not of demand or leadtime)
     * @param variance of the LTD (not of demand or leadtime).
     * @return an ZM-PoissonLFD distribution with appropriate parameters //TODO
     */
    public LossFunctionDistributionIfc zeroModifiedPoissonDistribution(double f0, double mean, double variance) {
        LossFunctionDistributionIfc ltd = ltdFitter.createFromMoments(Rules.POISSON, mean, variance);
        ltd = ZeroModifiedDistribution.modifyDistribution(f0, ltd);
        return ltd;
    }

    public LossFunctionDistributionIfc mixtureTwoPoissonDistribution(double mean, double var) {
        double A = Math.floor(mean - var);
        double p = Math.sqrt(mean - var - A);
        double rate = mean - A - p;
        MTP ltd = new MTP(1-p, A, rate);
        return ltd;
    }

    /**
     * Calculates the LTD mean from the demand and leadtime means.
     *
     * Formula: mean_LTD = mean_D * mean_L
     *
     * @param data - the demand and leadtime parameters.
     * @return the mean of the LTD distribution.
     */
    public double getLTDMean(LTDModelData data) {
        return getLTDMean(data.demandMean, data.leadtimeMean);
    }

    public double getLTDMean(double demandMean, double leadtimeMean) {
        return demandMean * leadtimeMean;
    }

    /**
     * Calculates the LTD mean from the demand and leadtime means.
     *
     * Formula: var_LTD = mean_L * var_D + mean_D<sup>2</sup> * mean_L
     *
     * @param data - the demand and leadtime parameters.
     * @return the variance of the LTD distribution.
     */
    public double getLTDVariance(LTDModelData data) {
        double muD = data.demandMean;
        double varD = data.demandVariance;
        double muL = data.leadtimeMean;
        double varL = data.leadtimeVariance;
        return getLTDVariance(muD, varD, muL, varL);
    }

    public double getLTDVariance(double demandMean, double demandVariance,
            double leadtimeMean, double leadtimeVariance) {
        return (leadtimeMean * demandVariance + Math.pow(demandMean, 2.0) * leadtimeVariance);
    }

    /**
     * The Variance Mean Ratio is used in Adan's rule.
     *
     * VMR = var/mean
     *
     * @param mean of the LTD (not of demand or leadtime)
     * @param variance of the LTD (not of demand or leadtime).
     * @return VMR
     */
    public double getVarianceMeanRatio(double mean, double variance) {
        return (variance / mean);
    }

    /**
     * Coefficient of variation
     *
     * CV = stdDev/mean or sqrt(var)/mean. It is used for Silver's rule.
     *
     * @param mean of the LTD (not of demand or leadtime)
     * @param variance of the LTD (not of demand or leadtime).
     * @return CV
     */
    public double getCoefficientOfVariation(double mean, double variance) {
        double standardDeviation = Math.sqrt(variance);
        return (standardDeviation / mean);
    }
}
