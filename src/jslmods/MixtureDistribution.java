/*
 * Copyright (c) 2007, Manuel D. Rossetti (rossetti@uark.edu)
 *
 * Contact:
 *	Manuel D. Rossetti, Ph.D., P.E.
 *	Department of Industrial Engineering
 *	University of Arkansas
 *	4207 Bell Engineering Center
 *	Fayetteville, AR 72701
 *	Phone: (479) 575-6756
 *	Email: rossetti@uark.edu
 *	Web: www.uark.edu/~rossetti
 *
 * This file is part of the JSL (a Java Simulation Library). The JSL is a framework
 * of Java classes that permit the easy development and execution of discrete event
 * simulation programs.
 *
 * The JSL is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * The JSL is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with the JSL (see file COPYING in the distribution);
 * if not, write to the Free Software Foundation, Inc., 51 Franklin St, Fifth Floor,
 * Boston, MA  02110-1301  USA, or see www.fsf.org
 *
 */
package jslmods;

import jsl.utilities.Interval;
import jsl.utilities.distributions.ContinuousDistributionIfc;
import jsl.utilities.distributions.Distribution;
import jsl.utilities.distributions.LossFunctionDistributionIfc;
import jsl.utilities.distributions.Normal;
import jsl.utilities.math.FunctionIfc;
import jsl.utilities.rootfinding.BisectionRootFinder;

import java.util.*;
import java.util.Map.Entry;

/**
 * Represents a mixture distribution with two components. Possibly this class is
 * trying to use the Composite pattern. 
 *
 * @author bright
 */
public class MixtureDistribution extends Distribution implements MixtureDistributionIfc, LossFunctionDistributionIfc, ContinuousDistributionIfc {

    protected double myMixProb1;
    protected double myMixProb2;
    protected LossFunctionDistributionIfc D1;
    protected LossFunctionDistributionIfc D2;
    protected double[] parameter;
    protected InvCDFRootfindingFunction f = new InvCDFRootfindingFunction(0.5);
    protected double tol = 0.0001;

    public MixtureDistribution() {
        this(0.5, new Normal(), new Normal());
    }

    /**
     * Constructs a mixture of two distributions with mixing probabilities
     * 1-mixProb and mixProb.
     *
     * @param mixProb - mixing probability;
     * @param d1 - fist distribution;
     * @param d2 - second distribution;
     */
    public MixtureDistribution(double mixProb, LossFunctionDistributionIfc d1, LossFunctionDistributionIfc d2) {
        super("Mixture");

        myMixProb1 = mixProb;
        myMixProb2 = 1 - myMixProb1;

        Distribution dA = (Distribution) d1;
        Distribution dB = (Distribution) d2;

        double[] param1 = dA.getParameters();
        double[] param2 = dB.getParameters();

        D1 = (LossFunctionDistributionIfc) dA.newInstance();
        D2 = (LossFunctionDistributionIfc) dB.newInstance();
//
//        if (D1 instanceof PDFIfc && D2 instanceof PMFIfc) { //swap so that D1 is discrete
//            LossFunctionDistribution temp = D2;
//            D2 = D1;
//            D1 = temp;
//            myMixProb1 = myMixProb2;
//            myMixProb2 = 1 - myMixProb1;
//        }
    }

    /**
     * Constructs a mixture of two Normals with array of parameters
     *
     *
     * parameters[0] - mixing probability; parameters[1] - mean for first
     * Normal; parameters[2] - variance for first Normal; parameters[3] - mean
     * for second Normal; parameters[4] - variance for second Normal;
     *
     * @param parameters
     */
    public MixtureDistribution(double[] parameters) {
        this(parameters[0], new Normal(parameters[1], parameters[2]),
                new Normal(parameters[3], parameters[4]));
    }

    /**
     * Returns a new instance of the random source with the same parameters but
     * an independent generator
     *
     * @return
     */
    public MixtureDistribution newInstance() {
        return (new MixtureDistribution(myMixProb1, D1, D2));
    }

    @Override
    public double cdf(double x) {
        return myMixProb1 * D1.cdf(x) + myMixProb2 * D2.cdf(x);
    }

    @Override
    public double cdf(double x1, double x2) {
        return 0;
    }

    @Override
    public double getMean() {

        return myMixProb1 * D1.getMean() + myMixProb2 * D2.getMean();
    }

