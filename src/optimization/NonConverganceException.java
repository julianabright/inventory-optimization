/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package optimization;

/**
 * I should use this more in testing and reporting.
 * @author julianabright
 */
public class NonConverganceException extends Exception {

    public NonConverganceException() {
        super("Maximum iterations exceeded.");
    }

    public NonConverganceException(String msg) {
        super(msg);
    }
    
}
