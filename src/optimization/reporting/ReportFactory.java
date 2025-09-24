/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization.reporting;

import java.util.ArrayList;

/**
 * Eventually I refactored attaching the report to the QRIterativeProcess, at
 * which point I needed a factory method to configure it.
 *
 * @author julianabright
 */
public class ReportFactory {

    private static ReportFactory instance = new ReportFactory();

    public static ReportFactory getInstance() {
        return instance;
    }

    protected ReportFactory() {
    }

    public AlgorithmCSVReport makeReporter(String algorithm, String name, int runs) {
        AlgorithmCSVReport reportObserver;
        String reportID = name + runs;
        int index = 0;
        if (algorithm.equalsIgnoreCase("RDP") || algorithm.equalsIgnoreCase("RDP1")) {
            index = 1;
        }
        if (algorithm.equalsIgnoreCase("RC")) {
            index = 2;
        }
        if (algorithm.equalsIgnoreCase("CE")) {
            index = 3;
        }
        if (algorithm.equalsIgnoreCase("NBH")) {
            index = 4;
        }
        switch (index) {
            case 1:
                reportObserver = new RoslingDiscreteReport(reportID);
                break;
            case 2:
                reportObserver = new RoslingReport(reportID);
                break;
            case 3:
                reportObserver = new ConstrainedEnumReport(reportID);
                break;
            case 4:
                reportObserver = new NeighborhoodReport(reportID);
                break;
            default:
                reportObserver = new FZReport(reportID);
        }
        return reportObserver;

    }
}