    /**
     * Returns an array of parameters for both distributions. The underlying
     * distributions have <i>n</i> and <i>m</i> parameters respectively.
     * parameters[0] - mixing probability; parameters[1]-[n] - parameters for
     * first distribution; parameters[n+1]-[m+n+1] - parameters for second
     * distribution;
     *
     * @return
     */
    @Override
    public double[] getParameters() {
        Distribution d1 = (Distribution) D1;
        Distribution d2 = (Distribution) D2;
        double[] x = d1.getParameters();
        double[] y = d2.getParameters();
        double[] z = new double[x.length + y.length + 1];

        z[0] = myMixProb1;
        for (int i = 1; i <= x.length; i++) {
            z[i] = x[i - 1];
        }
        for (int i = x.length + 1; i <= x.length + y.length; i++) {
            z[i] = y[i - x.length - 1];
        }


        return z;
    }

    @Override
    public double pdf(double v) {
        double p = this.getMixtureProbability();
        ContinuousDistributionIfc d1 = (ContinuousDistributionIfc) this.getFirstPartialDistribution();
        ContinuousDistributionIfc d2 = (ContinuousDistributionIfc) this.getSecondPartialDistribution();
        return p * d1.pdf(v) + (1 - p) * d2.pdf(v);
    }

    @Override
    public double getVariance() {
        double sq = myMixProb1 * myMixProb2 * Math.pow(D1.getMean() - D2.getMean(), 2.0);
        return myMixProb1 * D1.getVariance() + myMixProb2 * D2.getVariance() + sq;


    }

    private double invCDFDiscrete(double p) {

        double min = Math.floor(Math.min(D1.invCDF(p), D2.invCDF(p)));
        double max = Math.ceil(Math.max(D1.invCDF(p), D2.invCDF(p)));
        int range = (int) (max - min);
        while (range > 0) {
            if (p > this.cdf(min + range)) {
                min += range;
            } else {
                range /= 2;
            }
        }
        return min;
    }

    private double invCDFMixed(double p) {
        double i = invCDFDiscrete(p);
        ContinuousDistributionIfc d1 = (ContinuousDistributionIfc) this.getFirstPartialDistribution();
        double l = cdf(i) - myMixProb1 * d1.pdf(i);
        if (p <= l) {
            f.setP(p);
            BisectionRootFinder b = new BisectionRootFinder(f, i - 1, i);
            b.evaluate();
            return b.getResult();
        } else {
            return i;
        }
    }

    private double invCDFContinuous(double p) {
        f.setP(p);

        double lb = Math.min(D1.invCDF(p), D2.invCDF(p));
        double ub = Math.max(D1.invCDF(p), D2.invCDF(p));

        if (Double.compare(lb, ub) == 0) {
            return lb;
        } else {
            BisectionRootFinder b = new BisectionRootFinder(f, lb, ub);

            b.evaluate();
            return b.getResult();


        }
    }

    @Override
    public Interval getDomain() {
        return null;
    }

    private class InvCDFRootfindingFunction implements FunctionIfc {

        private double p;

        public InvCDFRootfindingFunction(double p) {
            this.p = p;
        }

        @Override
        public double fx(double x) {
            return myMixProb1 * D1.cdf(x) + myMixProb2 * D2.cdf(x) - p;
        }

        public void setP(double p) {
            this.p = p;
        }
    }

    @Override
    public double invCDF(double p) {
        if ((p < 0.0) || (p > 1.0)) {
            throw new IllegalArgumentException("Supplied probability was " + p + " Probability must be [0,1)");
        }
        //if(JSLMath.equal(p, 1.0))
        //throw new IllegalArgumentException("Supplied probability was 1.0 Probability must be [0,1)");

        return this.invCDFContinuous(p);
//        if (D1 instanceof PDFIfc) {
//            if (D2 instanceof PDFIfc) {
//                return invCDFContinuous(p);
//            } else {
//                return invCDFMixed(p);
//            }
//        } else {
//            if (D2 instanceof PDFIfc) {
//                return invCDFMixed(p);
//            } else {
//                return invCDFDiscrete(p);
//            }
//        }
    }

