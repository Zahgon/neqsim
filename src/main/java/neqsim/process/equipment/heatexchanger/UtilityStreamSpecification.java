package neqsim.process.equipment.heatexchanger;

import java.io.Serializable;
import neqsim.util.unit.TemperatureUnit;

/**
 * Specification object describing the utility side of a single-stream heater or cooler.
 *
 * <p>
 * This class stores the supply and return temperatures together with optional minimum approach, heat-capacity rate and
 * assumed overall heat-transfer coefficient so the mechanical design package can derive an approximate size when only
 * the process stream has been simulated.
 * </p>
 */
public class UtilityStreamSpecification implements Serializable {

    private static final long serialVersionUID = 1000L;

    // Kelvin
    private double supplyTemperature = Double.NaN;

    // Kelvin
    private double returnTemperature = Double.NaN;

    // Kelvin difference
    private double approachTemperature = Double.NaN;

    // W/K
    private double heatCapacityRate = Double.NaN;

    // W/(m^2*K)
    private double overallHeatTransferCoefficient = Double.NaN;

    public double getSupplyTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReturnTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getApproachTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatCapacityRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSupplyTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSupplyTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReturnTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReturnTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setApproachTemperature(double approach) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setApproachTemperature(double approach, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatCapacityRate(double heatCapacityRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOverallHeatTransferCoefficient(double overallHeatTransferCoefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasSupplyTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasReturnTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasApproachTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasHeatCapacityRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasOverallHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
