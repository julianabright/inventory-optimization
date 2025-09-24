/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package results;

import inventory.Item;
import inventory.SKU;

/**
 * This class reports all the performance metrics that inventory.SKU calculates.
 * This is the data returned from most WS calls.
 *
 * @author brightj
 */
public class Results {

    public final double backorders;
    public final double inventoryOnHand;
    public final double readyRate;
    public final double probNoInventory;
    public final double orderFrequency;
    public final double orderSize;
    public final double stockoutFrequency;
    public final double waitTime;
    public final double timeBetweenOrders;
    public final double timeBetweenStockouts;
    public final double safetyStock;
    public final double cycleStock;
    public final double netInventory;
    public final double probNoLeadtimeStockouts;
    public final double totalCost;
    public final double orderCost;
    public final double backorderCost;
    public final double holdingCost;
    public final double purchasingCost;
    public final double cycleStockCost;
    public final double cycleStockValue;
    public final double safetyStockCost;
    public final double safetyStockValue;
    public final double inventoryValue;
    public final double relevantCost;
    public final String csv;
    public final double[] metrics;

    public Results() {
        this(new double[25]);
    }

    public Results(Item item) {
        this(new double[]{
                    item.getExpectedAmountBackordered(),
                    item.getExpectedInventoryOnHand(),
                    item.getExpectedReadyRate(),
                    item.getProbabilityNoInventory(),
                    item.getExpectedOrderFrequency(),
                    item.getExpectedOrderSize(),
                    item.getExpectedBackorderWaitTime(),
                    item.getExpectedStockoutFrequency(),
                    item.getExpectedSafetyStock(),
                    item.getExpectedTimeBetweenOrders(),
                    item.getExpectedCycleStock(),
                    item.getExpectedTimeBetweenStockouts(),
                    item.getExpectedNetInventory(),
                    item.getProbNoStockoutDuringLeadtime(),
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0
                });
    }

    public Results(SKU item) {

        this(new double[]{
                    item.getExpectedAmountBackordered(),
                    item.getExpectedInventoryOnHand(),
                    item.getExpectedReadyRate(),
                    item.getProbabilityNoInventory(),
                    item.getExpectedOrderFrequency(),
                    item.getExpectedOrderSize(),
                    item.getExpectedBackorderWaitTime(),
                    item.getExpectedStockoutFrequency(),
                    item.getExpectedSafetyStock(),
                    item.getExpectedTimeBetweenOrders(),
                    item.getExpectedCycleStock(),
                    item.getExpectedTimeBetweenStockouts(),
                    item.getExpectedNetInventory(),
                    item.getProbNoStockoutDuringLeadtime(),
                    item.getExpectedTotalCost(),
                    item.getExpectedOrderingCost(),
                    item.getExpectedUnitCost(),
                    item.getExpectedBackorderCost(),
                    item.getExpectedHoldingCost(),
                    item.getExpectedCycleStockCost(),
                    item.getExpectedSafetyStockCost(),
                    item.getExpectedCycleStockValue(),
                    item.getExpectedSafetyStockValue(),
                    item.getExpectedInventoryValue(),
                    item.getExpectedHoldingCost() + item.getExpectedOrderingCost()
                });

    }

