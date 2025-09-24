/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package policy;

/**
 * Not sure why I decided that the PolicyData class needed its own interface.
 * Probably had something to do with planning for multiple types of policies
 * with widely varying parameter sets.
 *
 * @author julianabright
 */
public interface PolicyDataIfc extends ReorderPointIfc {

    double getOrderUpToLevel();

    String getPolicyName();

    double getReorderQuantity();

    double getReviewPeriod();
}
