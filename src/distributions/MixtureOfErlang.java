/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package distributions;

import jsl.utilities.distributions.Gamma;
import jslmods.MixtureDistribution;

/**
 * This class is a mixture of two Erlang distributions.
 *
 * @author julianabright
 */
public class MixtureOfErlang extends MixtureDistribution {

    /**
     * This fits a mixture of two Erlang distributions based on the method in
     * Kiesmuller (2004).
     *
     * @param mean
     * @param secondMoment
     * @return
     */
    public static MixtureOfErlang fitKiesmuller(double mean, double secondMoment) {
        double[] parameters = new double[5];
        double variance = secondMoment - mean * mean;
        double squareCV = variance / (mean * mean);
        double y = squareCV + 1;
        if (squareCV < 1) {
            double k1 = Math.floor(1 / squareCV);
            double k2 = k1 + 1;
            double p1 = (k2 * squareCV - Math.sqrt(k2 * y - k2 * k2 * squareCV)) / y;
            double m1 = (k2 - p1) / mean;
            parameters = new double[]{p1, k1, 1 / m1, k2, 1 / m1};
        } else {
            double m1 = 2 * (1 + Math.sqrt((squareCV - 0.5) / y)) / mean;
            double m2 = 4 / mean - m1;
            double p1 = m1 * (m2 * mean - 1) / (m2 - m1);
            parameters = new double[]{p1, 1, 1 / m1, 1, 1 / m2};
        }
        return new MixtureOfErlang(parameters);
    }

    public MixtureOfErlang(double[] parameters) {
        this(parameters[0], parameters[1], parameters[2], parameters[3], parameters[4]);
    }

    public MixtureOfErlang(double mixProb, double k1, double mu1, double k2, double mu2) {
        super(mixProb, new Gamma(k1, mu1), new Gamma(k2, mu2));
    }

    public MixtureOfErlang(double mixProb, Gamma d1, Gamma d2) {
        super(mixProb, d1, d2);
    }

    public double getMoment2() {
        return this.getMoment(2);
    }

    public double getMoment3() {
        return this.getMoment(3);
    }

    public double getMoment4() {
        return this.getMoment(4);
    }

    public double getMoment(int n) {
        Gamma first = (Gamma) D1;
        Gamma second = (Gamma) D2;
        double moment = myMixProb1 * first.getMoment(n) + myMixProb2 * second.getMoment(n);
        return moment;
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
    }
}
