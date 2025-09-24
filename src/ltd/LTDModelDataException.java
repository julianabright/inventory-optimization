package ltd;

import jsl.utilities.distributions.DistributionIfc;
import jsl.utilities.distributions.LossFunctionDistributionIfc;

import java.util.*;

/**
 * Taking a stab a designing an informative exception class for the LTDModelData
 * class. Should report everything that's wrong, not just first thing found.
 *
 * @author brightj
 */
public class LTDModelDataException extends IllegalArgumentException {

    private List<ParameterInfo> status;
    private boolean allOK;

    public List<ParameterInfo> getStatus() {
        return Collections.unmodifiableList(status);
    }

    public boolean isAllOK() {
        return allOK;
    }

    public LTDModelDataException(String rule, Double... values) {
        super("See getStatus() for problems. ");
        boolean hasRule = true;
        status = new LinkedList<ParameterInfo>();
        if (rule == null) {
            status.add(new ParameterInfo<String>("rule"));
            hasRule = false;
        } else {
            try {
                LTDModelFactory.Rules.valueOf(rule.toUpperCase());
                status.add(new ParameterInfo<String>("rule", rule));
            } catch (IllegalArgumentException ex) {
                String s = "rule: Unrecognized rule name. You supplied " + rule + ".";
                status.add(new ParameterInfo<String>("rule", s, rule));
                hasRule = false;
            }
        }
        Queue<String> fields = new LinkedList<String>(Arrays.asList("demandMean", "demandVariance", "leadtimeMean", "leadtimeVariance", "p0"));
        for (Double value : values) {
            String field = fields.remove();
            if (value == null) {
                status.add(new ParameterInfo<Double>(field));
            } else {
                if (value >= 0.0) {
                    if ("p0".equals(field) && value > 1.0) {
                        String s = "p0: Must be between 0 and 1. Input is " + value + ".";
                        status.add(new ParameterInfo<Double>("p0", s, value));
                    } else {
                        status.add(new ParameterInfo<Double>(rule, value));
                    }
                } else {
                    String s = field + ": Must not be negative. Input is " + value + ".";
                    status.add(new ParameterInfo<Double>(field, s, value));
                }
            }
        }
        //Checking that we can fit moments.
        if (hasRule) {
            LTDModelFactory f = LTDModelFactory.getInstance();
            Double ltdMean = f.getLTDMean(values[0], values[2]);
            if (ltdMean != null) {
                Double ltdVar = f.getLTDVariance(values[0], values[1], values[2], values[3]);
                if (ltdVar != null) {
                    Double prob0 = 0.0;
                    if (rule.startsWith("Z") || rule.startsWith("z")) {
                        prob0 = values[4];
                    }
                    try {
                        LossFunctionDistributionIfc ltdDistribution = f.ltdDistribution(rule, ltdMean, ltdVar, prob0);
                    } catch (IllegalArgumentException e) {
                        status.add(new ParameterInfo<Boolean>("moments", e.getMessage(), false));
                    }
                }
            }
        }
//        for (String field : fields) {
//            status.add(new ParameterInfo<Double>(field));
//        }
    }

    /**
     * Note to self: This is for strict = true
     *
     * @param data
     */
    public LTDModelDataException(LTDModelData data) {
//        this(data.rule, data.demandMean, data.demandVariance, data.leadtimeMean, data.leadtimeVariance, data.p0);
        super("See getStatus() for problems. ");
        status = new LinkedList<ParameterInfo>();
        status.add(checkRule(data.rule));
        status.add(checkMoment("demandMean", data.demandMean));
        status.add(checkMoment("demandVariance", data.demandVariance));
        status.add(checkMoment("leadtimeMean", data.leadtimeMean));
        status.add(checkMoment("leadtimeVariance", data.leadtimeVariance));
        status.add(checkP0(data.rule, data.p0));
        allOK = true;
        for (ParameterInfo field : status) {
            allOK = allOK && field.isValid;
        }
        if (allOK) {
            ParameterInfo<Double[]> canFit = checkMomentMatching(data);
            allOK = allOK && canFit.isValid;
            status.add(canFit);
        } else {
            status.add(new ParameterInfo<Double[]>("momentMatching"));
        }
    }

    private boolean isPresent(Object value) {
        if (value == null) {
            throw new NullPointerException();
        } else {
            return true;
        }
    }

