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

import jsl.utilities.distributions.Distribution;
import jsl.utilities.distributions.LossFunctionDistributionIfc;

/**
 * This package collects my modifications to the JSL code. Distributions in
 * the rest of the code are instances of these classes. Mostly IIRC to do with
 * interface issues, but I'd have to think to remember what they are.
 *
 * Constructs a degenerate distribution with all probability at the provided
 * point. Once made the value of the constant cannot be changed.
 *
 * A default RngIfc is supplied, but it does not perform any random generation.
 * For efficiency purposes the default RngIfc is shared (common) across all
 * instances of Constant.
 *
 */
public class Constant extends Distribution implements LossFunctionDistributionIfc {

    public final static Constant ZERO = new Constant(0.0);
    public final static Constant ONE = new Constant(1.0);
    public final static Constant TWO = new Constant(2.0);
    public final static Constant POSITIVE_INFINITY = new Constant(Double.POSITIVE_INFINITY);
    protected double myValue;

    /**
     * Construct a constant using the supplied value
     *
     * @param value the value for the constant
     */
    public Constant(double value) {
        super("Constant");
        myValue = value;
    }

    /**
     * Construct a constant using the value of the first element of the supplied array.
     * @param parameters an array; only the first element will be used.
     */
    public Constant(double[] parameters) {
        this(parameters[0]);
    }

    /* Changing the parameters does nothing.  A constant's parameters
     *  cannot be changed.
     * @parameters
     */
    public void setParameters(double[] parameters) {
    }

    /* (non-Javadoc)
     * @see jsl.utilities.random.DistributionIfc#getParameters()
     */
    public final double[] getParameters() {
        double[] parameters = new double[1];
        parameters[0] = myValue;
        return parameters;
    }

    /* (non-Javadoc)
     * @see jsl.utilities.random.DistributionIfc#pdf(double)
     */
    public final double pdf(double x) {
        if (x == myValue) {
            return (1.0);
        } else {
            return (0.0);
        }
    }

    /* (non-Javadoc)
     * @see jsl.utilities.random.DistributionIfc#cdf(double)
     */
    public final double cdf(double x) {
        if (x < myValue) {
            return (0.0);
        } else {
            return (1.0);
        }
    }

    @Override
    public double cdf(double x1, double x2) {
        return this.cdf(x2) - this.cdf(x1);
    }

    @Override
    public double complementaryCDF(double x) {
        return 1 - this.cdf(x);
    }

    /* (non-Javadoc)
     * @see jsl.utilities.random.DistributionIfc#getMean()
     */
    public final double getMean() {
        return myValue;
    }

    /* (non-Javadoc)
     * @see jsl.utilities.random.DistributionIfc#getVariance()
     */
    public final double getVariance() {
        return 0;
    }

    /* (non-Javadoc)
     * @see jsl.utilities.random.DistributionIfc#invCDF(double)
     */
    public final double invCDF(double p) {
        return myValue;
    }

    @Override
    public double firstOrderLossFunction(double x) {
        if (x < myValue) {
            return myValue - x;
        } else {
            return 0.0;
        }
    }

    @Override
    public double secondOrderLossFunction(double x) {
        if (x < (myValue - 1)) {
            return ((myValue - x) * (myValue - x - 1));
        } else {
            return 0.0;
        }
    }

    @Override
    public Distribution newInstance() {
        return new Constant(this.myValue);
    }
}
