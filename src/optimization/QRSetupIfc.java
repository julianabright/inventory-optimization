/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

import inventory.QRItem;
import inventory.SKU;

/**
 * This interface was separated out so that I could set up algorithms with test
 * cases in the experiments.
 *
 * @author julianabright
 */
public interface QRSetupIfc {

    /**
     * Doesn't do any computation, just copies over product and does any other
     * resetting that may be necessary.
     *
     * @param product the value of product
     * @return The initialization time in nanoseconds.
     */


    public long initialize(QROptimizationItem product);
}
