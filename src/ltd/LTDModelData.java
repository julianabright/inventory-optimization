package ltd;

/**
 * Data for demand and leadtime processes. This will be exposed in the WS (i.e.
 * will be passed by clients). The class is meant to be data-only and immutable.
 * The LTDModelData object passed in by the client ends up as a component of
 * LTDModel.
 *
 * <p><strong>Warning</strong>This webservice works with <em>variance</em>, not
 * standard deviation. It is the client's responsibility to convert parameters
 * before calling the webservice.</p>
 *
 * @author brightj
 */
public class LTDModelData {

    /**
     * The frequency of zero demand (e.g. number of zeros/total number of
     * datapoints). Not yet implemented.
     */
    public final double p0;
    /**
     * Mean of the demand distribution per time period, in units.
     */
    public final double demandMean;
    /**
     * Variance of the demand distribution per time period. <strong>NB:</strong>
     * This webservice works with <em>variance</em>, not standard deviation. It
     * is the client's responsibility to convert parameters before calling the
     * webservice.
     */
    public final double demandVariance;
    /**
     * Mean of the replenishment lead time distribution per time period.
     *
     * <p>It is the client's responsibility to ensure that the leadtime is
     * expressed in the same time units as the demand. The webservice does not
     * convert time periods.</p>
     */
    public final double leadtimeMean;
    /**
     * Variance of the replenishment lead time distribution in time periods.
     *
     * <p><strong>NB:</strong> This webservice works with <em>variances</em>,
     * not standard deviation. It is the client's responsibility to convert
     * parameters before calling the webservice.</p>
     *
     * <p>It is the client's responsibility to ensure that the leadtime is
     * expressed in the same time units as the demand. The webservice does not
     * convert time periods.</p>
     */
    public final double leadtimeVariance;
    /**
     * A string that tells the service which rule to use to create the leadtime
     * demand distribution. If omitted, the normal distribution will be used.
     */
    public final String rule;

    public LTDModelData() {
        this("gamma", 1, 1, 1, 0);
    }

    /**
     * Creates a LTDModelData object, which stores the parameter values for the
     * leadtime demand distribution. This object has no behavior. The rule can
     * take the values below. Other strings are interpreted as the Gamma
     * distribution. For more details on the rules, see "moment-matching.pdf".
     *
     * <dl> <dt>"adan"</dt> <dd> Adan's Rule: mixtures of discrete
     * distributions, with Gamma as a fallback. </dd> <dt>"gadr"</dt> <dd>Gamma
     * - Adan's Rule: When the reorder point is negative, use Gamma; otherwise,
     * use Adan's rule </dd> <dt> "zmadr" </dt> <dd> Zero-modified Adan's rule:
     * In Adan's rule use zero-modified versions of each distribution. </dd>
     * <dt>"zmadrext"</dt> <dd> For intermittant demand (i.e. demand occurs in
     * less than half the periods), use Zero-Modified Adan's Rule. Otherwise,
     * use Adan's Rule directly. </dd> <dt>"silver"</dt> <dd> Silver's rule: Use
     * the Normal distribution when the coefficient of variation is below 0.5
     * and the Gamma otherwise.</dd> <dt>"normal"</dt> <dd>Normal
     * distribution</dd> <dt>"lognormal"</dt> <dd>Lognormal distribution</dd>
     * <dt>"gamma"</dt> <dd>Gamma distribution</dd> <dt>"exponential"</dt>
     * <dd>Exponential distribution</dd> <dt>"binomial"</dt> <dd>Binomial
     * distribution</dd> <dt>"negative_binomial"</dt> <dd>Negative binomial
     * distribution</dd> <dt>"geometric"</dt> <dd>Geometric distribution</dd>
     * <dt>"poisson"</dt> <dd>PoissonLFD distribution</dd> <dt>"zmbin"</dt>
     * <dd>Zero-modified Binomial distribution</dd> <dt>"zmnb"</dt>
     * <dd>Zero-modified Negative Binomial distribution</dd> <dt>"zmpoi"</dt>
     * <dd>Zero-modified PoissonLFD distribution</dd> </dl>
     *
     * @param rule is a string with the distribution to use or
     * distribution-choosing rule. The possible choices are listed above.:
     *
     * @param parameters is an array of 4-5 elements. The last element is the
     * frequency of zeros in the data and is optional (it will be set at 0 if
     * omitted. The first four elements are demand mean, demand variance,
     * leadtime mean, and leadtime variance.
     *
     * <em>This program uses <strong>variance,</strong> not standard deviation.
     * Make sure you pass in Var(D) and Var(L)</em>.
     */
    public LTDModelData(String rule, Double[] parameters) {
        if (rule == null) {
            throw new IllegalArgumentException("rule: missing and must be supplied.");
        }
        try {
            this.rule = rule;
            LTDModelFactory.Rules.valueOf(rule.toUpperCase());
        } catch (IllegalArgumentException ex) {
            String s = "rule: Unrecognized rule name. You supplied " + rule + ".";
            throw new IllegalArgumentException(s);
        }

//        Queue<String> fields = new LinkedList<String>(Arrays.asList("demandMean", "demandVariance", "leadtimeMean", "leadtimeVariance"));
//        for (Double value : parameters) {
//            String field = fields.remove();
//            if (value == null) {
//                throw new IllegalArgumentException(field + ": is missing and must be supplied.");
//            } else {
//                if (value < 0.0) {
//                    String s = field + ": Must not be negative. Input is " + value + ".";
//                    throw new IllegalArgumentException(s);
//                }
//            }
//        }
        boolean needP0 = rule.toUpperCase().startsWith("Z");
        double probabilityZeroDemand = 0.0;

        if (needP0) {
            try {
                probabilityZeroDemand = parameters[4];
                boolean validP0 = probabilityZeroDemand >= 0.0 && probabilityZeroDemand <= 1.0;
                if (!validP0) {
                    String s = "p0: Must be between 0 and 1. Input is " + parameters[4] + ".";
                    throw new IllegalArgumentException(s);
                }
            } catch (ArrayIndexOutOfBoundsException ex) {
                String s = "p0: Missing but the rule (" + rule + ") requires it.";
                throw new IllegalArgumentException(s);
            }
        }

        this.p0 = probabilityZeroDemand;
        this.demandMean = parameters[0];
        this.demandVariance = parameters[1];
        this.leadtimeMean = parameters[2];
        this.leadtimeVariance = parameters[3];
    }

