/*
 * WettedWallColumnDataObject.java
 *
 * Created on 1. februar 2001, 12:19
 */
package neqsim.statistics.experimentalsamplecreation.readdatafromfile.wettedwallcolumnreader;

import java.sql.Time;
import neqsim.statistics.experimentalsamplecreation.readdatafromfile.DataObject;

/**
 * WettedWallColumnDataObject class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class WettedWallColumnDataObject extends DataObject {

    double pressure = 0;

    double inletGasTemperature = 0;

    double outletGasTemperature = 0;

    double inletLiquidTemperature = 0;

    double outletLiquidTemperature = 0;

    double columnWallTemperature = 0;

    double totalGasFlow = 0;

    double co2SupplyFlow = 0;

    double inletLiquidFlow = 0;

    Time time = null;

    /**
     * Constructor for WettedWallColumnDataObject.
     */
    public WettedWallColumnDataObject() {
    }

    public void setTime(String time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletGasTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInletGasTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletLiquidTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInletLiquidTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutletGasTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletGasTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutletLiquidTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletLiquidTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setColumnWallTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getColumnWallTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletTotalGasFlow(double totalGasFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInletTotalGasFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCo2SupplyFlow(double co2Flow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCo2SupplyFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletLiquidFlow(double inletLiquidFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInletLiquidFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
