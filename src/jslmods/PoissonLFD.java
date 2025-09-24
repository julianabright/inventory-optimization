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

import jsl.utilities.distributions.DistributionIfc;
import jsl.utilities.distributions.LossFunctionDistributionIfc;
import jsl.utilities.distributions.PDFIfc;
import jsl.utilities.distributions.Poisson;

/**
 * This package collects my modifications to the JSL code. Distributions in the
 * rest of the code are instances of these classes. Mostly IIRC to do with
 * interface issues, but I'd have to think to remember what they are.
 *
 * Represents a PoissonLFD random variable. A PoissonLFD random variable represents
 * the number of occurrences of an event with time or space.
 *
 */
public class PoissonLFD extends Poisson implements
        DistributionIfc, PDFIfc, LossFunctionDistributionIfc {

    /**
     * Constructs a PoissonLFD with mean rate parameter 1.0
     */
    public PoissonLFD() {
        super();
        this.setName("PoissonLFD");
    }

    /**
     * Constructs a PoissonLFD using the supplied parameter
     *
     * @param parameters A array that holds the parameters, parameters[0] should
     * be the mean rate
     */
    public PoissonLFD(double[] parameters) {
        super(parameters);
        this.setName("PoissonLFD");
    }

    /**
     * Constructs a PoissonLFD using the supplied parameter
     *
     * @param mean the mean rate
     */
    public PoissonLFD(double mean) {
        super(mean, "PoissonLFD");
    }

    public double thirdOrderLossFunction(double x) {
        double mean = this.getMean();
        double term1 = Math.pow(mean, 3) * this.complementaryCDF(x - 3);
        double term2 = 3 * mean * mean * x * this.complementaryCDF(x - 2);
        double term3 = 3 * mean * x * (x + 1) * this.complementaryCDF(x - 1);
        double term4 = x * (x + 1) * (x + 2) * this.complementaryCDF(x);
        return (term1 - term2 + term3 - term4) / 3.0;
    }

    public final double pdf(int x) {
        return this.pmf(x);
    }

    /**
     * If x is not and integer value, then the probability must be zero
     * otherwise pmf(int x) is used to determine the probability
     *
     * @param x
     * @return
     */
    public final double pdf(double x) {
        if (Math.floor(x) == x) {
            return pdf((int) x);
        } else {
            return 0.0;
        }
    }

}
