/*
 * GasScrubberSimple.java
 *
 * Created on 12. mars 2001, 19:48
 */
package neqsim.process.equipment.separator;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.separator.GasScrubberMechanicalDesign;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * GasScrubberSimple class.
 *
 * <p>
 * A simplified gas scrubber model that is a vertical separator designed primarily for removing liquid droplets from gas
 * streams. Unlike standard separators, the key performance metric is the K-value (Souders-Brown factor) rather than
 * liquid retention time.
 * </p>
 *
 * <h2>Capacity Utilization Setup</h2>
 *
 * <p>
 * To get meaningful capacity utilization from {@link #getCapacityUtilization()}, set:
 * </p>
 * <ol>
 * <li>{@link #setInternalDiameter(double)} — scrubber inner diameter [m]</li>
 * <li>{@link #setDesignGasLoadFactor(double)} — design K-factor [m/s], typically 0.04–0.10 for vertical scrubbers</li>
 * </ol>
 *
 * <p>
 * The orientation is automatically set to "vertical" and the design liquid level fraction defaults to 0.1 (10%). For
 * dry gas (no liquid phase), a default liquid density of 1000 kg/m³ is used.
 * </p>
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class GasScrubberSimple extends Separator {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(GasScrubberSimple.class);

    SystemInterface gasSystem;

    SystemInterface waterSystem;

    SystemInterface liquidSystem;

    SystemInterface thermoSystemCloned;

    StreamInterface inletStream;

    StreamInterface gasOutStream;

    StreamInterface liquidOutStream;

    /**
     * Constructor for GasScrubberSimple.
     *
     * @param name name of scrubber
     */
    public GasScrubberSimple(String name) {
        super(name);
        this.setOrientation("vertical");
        this.setDesignLiquidLevelFraction(0.1);
        // Use only K-value constraint for gas scrubbers
        useGasScrubberConstraints();
    }

    /**
     * Constructor for GasScrubberSimple.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.Stream} object
     */
    public GasScrubberSimple(String name, StreamInterface inletStream) {
        super(name, inletStream);
        this.setOrientation("vertical");
        this.setDesignLiquidLevelFraction(0.1);
        // Use only K-value constraint for gas scrubbers
        useGasScrubberConstraints();
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public GasScrubberMechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getLiquidOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getGasOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getGas() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getLiquid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcLiquidCarryoverFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