    @Override
    public void setParameters(double[] parameters) {
        if (parameters == null) {
            throw new IllegalArgumentException("The parameters array was null");
        }
        int nParameters = this.getParameters().length;
        if (parameters.length != nParameters) {
            String msg = "Not enough parameters were passed in. Needed " + nParameters
                    + ", got " + parameters.length;

            throw new IllegalArgumentException(msg);
        }

        Distribution d1 = (Distribution) D1;
        Distribution d2 = (Distribution) D2;
        double[] d1params = new double[d1.getParameters().length];
        double[] d2params = new double[d2.getParameters().length];
        for (int i = 0; i < d1params.length; i++) {
            d1params[i] = parameters[i + 1];

        }
        for (int i = 0; i < d2params.length; i++) {
            d2params[i] = parameters[i + d1params.length + 1];

        }
        setParameters(parameters[0], d1params, d2params);
    }

    @Override
    public double complementaryCDF(double x) {
        return myMixProb1 * D1.complementaryCDF(x) + myMixProb2 * D2.complementaryCDF(x);
    }

    @Override
    public double firstOrderLossFunction(double x) {

        return myMixProb1 * D1.firstOrderLossFunction(x) + myMixProb2 * D2.firstOrderLossFunction(x);
    }

    @Override
    public double secondOrderLossFunction(double x) {

        return myMixProb1 * D1.secondOrderLossFunction(x) + myMixProb2 * D2.secondOrderLossFunction(x);
    }

    public void setParameters(double mixProbability, double[] param1, double[] param2) {

        if (mixProbability > 1.0) {
            throw new IllegalArgumentException("Mixing probability should be between 0 and 1");
        }
        myMixProb1 = mixProbability;
        myMixProb2 = 1 - myMixProb1;
        parameter = new double[1];

        Distribution d1 = (Distribution) D1;
        Distribution d2 = (Distribution) D2;
        d1.setParameters(param1);
        d2.setParameters(param2);
    }

    public static void test(MixtureDistribution md, double v) {
        double p = md.cdf(v);
        double x = md.invCDF(p);
        System.out.println("F(" + v + "): " + p);
        System.out.println("F(" + p + "): " + x);
    }

    public LossFunctionDistributionIfc[] getComponentDistributions() {
        LossFunctionDistributionIfc[] results = {D1, D2};
        return results;
    }

    //<editor-fold defaultstate="collapsed" desc="comment">
    //    @Override
    //    public boolean equals(Object obj) {
    //        if (this == obj) {
    //            return true;
    //        } else {
    //            if (obj instanceof MixtureDistribution) {
    //                return isIID((MixtureDistribution) obj);
    //            } else {
    //                return false;
    //            }
    //        }
    //    }
    //
    //    public boolean isIID(MixtureDistribution m) {
    //        boolean iid;
    //        System.out.println("local isIID");
    //        LossFunctionDistribution[] d = m.getComponentDistributions();
    //        LossFunctionDistribution m1 = d[0];
    //        LossFunctionDistribution m2 = d[1];
    //        String m1name = m1.getClass().getCanonicalName();
    //        String m2name = m2.getClass().getCanonicalName();
    //        String d1name = D1.getClass().getCanonicalName();
    //        String d2name = D2.getClass().getCanonicalName();
    //        Double mix = m.getParameters()[0];
    //        if (m1name.equals(d2name) && m2name.equals(d1name)) {
    //            mix = 1 - mix;
    //            m1 = d[1];
    //            m2 = d[0];
    //            m1name = m1.getClass().getCanonicalName();
    //            m2name = m2.getClass().getCanonicalName();
    //        }
    //        if (m1name.equals(d1name) && m2name.equals(d2name) && mix.equals(myMixProb1)) {
    //            iid = D1.equals(m1) && D2.equals(m2);
    //        } else {
    //            iid = false;
    //        }
    //        return iid;
    //    }
    //
    //    public static void main(String[] args) {
    //        MixtureDistribution m1 = new MixtureDistribution();
    //        MixtureDistribution m2 = new MixtureDistribution();
    //        Normal n1 = new Normal();
    //        Normal n2 = new Normal();
    //        MixtureDistribution m3 = new MixtureDistribution(.25, m1, m2);
    //        MixtureDistribution m4 = new MixtureDistribution(.25, m2, m1);
    //        PoissonLFD p = new PoissonLFD(1);
    //        MixtureDistribution m5 = new MixtureDistribution(.25, n1, p);
    //        MixtureDistribution m6 = new MixtureDistribution(.75, p, n1);
    //        Distribution[] ex = {m1, m2, n1, n2, m3, m4, p, m5, m6};
    //        StringBuilder hc = new StringBuilder("Hashcodes: ");
    //        String header = "Dist1 \t Dist 2 \t isIID \t equals()";
    //
    //        for (Distribution d : ex) {
    //            hc.append(d.hashCode());
    //            hc.append(", ");
    //        }
    //        System.out.println(hc);
    //        System.out.println(header);
    //        for (Distribution d1 : ex) {
    //            String name = d1.getName();
    //            for (Distribution d2 : ex) {
    //                StringBuilder line = new StringBuilder(name);
    //                line.append("\t");
    //                line.append(d2.getName());
    //                line.append("\t");
    //                line.append(d1.isIID(d2));
    //                line.append("\t");
    //                line.append(d1.equals(d2));
    //                System.out.println(line);
    //            }
    //        }
    //    }
    //</editor-fold>
    protected class AddHashMap<K> extends HashMap<K, Double> {

