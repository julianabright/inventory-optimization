/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package jslmods;

import jsl.utilities.distributions.LossFunctionDistributionIfc;

import java.util.Map;

/**
 * I forget exactly what I was trying to do here. I think I was trying to
 * implement the Composite pattern in MixtureDistribution.
 *
 * @author brightj
 */
public interface MixtureDistributionIfc extends ModifiedDistributionIfc {

    LossFunctionDistributionIfc getFirstPartialDistribution();

    LossFunctionDistributionIfc getSecondPartialDistribution();

    double getMixtureProbability();

    Map<LossFunctionDistributionIfc, Double> flatten();
}
