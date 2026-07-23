package neqsim.process.equipment.lng;

import java.io.Serializable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Models the BOG handling network on an LNG carrier or terminal.
 *
 * <p>
 * The BOG handling network determines the fate of boil-off gas generated in the cargo tanks. On a modern LNG carrier,
 * BOG can be:
 * </p>
 * <ul>
 * <li><b>Fuel for propulsion:</b> Used as fuel in DFDE (dual fuel diesel electric) engines or steam boilers</li>
 * <li><b>Reliquefied:</b> Compressed and cooled to return to the cargo tanks as liquid</li>
 * <li><b>Burned in GCU:</b> Gas Combustion Unit for excess BOG disposal</li>
 * <li><b>Vented:</b> Emergency only — environmental regulations prohibit routine venting</li>
 * </ul>
 *
 * <p>
 * The network acts as a sink for BOG and determines the net cargo loss rate. The reliquefaction return reduces the
 * effective boil-off, while fuel consumption increases it. The split between handling modes affects both the economic
 * outcome and the compositional ageing rate.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class LNGBOGHandlingNetwork implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1010L;

    /**
     * Logger object.
     */
    private static final Logger logger = LogManager.getLogger(LNGBOGHandlingNetwork.class);

    /**
     * BOG handling mode.
     */
    public enum HandlingMode {

        /**
         * BOG used as fuel for propulsion (steam turbine, DFDE).
         */
        FUEL_ONLY,
        /**
         * BOG reliquefied and returned to cargo tanks.
         */
        RELIQUEFACTION,
        /**
         * Combination of fuel use and reliquefaction.
         */
        FUEL_PLUS_RELIQUEFACTION,
        /**
         * Excess BOG burned in Gas Combustion Unit.
         */
        GCU,
        /**
         * MEGI (M-type, Electronically Controlled, Gas Injection) engine fuel.
         */
        MEGI
    }

    /**
     * Current handling mode.
     */
    private HandlingMode handlingMode = HandlingMode.FUEL_ONLY;

    /**
     * Fuel gas consumption rate (kg/hr). Vessel propulsion demand.
     */
    private double fuelGasConsumptionRate = 5000.0;

    /**
     * Reliquefaction plant capacity (kg/hr). Typical range 3000-8000 kg/hr.
     */
    private double reliquefactionCapacity = 5000.0;

    /**
     * Reliquefaction efficiency (fraction of BOG successfully reliquefied).
     */
    private double reliquefactionEfficiency = 0.90;

    /**
     * Reliquefaction power consumption (kW per kg/hr of reliquefied gas).
     */
    private double reliquefactionSpecificPower = 0.8;

    /**
     * GCU capacity (kg/hr).
     */
    private double gcuCapacity = 10000.0;

    /**
     * Whether the loaded voyage is in progress (true) or ballast voyage (false).
     */
    private boolean loadedVoyage = true;

    /**
     * Vessel speed (knots). Affects fuel consumption.
     */
    private double vesselSpeed = 19.5;

    /**
     * Base fuel gas consumption at design speed (kg/hr).
     */
    private double baseFuelConsumption = 5000.0;

    /**
     * Speed exponent for fuel consumption (Q ~ V^n, typically n=2.5-3.0).
     */
    private double speedExponent = 2.8;

    /**
     * Design speed (knots).
     */
    private double designSpeed = 19.5;

    /**
     * Default constructor.
     */
    public LNGBOGHandlingNetwork() {
    }

    /**
     * Constructor with handling mode.
     *
     * @param mode BOG handling mode
     */
    public LNGBOGHandlingNetwork(HandlingMode mode) {
        this.handlingMode = mode;
    }

    public BOGDisposition calculateDisposition(double bogGeneratedKgHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateFuelDemand() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * BOG disposition breakdown across handling modes.
     */
    public static class BOGDisposition implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1011L;

        /**
         * Total BOG generated (kg/hr).
         */
        public double bogGenerated;

        /**
         * BOG consumed as fuel (kg/hr).
         */
        public double bogToFuel;

        /**
         * BOG reliquefied and returned to cargo (kg/hr).
         */
        public double bogReliquefied;

        /**
         * BOG burned in GCU (kg/hr).
         */
        public double bogToGCU;

        /**
         * BOG vented (emergency only) (kg/hr).
         */
        public double bogVented;

        /**
         * Net cargo loss (kg/hr) = generated - reliquefied.
         */
        public double netCargoLoss;

        /**
         * Reliquefaction power consumption (kW).
         */
        public double reliquefactionPowerKW;

        public double getNetBOGRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isVenting() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getReliquefactionFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public HandlingMode getHandlingMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHandlingMode(HandlingMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelGasConsumptionRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFuelGasConsumptionRate(double rate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReliquefactionCapacity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReliquefactionCapacity(double capacity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReliquefactionEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReliquefactionEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGcuCapacity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGcuCapacity(double capacity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isLoadedVoyage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLoadedVoyage(boolean loaded) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVesselSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVesselSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBaseFuelConsumption() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBaseFuelConsumption(double consumption) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReliquefactionSpecificPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReliquefactionSpecificPower(double power) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
