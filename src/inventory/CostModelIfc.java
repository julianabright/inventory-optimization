/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package inventory;

/**
 *
 * @author julianabright
 */
public interface CostModelIfc extends ParameterIfc {

    double criticalRatio();

    double economicOrderQuantity();

    CostData getCostData();

    /**
     * @return the costs
     */
    CostData getCosts();

    /**
     * @return the model
     */
    Item getModel();

    double getQLowerBound();

    /**
     * @param costs the costs to set
     */
    void setCosts(CostData costs);

    /**
     * @param model the model to set
     */
    void setModel(Item model);

}
