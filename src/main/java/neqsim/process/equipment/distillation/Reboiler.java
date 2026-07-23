package neqsim.process.equipment.distillation;

import java.util.UUID;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Reboiler class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class Reboiler extends neqsim.process.equipment.distillation.SimpleTray {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double refluxRatio = 0.1;

    boolean refluxIsSet = false;

    double duty = 0.0;

    /**
     * Constructor for Reboiler.
     *
     * @param name name of unit operation
     */
    public Reboiler(String name) {
        super(name);
    }

    public double getRefluxRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRefluxRatio(double refluxRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearRefluxRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRefluxSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDuty(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Prepare the mixed stream before a reboiler reflux flash.
     *
     * @throws IllegalStateException if no inlet streams are connected
     */
    private void prepareMixedStreamForRefluxFlash() {
        if (streams.isEmpty()) {
            throw new IllegalStateException("Reboiler has no inlet streams");
        }
        SystemInterface thermoSystem = streams.get(0).getThermoSystem().clone();
        mixedStream.setThermoSystem(thermoSystem);
        mixedStream.getThermoSystem().setNumberOfPhases(2);
        mixedStream.getThermoSystem().init(0);
        mixStream();
    }
}
