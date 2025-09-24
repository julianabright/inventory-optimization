/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.constrained;

import jsl.modeling.IterativeProcess;
import optimization.QROptimizationItem;

/**
 * This class finds Ql, a lower bound for the constrained (r, Q) optimization
 * problem. The class implements the dichotomous search method, used for
 * derivative-free line searches. The dichotomous search method has been
 * specialized for discrete sets.
 *
 * @author julianabright
 */
public class DichotomousQlSearch extends IterativeProcess<QROptimizationItem> {

    protected static double DEFAULT_DISTINGUISABILITY = 0.4;
    protected double distinguish;
    protected QROptimizationItem item;
    protected boolean initialized = false;
    protected double Q0;
    protected double QMax;
    protected double QMin;

    public DichotomousQlSearch() {
        this("DichotQl", DEFAULT_DISTINGUISABILITY);
    }

    public DichotomousQlSearch(String name, double distinguisabilityConstant) {
        super(name);
        this.distinguish = distinguisabilityConstant;
    }

    public void initialize(QROptimizationItem product, double Q0) {
        this.item = product.newInstance();
        this.Q0 = Q0;
        this.initialized = true;
    }

    @Override
    protected void initializeIterations() {
        super.initializeIterations();
        this.myCurrentStep = item;
        this.QMax = 4 * Q0;
        this.QMin = 1;
        this.initialized = false;
    }

    @Override
    protected boolean hasNext() {
        return (QMax - QMin) > (2 + distinguish);
    }

    @Override
    protected QROptimizationItem next() {
        return this.getCurrentStep();
    }

    @Override
    protected void runStep() {
        QROptimizationItem step = next();
        double midpoint = (QMax + QMin) / 2;
        double lowerMidpoint = Math.floor(midpoint - distinguish);
        double upperMidpoint = Math.ceil(midpoint + distinguish);
        double lowerQlFunction = step.getQlObjectiveFunction(lowerMidpoint);
        double upperQlFunction = step.getQlObjectiveFunction(upperMidpoint);
        if (lowerQlFunction < upperQlFunction) {
            QMax = upperMidpoint;
        } else {
            QMin = lowerMidpoint;
        }
    }

    @Override
    protected void endIterations() {
        QROptimizationItem step = getCurrentStep();
        double Q = QMax;
        double objective = step.getQlObjectiveFunction(Q);
        double r = step.getReorderPoint();
        for (int i = (int) QMin; i < (int) (QMax + distinguish); i++) {
            double newObjective = step.getQlObjectiveFunction(i);
            if (newObjective < objective) {
                Q = i;
                objective = newObjective;
                r = step.getReorderPoint();
            }
        }
        step.setQandR(r, Q);
        super.endIterations();
    }


    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
    }
}