    private Results(double[] performance) {
        this.backorders = performance[0];
        this.inventoryOnHand = performance[1];
        this.readyRate = performance[2];
        this.probNoInventory = performance[3];
        this.orderFrequency = performance[4];
        this.orderSize = performance[5];
        this.stockoutFrequency = performance[6];
        this.waitTime = performance[7];
        this.timeBetweenOrders = performance[8];
        this.timeBetweenStockouts = performance[9];
        this.safetyStock = performance[10];
        this.cycleStock = performance[11];
        this.netInventory = performance[12];
        this.probNoLeadtimeStockouts = performance[13];

        this.totalCost = performance[14];
        this.orderCost = performance[15];
        this.purchasingCost = performance[16];
        this.backorderCost = performance[17];
        this.holdingCost = performance[18];
        this.cycleStockCost = performance[19];
        this.safetyStockCost = performance[20];
        this.safetyStockValue = performance[21];
        this.inventoryValue = performance[22];
        this.cycleStockValue = performance[23];
        this.relevantCost = performance[24];
        this.metrics = performance;
        this.csv = this.csv();
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (o.getClass() == this.getClass()) {
            Results other = (Results) o;
            int oc = Double.compare(this.orderCost, other.orderCost);
            int bc = Double.compare(this.backorderCost, other.backorderCost);
            int hc = Double.compare(this.holdingCost, other.holdingCost);
            int freq = Double.compare(this.orderFrequency, other.orderFrequency);
            int back = Double.compare(this.backorders, other.backorders);
            int onHand = Double.compare(this.inventoryOnHand, other.inventoryOnHand);
            int fill = Double.compare(this.readyRate, other.readyRate);

            return (freq == 0
                    && back == 0
                    && onHand == 0
                    && fill == 0
                    && oc == 0
                    && bc == 0
                    && hc == 0);
        }
        return false;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 43 * hash + (int) (Double.doubleToLongBits(this.backorders) ^ (Double.doubleToLongBits(this.backorders) >>> 32));
        hash = 43 * hash + (int) (Double.doubleToLongBits(this.inventoryOnHand) ^ (Double.doubleToLongBits(this.inventoryOnHand) >>> 32));
        hash = 43 * hash + (int) (Double.doubleToLongBits(this.readyRate) ^ (Double.doubleToLongBits(this.readyRate) >>> 32));
        hash = 43 * hash + (int) (Double.doubleToLongBits(this.orderFrequency) ^ (Double.doubleToLongBits(this.orderFrequency) >>> 32));
        hash = 43 * hash + (int) (Double.doubleToLongBits(this.orderCost) ^ (Double.doubleToLongBits(this.orderCost) >>> 32));
        hash = 43 * hash + (int) (Double.doubleToLongBits(this.backorderCost) ^ (Double.doubleToLongBits(this.backorderCost) >>> 32));
        hash = 43 * hash + (int) (Double.doubleToLongBits(this.holdingCost) ^ (Double.doubleToLongBits(this.holdingCost) >>> 32));
        return hash;
    }

    public static String headers() {
        StringBuilder s = new StringBuilder();
        // Metrics (excl. costs)
        // 1) Backorders
        s.append("Backorders, ");
        s.append("Backorder waiting time, ");
        // 2) Inventory Levels
        s.append("Units On Hand, ");
        s.append("Net Inventory level, ");
        s.append("Safety stock, ");
        s.append("Cycle stock, ");
        // 3) Prob. of stockout
        s.append("Ready Rate, ");
        s.append("Prob no SO, ");
        s.append("Prob stockout, ");
        s.append("Stockouts per period, ");
        s.append("Time between stockouts, ");
        // 4) Orders
        s.append("Order frequency, ");
        s.append("Time between orders, ");
        s.append("Order Size, ");
        //Costs
        s.append("Relevant Cost, ");
        s.append("Lagrangian Cost, ");
        s.append("Ordering Cost, ");
        s.append("Backorder Cost, ");
        // Holding costs
        s.append("Holding Cost, ");
        s.append("Cycle Stock HC, ");
        s.append("Safety Stock HC, ");
        // Inventory values
        s.append("Unit Cost, ");
        s.append("Value of inventory, ");
        s.append("Cycle Stock Value, ");
        s.append("Safety Stock Value");
        return s.toString();

    }

