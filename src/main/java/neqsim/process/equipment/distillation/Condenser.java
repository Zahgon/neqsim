package neqsim.process.equipment.distillation;

import java.util.UUID;
import neqsim.process.equipment.splitter.Splitter;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Condenser class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class Condenser extends SimpleTray {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double refluxRatio = 0.1;

    boolean refluxIsSet = false;

    double duty = 0.0;

    boolean totalCondenser = false;

    Splitter mixedStreamSplitter = null;

    private boolean separation_with_liquid_reflux = false;

    private double reflux_value;

    private String reflux_unit;

    /**
     * Constructor for the Condenser class.
     *
     * @param name a {@link java.lang.String} object
     */
    public Condenser(String name) {
        super(name);
    }

    public boolean isSeparation_with_liquid_reflux() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSeparation_with_liquid_reflux(boolean separation_with_liquid_reflux, double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTotalCondenser(boolean isTotalCondenser) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isTotalCondenser() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRefluxRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRefluxRatio(double refluxRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDuty(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getGasOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getProductOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getLiquidOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getLiquidProductStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Prepare the mixed stream before a condenser reflux flash.
     *
     * @throws IllegalStateException if no inlet streams are connected
     */
    private void prepareMixedStreamForRefluxFlash() {
        if (streams.isEmpty()) {
            throw new IllegalStateException("Condenser has no inlet streams");
        }
        SystemInterface thermoSystem = streams.get(0).getThermoSystem().clone();
        mixedStream.setThermoSystem(thermoSystem);
        mixedStream.getThermoSystem().setNumberOfPhases(2);
        mixedStream.getThermoSystem().init(0);
        mixStream();
    }
}