    public LTDModelData(String rule,
            double demandMean, double demandVariance,
            double leadtimeMean, double leadtimeVariance) {
        this(rule, 0, demandMean, demandVariance, leadtimeMean, leadtimeVariance);
    }

    /**
     * @param rule is a string with the distribution to use or
     * distribution-choosing rule.
     *
     * @param probabilityZeroDemand is the frequency of zero demand in the data
     * @param demandMean is the mean of the demand process.
     * @param demandVariance is the variance of the demand process.
     * <strong>Note:</strong> Be sure to provide variance, not standard
     * deviation.
     * @param leadtimeMean is the mean of the replenishment process.
     * @param leadtimeVariance is the variance of the replenishment process.
     * <strong>Note:</strong> Be sure to provide variance, not standard
     * deviation.
     *
     * <em>This program uses <strong>variance,</strong> not standard deviation.
     * Make sure you pass in Var(D) and Var(L)</em>.
     */
    public LTDModelData(String rule, double probabilityZeroDemand,
            double demandMean, double demandVariance,
            double leadtimeMean, double leadtimeVariance) {
        this(rule, new Double[]{demandMean, demandVariance, leadtimeMean, leadtimeVariance, probabilityZeroDemand});
    }

    public double getDemandMean() {
        return demandMean;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LTDModelData that = (LTDModelData) o;
        return Double.compare(that.p0, p0) == 0 &&
                Double.compare(that.getDemandMean(), getDemandMean()) == 0 &&
                Double.compare(that.demandVariance, demandVariance) == 0 &&
                Double.compare(that.leadtimeMean, leadtimeMean) == 0 &&
                Double.compare(that.leadtimeVariance, leadtimeVariance) == 0 &&
                rule.equals(that.rule);
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 29 * hash + (int) (Double.doubleToLongBits(this.p0) ^ (Double.doubleToLongBits(this.p0) >>> 32));
        hash = 29 * hash + (int) (Double.doubleToLongBits(this.demandMean) ^ (Double.doubleToLongBits(this.demandMean) >>> 32));
        hash = 29 * hash + (int) (Double.doubleToLongBits(this.demandVariance) ^ (Double.doubleToLongBits(this.demandVariance) >>> 32));
        hash = 29 * hash + (int) (Double.doubleToLongBits(this.leadtimeMean) ^ (Double.doubleToLongBits(this.leadtimeMean) >>> 32));
        hash = 29 * hash + (int) (Double.doubleToLongBits(this.leadtimeVariance) ^ (Double.doubleToLongBits(this.leadtimeVariance) >>> 32));
        hash = 29 * hash + (this.rule != null ? this.rule.hashCode() : 0);
        return hash;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Rule: ");
        sb.append(rule);
        sb.append("\nDemand - mean: ");
        sb.append(String.format("%3.3f, variance: %3.3f", demandMean, demandVariance));
        sb.append("\nLeadtime - mean: ");
        sb.append(String.format("%3.3f, variance: %3.3f", leadtimeMean, leadtimeVariance));
        if (p0 > 0) {
            sb.append(String.format("\nFrequency of zero demand: %.3f", p0));
        }
        return sb.toString();
    }
}
