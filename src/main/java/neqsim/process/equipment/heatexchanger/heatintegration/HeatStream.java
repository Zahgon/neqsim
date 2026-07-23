package neqsim.process.equipment.heatexchanger.heatintegration;

import java.io.Serializable;

/**
 * Represents a single process stream for heat integration (pinch) analysis.
 *
 * <p>
 * A heat stream has a supply temperature, target temperature, heat capacity flow rate (MCp), and can be classified as
 * HOT (needs cooling) or COLD (needs heating).
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class HeatStream implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Stream type enumeration.
     */
    public enum StreamType {

        /**
         * Hot stream — needs cooling (supply T greater than target T).
         */
        HOT,
        /**
         * Cold stream — needs heating (target T greater than supply T).
         */
        COLD
    }

    private String name;

    // Kelvin
    private double supplyTemperature;

    // Kelvin
    private double targetTemperature;

    // kW/K (MCp = mass_flow * Cp)
    private double heatCapacityFlowRate;

    private StreamType type;

    /**
     * Constructor for HeatStream.
     *
     * @param name stream name
     * @param supplyTemperature_C supply temperature in Celsius
     * @param targetTemperature_C target temperature in Celsius
     * @param heatCapacityFlowRate_kWperK heat capacity flow rate in kW/K
     */
    public HeatStream(String name, double supplyTemperature_C, double targetTemperature_C, double heatCapacityFlowRate_kWperK) {
        this.name = name;
        this.supplyTemperature = supplyTemperature_C + 273.15;
        this.targetTemperature = targetTemperature_C + 273.15;
        this.heatCapacityFlowRate = heatCapacityFlowRate_kWperK;
        if (supplyTemperature_C > targetTemperature_C) {
            this.type = StreamType.HOT;
        } else {
            this.type = StreamType.COLD;
        }
    }

    public double getEnthalpyChange() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSupplyTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSupplyTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTargetTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTargetTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatCapacityFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatCapacityFlowRate(double heatCapacityFlowRate_kWperK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamType getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSupplyTemperatureC(double supplyTemp_C) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetTemperatureC(double targetTemp_C) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
