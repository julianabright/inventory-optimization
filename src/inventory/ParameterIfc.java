/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package inventory;

import ltd.LTDModel;
import policy.PolicyData;

/**
 *
 * @author julianabright
 */
public interface ParameterIfc {

    LTDModel getLTDModel();

    void setLTDModel(LTDModel ltd);

    PolicyData getPolicy();

    void setPolicy(PolicyData policy);

    //<editor-fold defaultstate="collapsed" desc="Getters and Setters for (r, Q)">
    double getReorderPoint();

    void setReorderPoint(double r);

    double getReorderQuantity();

    void setReorderQuantity(double q);

    double getBaseStockLevel();

    void setBaseStockLevel(double s);
}
