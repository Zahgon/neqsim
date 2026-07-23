package neqsim.process.equipment.heatexchanger;

import java.util.UUID;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * NeqHeater class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class NeqHeater extends Heater {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    SystemInterface system;

    double dH = 0.0;

    /**
     * Constructor for NeqHeater.
     *
     * @param name name of heater
     */
    public NeqHeater(String name) {
        super(name);
    }

    /**
     * Constructor for NeqHeater.
     *
     * @param name name of heater
     * @param inStream input stream
     */
    public NeqHeater(String name, StreamInterface inStream) {
        super(name, inStream);
    }

    @Override
    public void setOutTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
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
}
