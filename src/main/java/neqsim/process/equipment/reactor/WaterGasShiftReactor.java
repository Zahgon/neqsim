package neqsim.process.equipment.reactor;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Screening model for high-temperature and low-temperature water-gas shift service.
 *
 * <p>
 * The unit wraps {@link GibbsReactor} for the equilibrium reaction family dominated by {@code CO + H2O = CO2 + H2}.
 * Methane, nitrogen, and oxygen are treated as inert so the model represents a shift converter rather than another
 * reformer stage. It is intended for blue-H2 and syngas process templates where a fast, repeatable equilibrium endpoint
 * is more useful than a vendor-calibrated rate model.
 * </p>
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class WaterGasShiftReactor extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Shift reactor target temperature in Kelvin.
     */
    private double shiftTemperatureK = 623.15;

    /**
     * Pressure drop across the shift bed in bar.
     */
    private double pressureDropBar = 0.5;

    /**
     * Internal Gibbs equilibrium reactor from the most recent run.
     */
    private transient GibbsReactor equilibriumReactor;

    /**
     * Carbon monoxide conversion from the most recent run.
     */
    private double carbonMonoxideConversion = 0.0;

    /**
     * Hydrogen mole-flow gain from the most recent run.
     */
    private double hydrogenMoleFlowGain = 0.0;

    /**
     * Carbon dioxide mole-flow formation from the most recent run.
     */
    private double carbonDioxideMoleFlowFormation = 0.0;

    /**
     * Isothermal heat duty from the most recent run in kW.
     */
    private double heatDutyKW = 0.0;

    /**
     * WGS reaction quotient from the most recent run.
     */
    private double wgsEquilibriumRatio = Double.NaN;

    /**
     * Constructs a water-gas shift reactor without an inlet stream.
     *
     * @param name unit operation name
     */
    public WaterGasShiftReactor(String name) {
        super(name);
    }

    /**
     * Constructs a water-gas shift reactor with an inlet stream.
     *
     * @param name unit operation name
     * @param inletStream syngas inlet stream
     */
    public WaterGasShiftReactor(String name, StreamInterface inletStream) {
        super(name, inletStream);
    }

    public void setShiftTemperature(double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShiftTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShiftTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureDrop(double pressureDropBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCarbonMonoxideConversion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHydrogenMoleFlowGain() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCarbonDioxideMoleFlowFormation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWgsEquilibriumRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> getResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Updates reactor metrics after equilibrium calculation.
     *
     * @param outletSystem outlet equilibrium system
     * @param coIn inlet carbon monoxide amount
     * @param h2In inlet hydrogen amount
     * @param co2In inlet carbon dioxide amount
     */
    private void updateMetrics(SystemInterface outletSystem, double coIn, double h2In, double co2In) {
        double coOut = HydrogenProductionUtils.getComponentMoles(outletSystem, "CO");
        double h2Out = HydrogenProductionUtils.getComponentMoles(outletSystem, "hydrogen");
        double co2Out = HydrogenProductionUtils.getComponentMoles(outletSystem, "CO2");
        double waterOut = HydrogenProductionUtils.getComponentMoles(outletSystem, "water");
        carbonMonoxideConversion = coIn > 0.0 ? HydrogenProductionUtils.clamp((coIn - coOut) / coIn, 0.0, 1.0) : 0.0;
        hydrogenMoleFlowGain = h2Out - h2In;
        carbonDioxideMoleFlowFormation = co2Out - co2In;
        heatDutyKW = equilibriumReactor != null ? equilibriumReactor.getPower("kW") : 0.0;
        wgsEquilibriumRatio = calculateWgsEquilibriumRatio(outletSystem, coOut, waterOut, co2Out, h2Out);
    }

    /**
     * Calculates the WGS reaction quotient from outlet component amounts.
     *
     * @param outletSystem outlet system used only for finite-system validation
     * @param coOut outlet carbon monoxide amount
     * @param waterOut outlet water amount
     * @param co2Out outlet carbon dioxide amount
     * @param h2Out outlet hydrogen amount
     * @return WGS reaction quotient, or {@link Double#NaN} when undefined
     */
    private double calculateWgsEquilibriumRatio(SystemInterface outletSystem, double coOut, double waterOut, double co2Out, double h2Out) {
        if (outletSystem == null || coOut <= 0.0 || waterOut <= 0.0) {
            return Double.NaN;
        }
        return co2Out * h2Out / (coOut * waterOut);
    }

    /**
     * Converts temperature values to Kelvin.
     *
     * @param temperature temperature value
     * @param unit unit string, accepted values are K, C, and F
     * @return temperature in Kelvin
     */
    private double toKelvin(double temperature, String unit) {
        if (unit == null || "K".equalsIgnoreCase(unit)) {
            return temperature;
        }
        if ("C".equalsIgnoreCase(unit)) {
            return temperature + 273.15;
        }
        if ("F".equalsIgnoreCase(unit)) {
            return (temperature - 32.0) * 5.0 / 9.0 + 273.15;
        }
        throw new IllegalArgumentException("Unsupported temperature unit: " + unit);
    }

    /**
     * Validates positive finite values.
     *
     * @param value value to validate
     * @param parameterName parameter name used in exception messages
     */
    private void validatePositive(double value, String parameterName) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(parameterName + " must be finite and greater than zero");
        }
    }
}
