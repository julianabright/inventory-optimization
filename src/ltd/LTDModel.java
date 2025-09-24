/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package ltd;

import jsl.utilities.distributions.Distribution;
import jsl.utilities.distributions.LossFunctionDistributionIfc;

import java.util.Formatter;
import java.util.Locale;

/**
 * This class is represents the demand during leadtime for an item. It is a
 * component of Policy and SKU classes. The class basically extends JSL's
 * Distribution and keeps track of the original demand and leadtime moments.
 *
 * Note that LTDModels are meant to be constructed using the factory, not
 * directly.
 *
 * Thanks to the GADR rule, we have to subclass LTDModel. See
 *
 * @GammaAdansRule for explanation.
 *
 * @author brightj
 */
public class LTDModel extends Distribution implements LossFunctionDistributionIfc {

    protected LossFunctionDistributionIfc ltd;
    private double meanLeadtime, varLeadTime;
    private LTDModelData data;
    private double continuityCorrection;

    /**
     * This constructor is meant to be called by the factory, not directly.
     *
     * @param data The LTD data from the client (immutable).
     * @param ltdDistribution The JSL object representing the LTD distribution.
     */
    public LTDModel(LTDModelData data, LossFunctionDistributionIfc ltdDistribution) {
        this.ltd = ltdDistribution;
        this.data = data;
        this.meanLeadtime = data.leadtimeMean;
        this.varLeadTime = data.leadtimeVariance;
        continuityCorrection = 0;
//        if (ltdDistribution instanceof PMFIfc) { //What about Mixture Distributions?
//            this.continuityCorrection = 1.0;
//        } else {
//            this.continuityCorrection = 0.0;
//        }
    }

    public double getZeroFrequency() {
        return data.p0;
    }

    public String getRule() {
        return data.rule;
    }

    public double getLeadtimeVariance() {
        return varLeadTime;
    }

    public double getLeadtimeMean() {
        return meanLeadtime;
    }

    public double getDemandVariance() {
        return data.demandVariance;
    }

    public double getDemandMean() {
        return data.demandMean;
    }

    @Override
    public double getVariance() {
        return ltd.getVariance();
    }

    @Override
    public double secondOrderLossFunction(double x) {
        return ltd.secondOrderLossFunction(x);
    }

    @Override
    public double getMean() {
        return ltd.getMean();
    }

    @Override
    public double firstOrderLossFunction(double x) {
        return ltd.firstOrderLossFunction(x);
    }

    public void setParameters(double[] parameters) {
    }

    public double[] getParameters() {
        return ((Distribution) ltd).getParameters();
    }

    //    @Override
//    public String getName() {
//        return this.getData().rule;
//    }

//    public double pdf(double v) {
//        return this.getLTDModel().pdf(v);
//    }

    //    @Override
//    public long getId() {
//        return ltd.getId();
//    }
//
//    @Override
//    public void setControls(Controls controls) {
//        ltd.setControls(controls);
//    }
//
//    @Override
//    public Controls makeControls() {
//        return ltd.makeControls();
//    }

    @Override
    public double invCDF(double p) {
        return ltd.invCDF(p);
    }

    @Override
    public double complementaryCDF(double x) {
        return ltd.complementaryCDF(x);
    }

    @Override
    public double cdf(double x1, double x2) {
        return ltd.cdf(x1, x2);
    }

    @Override
    public double cdf(double x) {
        return ltd.cdf(x);
    }

    public LossFunctionDistributionIfc getLTDModel() {
        return ltd;
    }

    public LTDModelData getData() {
        return data;
    }

    /**
     * This function is provided to insulate the Policy classes from the details
     * of the LTD distribution. The value is used in
     * CorePerformanceIfc.getExpectedInventoryOnHand().
     *
     * @return for a continuous distribution, 0.0; for a discrete, 1.0
     */
    public double getContinuityCorrection() {
        return continuityCorrection;
    }

    public boolean isContinuous() {
        return this.continuityCorrection < 0.1;
    }

    public boolean isDiscrete() {
        return this.continuityCorrection > 0.9;
    }

    protected void setContinuityCorrection(double c) {
        this.continuityCorrection = c;
    }

    public LTDModel newInstance() {
        return new LTDModel(this.getData(), ltd);
    }

    public void setLeadtime(double moreTime) {
        setLeadtime(data.leadtimeMean + moreTime, data.leadtimeVariance);
    }

    public void setMoments(double mean, double var) {
        this.data = new LTDModelData(data.rule, mean, var, 1, 0);
        LTDModelFactory factory = LTDModelFactory.getInstance();
        this.ltd = factory.ltdModel(this.data);
    }

    public void setLeadtime(double meanLeadtime, double varLeadtime) {
        this.meanLeadtime = meanLeadtime;
        this.varLeadTime = varLeadtime;
        this.data = new LTDModelData(data.rule, data.demandMean, data.demandVariance, meanLeadtime, varLeadtime);
        LTDModelFactory factory = LTDModelFactory.getInstance();
        double mean = factory.getLTDMean(getDemandMean(), meanLeadtime);
        double variance = factory.getLTDVariance(getDemandMean(),
                getDemandVariance(), meanLeadtime, varLeadtime);
        this.ltd = factory.ltdDistribution(data.rule, mean, variance, data.p0);
    }

    public void setData(double meanDemand, double varDemand, double meanLeadtime, double varLeadtime) {
        this.meanLeadtime = meanLeadtime;
        this.varLeadTime = varLeadtime;
        this.data = new LTDModelData(data.rule, meanDemand, varDemand, meanLeadtime, varLeadtime);
        LTDModelFactory factory = LTDModelFactory.getInstance();
        this.ltd = factory.ltdModel(data);
    }

    @Override
    public boolean equals(Object o) {
        boolean same;
        if (o == this) {
            same = true;
        } else {
            if (o instanceof LTDModel) {
                same = equals((LTDModel) o);
            } else {
                same = false;
            }
        }
        return same;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 31 * hash + (this.data != null ? this.data.hashCode() : 0);
        return hash;
    }

    public boolean equals(LTDModel l) {
        return data.equals(l.getData());
    }

    public String headers() {
        return "Rule, Distribution, L, LTD Mean, LTD Variance";
    }

    public String csv() {
        StringBuilder report = new StringBuilder(this.getRule());
        Formatter formatter = new Formatter(report, Locale.US);
//        formatter.format(", %s", this.getName());
        formatter.format(", %3.3f", this.getDemandMean());
        formatter.format(", %3.3f", this.getDemandVariance());
        formatter.format(", %3.3f", this.getLeadtimeMean());
        formatter.format(", %3.3f", this.getLeadtimeVariance());
        return report.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(data.toString());
        sb.append("\nLTD Distribution: ");
        sb.append(ltd.toString());
        sb.append("\n");
        sb.append(String.format("Mean: %3.3f, Variance: %3.3f", getMean(), getVariance()));
        return sb.toString();
    }
}
