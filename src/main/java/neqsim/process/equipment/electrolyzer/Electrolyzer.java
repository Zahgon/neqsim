package neqsim.process.equipment.electrolyzer;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.Fluid;
import neqsim.thermo.system.SystemInterface;

/**
 * Electrolyzer unit converting water to hydrogen and oxygen using electrical energy.
 *
 * @author esol
 */
public class Electrolyzer extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Electrolyzer.class);

    private StreamInterface waterInlet;

    private Stream hydrogenOutStream;

    private Stream oxygenOutStream;

    // V
    private double cellVoltage = 1.23;

    // C/mol e-
    private static final double FARADAY_CONSTANT = 96485.3329;

    /**
     * Molar mass of hydrogen (kg/mol).
     */
    private static final double MW_H2 = 0.002016;

    /**
     * Selected technology. Null preserves the original (1.23 V) behaviour.
     */
    private ElectrolyzerTechnology technology = null;

    /**
     * Optional polarisation model. When set, drives {@link #cellVoltage} from current density.
     */
    private ElectrolyzerIVCharacteristic ivCharacteristic = null;

    /**
     * Current density (A/cm2), used when {@link #ivCharacteristic} is non-null.
     */
    private double currentDensity = 0.0;

    /**
     * Faradaic (current) efficiency, fraction of electrons that split water (0..1).
     */
    private double faradaicEfficiency = 1.0;

    /**
     * Stack power computed by the most recent {@link #run(java.util.UUID)} (W).
     */
    private double stackPower = 0.0;

    /**
     * Operating mode of the electrolyzer.
     */
    public enum OperationMode {

        /**
         * Water-feed driven: the inlet water rate sets production; power is an output.
         */
        WATER_FEED,
        /**
         * Power driven: available electrical power sets production; water demand is an output.
         */
        POWER
    }

    /**
     * Selected operating mode. Default {@link OperationMode#WATER_FEED} for backward compatibility.
     */
    private OperationMode operationMode = OperationMode.WATER_FEED;

    // --- NIP-2: stack geometry / sizing ---
    /**
     * Active area per cell (cm2).
     */
    private double activeCellArea = 0.0;

    /**
     * Number of cells in series in the stack.
     */
    private int numberOfCells = 0;

    /**
     * Explicit total active area (cm2). Overrides {@code activeCellArea * numberOfCells} when set.
     */
    private double stackActiveArea = 0.0;

    /**
     * Rated (nameplate) stack power (W).
     */
    private double ratedPower = 0.0;

    /**
     * Nominal current density used for sizing and as the inversion upper bound (A/cm2).
     */
    private double nominalCurrentDensity = 0.0;

    // --- NIP-1: power-driven mode ---
    /**
     * Available electrical (AC, system-level) power for the most recent run (W).
     */
    private double availablePower = 0.0;

    /**
     * Electrical power curtailed because available power exceeded rated power (W).
     */
    private double curtailedPower = 0.0;

    /**
     * Total stack current from the most recent run (A).
     */
    private double stackCurrent = 0.0;

    // --- NIP-3: minimum turndown / standby ---
    /**
     * Minimum load as a fraction of rated power; below this the stack goes to standby (0..1).
     */
    private double minimumLoadFraction = 0.0;

    /**
     * Standby auxiliary draw as a fraction of rated power while idling (0..1).
     */
    private double standbyPowerFraction = 0.0;

    /**
     * True if the most recent run left the stack in standby (no production).
     */
    private boolean standby = false;

    // --- NIP-4: ramp-rate limiting / transient support ---
    /**
     * Maximum ramp rate as a fraction of rated power per second (0 = unlimited).
     */
    private double maxRampRate = 0.0;

    /**
     * System power actually delivered after the previous transient step (W); negative = unset.
     */
    private double operatingPower = -1.0;

    // --- NIP-5: balance-of-plant losses ---
    /**
     * Rectifier (AC/DC) efficiency (0..1].
     */
    private double rectifierEfficiency = 1.0;

    /**
     * Auxiliary (pump, thermal management) load as a fraction of stack power (>= 0).
     */
    private double auxiliaryLoadFraction = 0.0;

    // --- NIP-6: thermal model ---
    /**
     * Thermoneutral voltage (V), HHV basis at 25 C (Larminie &amp; Dicks).
     */
    private static final double V_THERMONEUTRAL = 1.481;

    /**
     * Molar mass of water (kg/mol).
     */
    private static final double MW_H2O = 0.018015;

    // --- NIP-7: hydrogen delivery pressure ---
    /**
     * Hydrogen delivery pressure (bara); 0 keeps the inlet pressure.
     */
    private double hydrogenDeliveryPressure = 0.0;

    /**
     * Universal gas constant (J/mol/K).
     */
    private static final double R_GAS = 8.314462618;

    /**
     * Constructor for Electrolyzer.
     *
     * @param name name of unit
     */
    public Electrolyzer(String name) {
        super(name);
    }

    /**
     * Constructor for Electrolyzer.
     *
     * @param name name of unit
     * @param inletStream water inlet stream
     */
    public Electrolyzer(String name, StreamInterface inletStream) {
        this(name);
        setInletStream(inletStream);
    }

    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getHydrogenOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCellVoltage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCellVoltage(double cellVoltage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOxygenOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Set the hydrogen and oxygen product stream flow rates, pressures and temperature, and run them.
     *
     * @param hydrogenFlow hydrogen molar flow (mole/sec)
     * @param oxygenFlow oxygen molar flow (mole/sec)
     * @param hydrogenPressure hydrogen delivery pressure (bara)
     * @param oxygenPressure oxygen delivery pressure (bara)
     * @param temperatureK product temperature (K)
     * @param id calculation identifier
     */
    private void setProductStreams(double hydrogenFlow, double oxygenFlow, double hydrogenPressure, double oxygenPressure, double temperatureK, UUID id) {
        hydrogenOutStream.setFlowRate(hydrogenFlow, "mole/sec");
        hydrogenOutStream.setPressure(hydrogenPressure, "bara");
        hydrogenOutStream.setTemperature(temperatureK, "K");
        hydrogenOutStream.run(id);
        oxygenOutStream.setFlowRate(oxygenFlow, "mole/sec");
        oxygenOutStream.setPressure(oxygenPressure, "bara");
        oxygenOutStream.setTemperature(temperatureK, "K");
        oxygenOutStream.run(id);
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTechnology(ElectrolyzerTechnology technology) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ElectrolyzerTechnology getTechnology() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIVCharacteristic(ElectrolyzerIVCharacteristic ivCharacteristic) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ElectrolyzerIVCharacteristic getIVCharacteristic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCurrentDensity(double currentDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCurrentDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFaradaicEfficiency(double faradaicEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFaradaicEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStackPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpecificEnergyConsumption_kWh_per_kg_H2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // NIP-1: power-driven operating mode
    // ==========================================================================
    public void setOperationMode(OperationMode operationMode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OperationMode getOperationMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAvailablePower(double power) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAvailablePower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCurtailedPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStackCurrent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compute the cell voltage at a given current density and temperature, using the attached I-V characteristic when
     * present and the fixed cell voltage otherwise.
     *
     * @param j current density (A/cm2)
     * @param temperatureK temperature (K)
     * @return cell voltage (V)
     */
    private double cellVoltageAt(double j, double temperatureK) {
        if (ivCharacteristic != null) {
            return ivCharacteristic.getCellVoltage(j, temperatureK);
        }
        return cellVoltage;
    }

    /**
     * Solve the stack-power balance {@code P = j * A * V_cell(j, T)} for the current density. With no I-V characteristic
     * the cell voltage is constant and the solution is explicit; otherwise a bounded bisection is used (the balance is
     * monotonically increasing in current density).
     *
     * @param targetStackPower target stack power (W)
     * @param temperatureK temperature (K)
     * @return current density (A/cm2)
     */
    private double solveCurrentDensityForStackPower(double targetStackPower, double temperatureK) {
        double area = getStackActiveArea();
        if (targetStackPower <= 0.0) {
            return 0.0;
        }
        if (ivCharacteristic == null) {
            double j = targetStackPower / (area * cellVoltage);
            double jmax = currentDensityUpperBound();
            return jmax > 0.0 ? Math.min(j, jmax) : j;
        }
        double lo = 1.0e-6;
        double hi = currentDensityUpperBound();
        if (hi <= 0.0) {
            hi = 3.0;
        }
        double powerAtHi = hi * area * ivCharacteristic.getCellVoltage(hi, temperatureK);
        if (targetStackPower >= powerAtHi) {
            return hi;
        }
        for (int i = 0; i < 100; i++) {
            double mid = 0.5 * (lo + hi);
            double power = mid * area * ivCharacteristic.getCellVoltage(mid, temperatureK);
            if (power < targetStackPower) {
                lo = mid;
            } else {
                hi = mid;
            }
            if (hi - lo < 1.0e-7) {
                break;
            }
        }
        return 0.5 * (lo + hi);
    }

    /**
     * Upper bound for current density used in sizing and inversion: the nominal current density when set, otherwise the
     * technology default, otherwise zero (unbounded).
     *
     * @return current-density upper bound (A/cm2), or 0 if unknown
     */
    private double currentDensityUpperBound() {
        if (nominalCurrentDensity > 0.0) {
            return nominalCurrentDensity;
        }
        if (technology != null) {
            return technology.getDefaultCurrentDensity();
        }
        return 0.0;
    }

    // ==========================================================================
    // NIP-2: stack geometry / sizing
    // ==========================================================================
    public void setActiveCellArea(double activeCellArea) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActiveCellArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfCells(int numberOfCells) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfCells() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStackActiveArea(double stackActiveArea) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStackActiveArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedPower(double ratedPower) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatedPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNominalCurrentDensity(double nominalCurrentDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNominalCurrentDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void sizeStack(double ratedPowerW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void sizeStack(double ratedPowerW, double nominalJ, double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // NIP-3: minimum turndown / standby
    // ==========================================================================
    public void setMinimumLoadFraction(double minimumLoadFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumLoadFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStandbyPowerFraction(double standbyPowerFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStandbyPowerFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isStandby() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // NIP-4: ramp-rate limiting
    // ==========================================================================
    public void setMaxRampRate(double maxRampRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxRampRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOperatingPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // NIP-5: balance-of-plant losses (system vs stack efficiency)
    // ==========================================================================
    public void setRectifierEfficiency(double rectifierEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRectifierEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAuxiliaryLoadFraction(double auxiliaryLoadFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAuxiliaryLoadFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Convert a stack (DC) power into the corresponding system (AC) power, adding rectifier losses and auxiliary loads.
     *
     * @param stackPowerW stack power (W)
     * @return system power (W)
     */
    private double systemPowerFromStack(double stackPowerW) {
        return stackPowerW / rectifierEfficiency + auxiliaryLoadFraction * stackPowerW;
    }

    /**
     * Convert a system (AC) power budget into the stack (DC) power it can deliver.
     *
     * @param systemPowerW system power (W)
     * @return stack power (W)
     */
    private double stackPowerFromSystem(double systemPowerW) {
        return systemPowerW / (1.0 / rectifierEfficiency + auxiliaryLoadFraction);
    }

    public double getSystemPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSystemSpecificEnergyConsumption_kWh_per_kg_H2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // NIP-6: thermal model + water consumption
    // ==========================================================================
    public double getWasteHeat() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterConsumption(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // NIP-7: hydrogen delivery pressure / downstream compression
    // ==========================================================================
    public void setHydrogenDeliveryPressure(double hydrogenDeliveryPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHydrogenDeliveryPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHydrogenCompressionPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
