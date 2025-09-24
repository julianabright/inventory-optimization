/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package inventory;

import ltd.LTDModel;
import ltd.LTDModelFactory;
import policy.PolicyData;

/**
 * Factory that constructs an SKU.
 *
 * @author brightj
 */
public class SKUFactory {

    private static SKUFactory INSTANCE = new SKUFactory();

    public enum Policies {

        QR, RQ, S, RS, MIN_MAX, ORDER_UPTO,
        PERIODIC_MIN_MAX, PERIODIC_QR, PERIODIC_ORDER_UPTO,
        OTHER;

        public static Policies getPolicy(String str) {
            String name = str.toUpperCase();
            Policies myPolicy;
            try {
                myPolicy = valueOf(name);
            } catch (IllegalArgumentException e) {
                myPolicy = OTHER;
            }
            return myPolicy;
        }
    }

    protected SKUFactory() {
    }

    public static SKUFactory getInstance() {
        return INSTANCE;
    }

    public Item create(LTDModel ltd, PolicyData policy) {
        Item item;
        String name = policy.policyName.toUpperCase();

        switch (Policies.valueOf(name)) {
            case QR:
            case RQ:
                item = new QRItem(ltd, policy);
                break;
            case S:
                item = new BaseStockItem(ltd, policy);
                break;
            case RS:
            case PERIODIC_ORDER_UPTO:
                item = new PeriodicOrderUpTo(ltd, policy);
                break;
            default:
                item = new QRItem(ltd, policy);
        }
        return item;
    }

    public SKU create(LTDModel ltd, PolicyData data, CostData costs) {
        Item item = this.create(ltd, data);

        CostData cost = costs;
        String name = data.policyName.toUpperCase();

        if (Policies.valueOf(name) == Policies.S) {
            cost = new CostData(costs.orderingCost, costs.unitCost, costs.backorderCost, costs.holdingCost);
        }

        SKU policy = new SKU(item, cost);

        return policy;
    }

    public PolicyData changePolicyNameOnly(String name, PolicyData data) {
        double[] oldSettings = {data.reorderPoint,
            data.reorderQuantity,
            data.reviewPeriod,
            data.orderUpToLevel};
        return (new PolicyData(name, oldSettings));
    }

    /**
     * Convenience method to make an (r, Q) model from the vector of input data.
     * This version is parameterized by svc, not service level.
     *
     * @return
     */
    public SKU createQRsku(String name, double[] parameters) {
        LTDModel ltd = LTDModelFactory.getInstance().ltdModel(parameters);
        PolicyData policy = new PolicyData(1, 2);
        CostData costs = new CostData(parameters[4], parameters[5], parameters[6]);
        return this.create(ltd, policy, costs);
    }
}
