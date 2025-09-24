/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.reporting;

import java.io.File;
import jsl.observers.ObserverIfc;
import jsl.utilities.reporting.TextReport;
import optimization.QRIterativeProcess;
import optimization.QROptimizationItem;
import optimization.QROptimizationItem;

/**
 * Base class for observer objects that report an algorithm's state at each
 * iteration. Not intended to make it into final deliverable. Mainly used for
 * debugging. I made an ABC so I could tell the subclasses which fields to print
 * and they'd go down in a really nice .csv format, and I didn't have to fuss
 * with format strings, commas, or datatype.
 *
 * @author julianabright
 */
public abstract class AlgorithmCSVReport extends TextReport implements ObserverIfc {

    public static String makeFloatFormatString(int places) {
        return ("%." + places + "f");
    }
    protected static int DEFAULT_PRECISION = 4;
    protected String floatFormat;
    protected String floatFieldFormat;

    public AlgorithmCSVReport(String name) {
        this(name, "csv");
    }

    /**
     * Note that commas come after the value. Use println to print the last
     * field.
     *
     * @param name
     * @param extension
     */
    public AlgorithmCSVReport(String name, String extension) {
        super(name, extension);
        floatFormat = makeFloatFormatString(DEFAULT_PRECISION);
        floatFieldFormat = floatFormat + ", ";
    }

    public AlgorithmCSVReport(File directory, String name) {
        super(directory, name, "csv");
        floatFormat = makeFloatFormatString(DEFAULT_PRECISION);
        floatFieldFormat = ", " + floatFormat;
    }

    public void setFloatPrecision(int places) {
        floatFormat = makeFloatFormatString(places);
        floatFieldFormat = ", " + floatFormat;
    }

    @Override
    public void print(double x) {
        print((Double) x);
    }

    public void print(Double x) {
        super.format(floatFormat, x);
    }

    public void print(Double x, int precision) {
        super.format(makeFloatFormatString(precision), x);
    }

    @Override
    public void println(double x) {
        println((Double) x);
    }

    public void println(Double x) {
        print(x);
        super.println();
    }

    public void printField(Object obj) {
        super.print(obj + ", ");
    }

    public void printField(double x) {
        printField((Double) x);
    }

    public void printField(Double x) {
        print(x);
        super.print(", ");
    }

    public void printField(double x, int precision) {
        printField((Double) x, precision);
    }

    public void printField(Double x, int precision) {
        print(x, precision);
        super.print(", ");
    }

    public void println(Object... fields) {
        int n = fields.length;
        for (int i = 0; i < n - 1; i++) {
            Object field = fields[i];
            if (field instanceof Double) {
                printField((Double) field);
            } else {
                printField(field);
            }
        }
        if (fields[n - 1] instanceof Double) {
            println((Double) fields[n - 1]);
        } else {
            println(fields[n - 1]);
        }
    }

    public void printHeaders(String... headers) {
        StringBuilder sb = new StringBuilder();
        for (String header : headers) {
            sb.append(", ");
            sb.append(header);
        }
        print(sb.substring(2));
    }

    protected void printCaseData(QROptimizationItem step) {
        println("LTD Model");
        println(step.getLTDModel().headers());
        println(step.getLTDModel().csv());
        println("Costs");
        println(step.getCostData().headers());
        println(step.getCostData());
    }

    protected void printInitialState(QROptimizationItem step, QRIterativeProcess nfz) {
        setFloatPrecision(2);
        println("Algorithm", step);
        println("Qlb", step.getQLowerBound());
        println("s*", step.getReorderPoint() + step.getReorderQuantity());
    }

    abstract protected void printStep(QRIterativeProcess nfz, QROptimizationItem step);

    @Override
    public void update(Object observable, Object obj) {
        QRIterativeProcess nfz = (QRIterativeProcess) observable;
        QROptimizationItem step = (QROptimizationItem) obj;
        if (nfz.isInitialized()) {
            printCaseData(step);
            printInitialState(step, nfz);
        }
        if (nfz.isEnded()) {
            close();
        } else {
            printStep(nfz, step);
        }
    }
}
