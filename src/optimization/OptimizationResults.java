/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.SKU;

/**
 * Reports the results of optimization algorithm. The only methods it delegates
 * are shortResults() and toString().
 *
 *
 * @author julianabright
 */
public abstract class OptimizationResults {

    protected SKU product;
    protected String algorithm;
    /*
     * Running time of the algorithm's iniialize() method, in milliseconds.
     * Measured using System.nanoTime().easured using System.nanoTime().
     */
    protected long initializationTime = 0;
    protected long iterations;
    /*
     * The running time of the algorithm's optimize() method, in milliseconds.
     * Measured using System.nanoTime().
     */
    protected long solveTime;

    public OptimizationResults(long solveTime, long iterations, SKU product, String algorithm) {
        this.product = product;
        this.algorithm = algorithm;
        this.iterations = iterations;
        this.solveTime = solveTime;
    }

    /**
     * @return the algorithm's name or abbreviation
     */
    public String getAlgorithm() {
        return algorithm;
    }

    /**
     * @return the initializationTime
     */
    public long getInitializationTime() {
        return initializationTime;
    }

    /**
     * @return the number of iterations to solve
     */
    public long getIterations() {
        return iterations;
    }

    /**
     * @return the solveTime
     */
    public long getSolveTime() {
        return solveTime;
    }

    public long getTotalTime() {
        long time = getInitializationTime() + getSolveTime();
        return time;
    }

    /**
     * @param algorithm the algorithm to set
     */
    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    /**
     * @param initializationTime the initializationTime to set
     */
    public void setInitializationTime(long initializationTime) {
        this.initializationTime = initializationTime;
    }

    /**
     * @param iterations the iterations to set
     */
    public void setIterations(long iterations) {
        this.iterations = iterations;
    }

    /**
     * @param solveTime the solveTime to set
     */
    public void setSolveTime(long solveTime) {
        this.solveTime = solveTime;
    }

    /**
     * @return the product
     */
    public SKU getProduct() {
        return product;
    }

    /**
     * @param product the product to set
     */
    public void setProduct(SKU product) {
        this.product = product;
    }

    public abstract String shortResults();
}
