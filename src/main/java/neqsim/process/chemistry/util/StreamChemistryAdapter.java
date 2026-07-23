package neqsim.process.chemistry.util;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Adapter that extracts chemistry-relevant scalars from a NeqSim {@link StreamInterface} or {@link SystemInterface}.
 *
 * <p>
 * The chemistry models in {@code neqsim.process.chemistry} historically took only scalar inputs (Ca mg/L, H2S ppm,
 * etc.). This adapter is the single bridge used by every performance and compatibility model to pull those scalars from
 * a real flowsheet stream so the manual transcription step is eliminated.
 * </p>
 *
 * <p>
 * The adapter is robust: if a phase or component is missing the corresponding getter returns {@code 0.0} (or
 * {@code Double.NaN} for pH which is undefined without an aqueous phase). All concentrations are reported in
 * conventional oilfield units (mg/L, ppm, bara, Celsius).
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class StreamChemistryAdapter implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Source stream (may be null if built from a SystemInterface directly).
     */
    private final transient StreamInterface stream;

    /**
     * Source thermo system.
     */
    private final transient SystemInterface system;

    /**
     * Build an adapter from a NeqSim stream.
     *
     * @param stream a flowsheet stream that has been run
     */
    public StreamChemistryAdapter(StreamInterface stream) {
        this.stream = stream;
        this.system = stream == null ? null : stream.getFluid();
    }

    /**
     * Build an adapter from a thermo system directly.
     *
     * @param system a thermo system
     */
    public StreamChemistryAdapter(SystemInterface system) {
        this.stream = null;
        this.system = system;
    }

    public double getTemperatureCelsius() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPartialPressureBara(String component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAqueousConcentrationMgL(String component, double molarMassGmol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCalciumMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIronMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBicarbonateMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getChlorideMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSodiumMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSulphateMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBariumMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2SInGasPpm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasFlowSm3PerDay() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTdsMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double estimateWallShearStressPa(double pipeDiameterM, double velocityMs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
