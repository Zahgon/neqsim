package neqsim.process.equipment.powergeneration.gasturbine;

import java.io.Serializable;

/**
 * Immutable catalog entry describing a gas turbine package at ISO conditions (15 °C, 1.013 bara, 60 % RH, sea level).
 *
 * <p>
 * All data in this class is sourced from publicly available OEM datasheets and trade press. Values are typical and
 * intended for screening / right-sizing studies, not for guaranteed performance calculations.
 * </p>
 *
 * @author neqsim
 * @version $Id: $Id
 */
public final class GasTurbineSpec implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Engine archetype.
     */
    public enum TurbineType {

        /**
         * Aircraft-derivative gas turbine (fast start, high efficiency).
         */
        AERODERIVATIVE,
        /**
         * Heavy industrial gas turbine (long overhaul interval, slower start).
         */
        INDUSTRIAL
    }

    private final String model;

    private final TurbineType type;

    private final double ratedPowerW;

    private final double heatRateKJPerKWh;

    private final double exhaustFlowKgPerS;

    private final double exhaustTemperatureK;

    private final double noxPpmDLE;

    private final double massTonnes;

    private final String description;

    /**
     * Full constructor.
     *
     * @param model engine model identifier
     * @param type aero-derivative or industrial
     * @param ratedPowerW ISO rated shaft power [W]
     * @param heatRateKJPerKWh ISO heat rate (LHV basis) [kJ/kWh]
     * @param exhaustFlowKgPerS ISO exhaust mass flow [kg/s]
     * @param exhaustTemperatureK ISO exhaust temperature [K]
     * @param noxPpmDLE NOx emission with dry low-emission combustor [ppmv @ 15 % O2]
     * @param massTonnes package dry mass [t]
     * @param description short text description
     */
    public GasTurbineSpec(String model, TurbineType type, double ratedPowerW, double heatRateKJPerKWh, double exhaustFlowKgPerS, double exhaustTemperatureK, double noxPpmDLE, double massTonnes, String description) {
        this.model = model;
        this.type = type;
        this.ratedPowerW = ratedPowerW;
        this.heatRateKJPerKWh = heatRateKJPerKWh;
        this.exhaustFlowKgPerS = exhaustFlowKgPerS;
        this.exhaustTemperatureK = exhaustTemperatureK;
        this.noxPpmDLE = noxPpmDLE;
        this.massTonnes = massTonnes;
        this.description = description;
    }

    public String getModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TurbineType getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatedPowerW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatedPowerMW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatRateKJPerKWh() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIsoEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExhaustFlowKgPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExhaustTemperatureK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNoxPpmDLE() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMassTonnes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