    public final String csv() {
        StringBuilder s = new StringBuilder();
        // Metrics (excl. costs)
        // 1) Backorders
        s.append(backorders);
        s.append(", ");
        s.append(waitTime);
        s.append(", ");
        // 2) Inventory Levels
        s.append(inventoryOnHand);
        s.append(", ");
        s.append(netInventory);
        s.append(", ");
        s.append(safetyStock);
        s.append(", ");
        s.append(cycleStock);
        s.append(", ");
        // 3) Prob. of stockout
        s.append(readyRate);
        s.append(", ");
        s.append(probNoLeadtimeStockouts);
        s.append(", ");
        s.append(probNoInventory);
        s.append(", ");
        s.append(stockoutFrequency);
        s.append(", ");
        s.append(timeBetweenStockouts);
        s.append(", ");
        // 4) Orders
        s.append(orderFrequency);
        s.append(", ");
        s.append(timeBetweenOrders);
        s.append(", ");
        s.append(orderSize);
        s.append(", ");

        //Costs
        s.append(relevantCost);
        s.append(", ");
        s.append(totalCost);
        s.append(", ");
        s.append(orderCost);
        s.append(", ");
        s.append(backorderCost);
        s.append(", ");
        // Holding costs
        s.append(holdingCost);
        s.append(", ");
        s.append(cycleStockCost);
        s.append(", ");
        s.append(safetyStockCost);
        s.append(", ");
        // Inventory values
        s.append(purchasingCost);
        s.append(", ");
        s.append(inventoryValue);
        s.append(", ");
        s.append(cycleStockValue);
        s.append(", ");
        s.append(safetyStockValue);
        return s.toString();

    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        // Metrics (excl. costs)
        s.append("Performance Measures,Expected Value\n");
        // 1) Backorders
        s.append("Backorders, ");
        s.append(backorders);
        s.append("\n");
        s.append("Backorder waiting time, ");
        s.append(waitTime);
        s.append("\n");
        // 2) Inventory Levels
        s.append("Units On Hand, ");
        s.append(inventoryOnHand);
        s.append("\n");
        s.append("Net Inventory level, ");
        s.append(netInventory);
        s.append("\n");
        s.append("Safety stock, ");
        s.append(safetyStock);
        s.append("\n");
        s.append("Cycle stock, ");
        s.append(cycleStock);
        s.append("\n");
        // 3) Prob. of stockout
        s.append("Ready Rate, ");
        s.append(readyRate);
        s.append("\n");
        s.append("Prob no stockout during leadtime, ");
        s.append(probNoLeadtimeStockouts);
        s.append("\n");
        s.append("Prob stockout, ");
        s.append(probNoInventory);
        s.append("\n");
        s.append("Stockouts per period, ");
        s.append(stockoutFrequency);
        s.append("\n");
        s.append("Time between stockouts, ");
        s.append(timeBetweenStockouts);
        s.append("\n");
        // 4) Orders
        s.append("Order frequency, ");
        s.append(orderFrequency);
        s.append("\n");
        s.append("Time between orders, ");
        s.append(timeBetweenOrders);
        s.append("\n");
        s.append("Order Size, ");
        s.append(orderSize);
        s.append("\n\n");

        //Costs
        s.append("Type of Cost, Expected Value\n");
        s.append("Total, ");
        s.append(totalCost);
        s.append("\n");
        s.append("Ordering Cost, ");
        s.append(orderCost);
        s.append("\n");
        s.append("Backorder Costs, ");
        s.append(backorderCost);
        s.append("\n");
        // Holding costs
        s.append("Holding Costs, ");
        s.append(holdingCost);
        s.append("\n");
        s.append("Cycle Stock HC, ");
        s.append(cycleStockCost);
        s.append("\n");
        s.append("Safety Stock HC, ");
        s.append(safetyStockCost);
        s.append("\n");
        // Inventory values
        s.append("Unit Cost, ");
        s.append(purchasingCost);
        s.append("\n");
        s.append("Value of inventory, ");
        s.append(inventoryValue);
        s.append("\n");
        s.append("Cycle Stock Value, ");
        s.append(cycleStockValue);
        s.append("\n");
        s.append("Safety Stock Value, ");
        s.append(safetyStockValue);
        s.append("\n");
        return s.toString();
    }

    public static Results error(SKU predicted, SKU actual) {
        return error(predicted.getPerformance(), actual.getPerformance());
    }

    public static Results error(Results predicted, Results actual) {
        double[] errors = new double[predicted.metrics.length];
        for (int i = 0; i < predicted.metrics.length; i++) {
            errors[i] = predicted.metrics[i] - actual.metrics[i];
        }
        return new Results(errors);
    }

    public static Results relativeError(SKU predicted, SKU actual) {
        return relativeError(predicted.getPerformance(), actual.getPerformance());
    }

    public static Results relativeError(Results predicted, Results actual) {
        Results errors = error(predicted, actual);
        double[] relErrors = new double[predicted.metrics.length];
        for (int i = 0; i < predicted.metrics.length; i++) {
            relErrors[i] = errors.metrics[i] / actual.metrics[i];
        }
        return new Results(relErrors);
    }
}