    private boolean isValidMoment(double value) {
        if (value < 0) {
            String s = "Must not be negative. Input is " + value + ".";
            throw new IllegalArgumentException(s);
        } else {
            return true;
        }
    }

    private ParameterInfo<Double> checkMoment(String field, double value) {
        try {
            isPresent(value);
        } catch (NullPointerException ex) {
            return new ParameterInfo<Double>(field);
        }
        try {
            isValidMoment(value);
            return new ParameterInfo<Double>(field, value);
        } catch (IllegalArgumentException ex) {
            String msg = field + ": " + ex.getMessage();
            return new ParameterInfo<Double>(field, msg, value);
        }
    }

    private boolean isIntermittantRule(String rule) {
        return rule.toUpperCase().startsWith("Z");
    }

    private ParameterInfo<String> checkRule(String rule) {
        try {
            isPresent(rule);
        } catch (NullPointerException ex) {
            return new ParameterInfo<String>("rule");
        }
        try {
            LTDModelFactory.Rules.valueOf(rule.toUpperCase());
            return new ParameterInfo<String>("rule", rule);
        } catch (IllegalArgumentException ex) {
            String s = "rule: Unrecognized rule name. You supplied " + rule + ".";
            return new ParameterInfo<String>("rule", s, rule);
        }
    }

    private ParameterInfo<Double> checkP0(String rule, double value) {
        double p0 = 0;
        try {
            isPresent(value);
            p0 = value;
        } catch (NullPointerException ex) {
            if (isIntermittantRule(rule)) {
                return new ParameterInfo<Double>("p0");
            }
        }
        if (p0 < 0 || p0 > 1) {
            String s = "p0: Must be between 0 and 1. Input is " + p0 + ".";
            return new ParameterInfo<Double>("p0", s, p0);
        } else {
            return new ParameterInfo<Double>("p0", p0);
        }
    }

    private ParameterInfo<Double[]> checkMomentMatching(LTDModelData data) {
        LTDModelFactory f = LTDModelFactory.getInstance();
        double ltdMean = f.getLTDMean(data);
        double ltdVar = f.getLTDVariance(data);
        try {
            LossFunctionDistributionIfc ltd = f.ltdDistribution(data.rule, ltdMean, ltdVar, data.p0);
            DistributionIfc dist = (DistributionIfc) ltd;
            double[] parameters = dist.getParameters();
            Double[] moments = new Double[parameters.length];
            for (int i = 0; i < parameters.length; i++) {
                moments[i] = parameters[i];
            }
            return new ParameterInfo<Double[]>("momentMatching", moments);
        } catch (IllegalArgumentException ex) {
            Double[] input = new Double[]{data.demandMean, data.demandVariance, data.leadtimeMean, data.leadtimeVariance, data.p0};
            return new ParameterInfo<Double[]>("momentMatching", ex.getMessage(), input);
        }
    }

    public final class ParameterInfo<T> {

        public final String name;
        public final T value;
        public final boolean isValid;
        public final boolean isPresent;
        public final String message;

        /**
         * If parameter is missing
         *
         * @param name
         */
        private ParameterInfo(String name) {
            this(name, false, false, name + ": Missing.", null);
        }

        /**
         * If parameter is valid.
         */
        private ParameterInfo(String name, T value) {
            this(name, true, true, name + ": Valid.", value);
        }

        /**
         * If parameter is not valid.
         */
        private ParameterInfo(String name, String message, T value) {
            this(name, false, true, message, value);
        }

        private ParameterInfo(String name, boolean isValid, boolean isPresent, String message, T value) {
            this.name = name;
            this.isValid = isValid;
            this.isPresent = isPresent;
            this.message = message;
            this.value = value;
        }
    }

    public static void main(String[] args) {
        class Thing {

            String rule = null;
            Double p0 = null;
            double meanDemand;
            double varDemand;
            double meanLT;
            Double varLT = null;
        }
        Thing stuff = new Thing();
        LTDModelFactory f = LTDModelFactory.getInstance();
        double result = stuff.meanDemand * stuff.meanLT;
        LTDModelData data = new LTDModelData("GAMMA", stuff.meanDemand, stuff.varDemand, stuff.meanLT, stuff.varLT);
    }
}
