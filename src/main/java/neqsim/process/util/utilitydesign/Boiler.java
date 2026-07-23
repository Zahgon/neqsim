package neqsim.process.util.utilitydesign;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.GsonBuilder;

/**
 * Screening-level fired steam boiler / steam-generation package sizer.
 *
 * <p>
 * Collects steam heating duties, computes the fuel-fired thermal input required (accounting for boiler efficiency), the
 * resulting fuel mass demand, generated steam mass flow, boiler feedwater and blowdown flows, forced-draught fan power
 * and the associated CO<sub>2</sub> emissions and operating cost. The model is deterministic and intended for
 * early-stage utility screening, not detailed combustion design.
 * </p>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * {@code
 * Boiler boiler = new Boiler("HP Boiler");
 * boiler.addSteamDuty("Reboiler", 5000.0); // kW
 * boiler.setBoilerEfficiency(0.85);
 * boiler.calculate();
 * double fuelKgh = boiler.getFuelMassDemandKgh();
 * }
 * </pre>
 *
 * @author NeqSim
 * @version 1.0
 */
public class Boiler implements Serializable {

    /**
     * Serialization version identifier.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Schema version for the emitted JSON / results map.
     */
    public static final String SCHEMA_VERSION = "1.0";

    /**
     * Equipment name.
     */
    private String name = "Boiler";

    /**
     * Boiler thermal efficiency (fuel-to-steam), default 0.85.
     */
    private double boilerEfficiency = 0.85;

    /**
     * Fuel lower heating value [MJ/kg], default natural gas 47.0.
     */
    private double fuelLowHeatingValueMJperKg = 47.0;

    /**
     * CO2 produced per unit mass of fuel burned [kg/kg], default natural gas 2.75.
     */
    private double co2FuelFactorKgPerKg = 2.75;

    /**
     * Steam enthalpy rise from feedwater to delivered steam [kJ/kg], default 2200.
     */
    private double steamEnthalpyRiseKJperKg = 2200.0;

    /**
     * Continuous blowdown as a fraction of steam generation, default 0.02.
     */
    private double blowdownFraction = 0.02;

    /**
     * Forced-draught fan electrical power as a fraction of fuel thermal input, default 0.01.
     */
    private double fanPowerFraction = 0.01;

    /**
     * Annual operating hours, default 8000.
     */
    private double annualOperatingHours = 8000.0;

    /**
     * Fuel-gas cost [$/kg], default 0.25.
     */
    private double fuelGasCostPerKg = 0.25;

    /**
     * Electricity cost [$/kWh], default 0.10.
     */
    private double electricityCostPerKWh = 0.10;

    /**
     * Carbon tax [$/tonne CO2], default 0.0.
     */
    private double carbonTaxPerTonne = 0.0;

    /**
     * Steam heating demands.
     */
    private final List<SteamDuty> duties = new ArrayList<SteamDuty>();

    // Results
    private double totalSteamDutyKW = 0.0;

    private double fuelThermalKW = 0.0;

    private double fuelMassDemandKgh = 0.0;

    private double steamGenerationKgh = 0.0;

    private double feedwaterFlowKgh = 0.0;

    private double blowdownFlowKgh = 0.0;

    private double fanPowerKW = 0.0;

    private double co2TonnePerYear = 0.0;

    private double annualOperatingCost = 0.0;

    private boolean calculated = false;

    /**
     * A single steam heating duty served by the boiler.
     */
    public static class SteamDuty implements Serializable {

        private static final long serialVersionUID = 1000L;

        /**
         * Demand name.
         */
        public final String name;

        /**
         * Required steam thermal duty [kW].
         */
        public final double dutyKW;

        /**
         * Creates a steam duty.
         *
         * @param name demand name
         * @param dutyKW thermal duty in kW
         */
        public SteamDuty(String name, double dutyKW) {
            this.name = name;
            this.dutyKW = dutyKW;
        }
    }

    /**
     * Creates a boiler with the default name.
     */
    public Boiler() {
    }

    /**
     * Creates a named boiler.
     *
     * @param name equipment name
     */
    public Boiler(String name) {
        this.name = name;
    }

    public void addSteamDuty(String name, double dutyKW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void ensureCalculated() {
        if (!calculated) {
            calculate();
        }
    }

    public Map<String, Object> toResultsMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // Setters
    // ==========================================================================
    public void setBoilerEfficiency(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFuelLowHeatingValueMJperKg(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCo2FuelFactorKgPerKg(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSteamEnthalpyRiseKJperKg(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBlowdownFraction(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFanPowerFraction(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAnnualOperatingHours(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFuelGasCostPerKg(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setElectricityCostPerKWh(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCarbonTaxPerTonne(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // Result getters
    // ==========================================================================
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalSteamDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelThermalKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelMassDemandKgh() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSteamGenerationKgh() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFeedwaterFlowKgh() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBlowdownFlowKgh() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFanPowerKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCo2TonnePerYear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAnnualOperatingCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
