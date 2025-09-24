/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package distributions;

import jsl.utilities.distributions.Distribution;
import jsl.utilities.distributions.LossFunctionDistributionIfc;
import jsl.utilities.distributions.PDFIfc;
import jsl.utilities.distributions.PMFIfc;
import jslmods.Constant;
import jslmods.MixtureDistribution;

/**
 * This is a special-purpose mixture distribution, where the first dist is a
 * degenerate dist. at 0. Used in ZM rules.
 *
 * @author brightj
 */
public class ZeroModifiedDistribution extends MixtureDistribution implements LossFunctionDistributionIfc {

    public static ZeroModifiedDistribution modifyDistribution(double f0, LossFunctionDistributionIfc d) {
        double p0;
        if (d instanceof PDFIfc) {
            p0 = ((PDFIfc) d).pdf(0);
        } else {
            p0 = ((PMFIfc) d).pmf(0);
        }
            double w = (f0 - p0) / (1.0 - p0);
            return new ZeroModifiedDistribution(w, d);

    }

    public ZeroModifiedDistribution(double probZero, LossFunctionDistributionIfc d) {
        super(probZero, new Constant(0.0), d);
        String name = "Zero-Modified " + ((Distribution) d).getName();
        this.setName(name);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Zero-Modified ");
        sb.append(this.D2.toString());
        int i = sb.indexOf("(");
        sb.insert(i, String.format("%.4f, ", getMixtureProbability()));
        return sb.toString();
    }
}