        @Override
        public Double put(K key, Double value) {
            Double update;
            if (this.containsKey(key)) {
                update = this.get(key) + value;
            } else {
                update = value;
            }
            return super.put(key, update);
        }
    }

    @Override
    public LossFunctionDistributionIfc getFirstPartialDistribution() {
        return D1;
    }

    public void setFirstPartialDistribution(LossFunctionDistributionIfc d) {
        this.D1 = d;
    }

    @Override
    public LossFunctionDistributionIfc getSecondPartialDistribution() {
        return D2;
    }

    public void setSecondPartialDistribution(LossFunctionDistributionIfc d) {
        this.D2 = d;
    }

    @Override
    public double getMixtureProbability() {
        return myMixProb1;
    }

    @Override
    public Iterator<Entry<LossFunctionDistributionIfc, Double>> getComponentsIterator() {
        return (this.flatten().entrySet().iterator());
    }

    @Override
    public Map<LossFunctionDistributionIfc, Double> flatten() {
        AddHashMap<LossFunctionDistributionIfc> results = new AddHashMap<LossFunctionDistributionIfc>();
        if (D1 instanceof MixtureDistributionIfc) {
            Set<Entry<LossFunctionDistributionIfc, Double>> partials = ((MixtureDistributionIfc) D1).flatten().entrySet();
            for (Iterator<Entry<LossFunctionDistributionIfc, Double>> it = partials.iterator(); it.hasNext();) {
                Entry<LossFunctionDistributionIfc, Double> d = it.next();
                results.put(d.getKey(), d.getValue() * myMixProb1);
            }
        } else {
            results.put(D1, myMixProb1);
        }
        if (D2 instanceof MixtureDistributionIfc) {
            Set<Entry<LossFunctionDistributionIfc, Double>> partials = ((MixtureDistributionIfc) D2).flatten().entrySet();
            for (Iterator<Entry<LossFunctionDistributionIfc, Double>> it = partials.iterator(); it.hasNext();) {
                Entry<LossFunctionDistributionIfc, Double> d = it.next();
                results.put(d.getKey(), d.getValue() * myMixProb2);
            }
        } else {
            results.put(D2, myMixProb2);
        }
        return Collections.unmodifiableMap(results);
    }

    @Override
    public Map<LossFunctionDistributionIfc, Double> getComponents() {
        return this.flatten();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof MixtureDistributionIfc) {
            MixtureDistributionIfc other = (MixtureDistributionIfc) o;
            return (this.flatten().equals(other.flatten()));
        } else {
            if (D1.equals(D2)) {
                return D1.equals(o);
            }
        }
        return false;
    }

    @Override
    public int hashCode() {
//        int hash = 5;   
//        for(Iterator it = this.getComponentsIterator(); it.hasNext();){
//            Entry<LossFunctionDistributionIfc, Double> d = (Entry<LossFunctionDistributionIfc, Double>) it.next();
//            hash = hash * 37 + d.getKey().hashCode();
//            hash = hash * 37 + d.getValue().hashCode();
//        }
        if (D1.equals(D2)) {
            return D1.hashCode();
        }
        return this.flatten().hashCode();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Mixture(");
        sb.append(String.format("%.4f", getMixtureProbability()));
        sb.append(", ");
        sb.append(D1.toString());
        sb.append(", ");
        sb.append(D2.toString());
        sb.append(")");
        return sb.toString();
    }
}