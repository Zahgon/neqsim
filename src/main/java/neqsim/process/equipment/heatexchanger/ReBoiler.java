package neqsim.process.equipment.heatexchanger;

import java.util.UUID;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * ReBoiler class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ReBoiler extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    boolean setTemperature = false;

    SystemInterface system;

    private double reboilerDuty = 0.0;

    /**
     * Constructor for ReBoiler.
     *
     * @param name name of reboiler
     * @param inStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public ReBoiler(String name, StreamInterface inStream) {
        super(name, inStream);
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReboilerDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReboilerDuty(double reboilerDuty) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
