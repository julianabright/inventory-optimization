/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package jslmods;

import java.util.Iterator;
import java.util.Map;

/**
 * Pretty sure at one point I was trying to generalize mixture, shifted, and
 * truncated distributions.
 *
 * @author brightj
 */
public interface ModifiedDistributionIfc {

    public Iterator getComponentsIterator();

    public Map getComponents();
}
