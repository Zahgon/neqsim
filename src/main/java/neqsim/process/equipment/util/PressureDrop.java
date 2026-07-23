package neqsim.process.equipment.util;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * PressureDrop class. The pressure drop unit is used to simulate pressure drops in process plant. The proessure drop is
 * simulated using a constant enthalpy flash.
 *
 * @author esol
 * @version $Id: $Id
 */
public class PressureDrop extends ThrottlingValve {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PressureDrop.class);

    SystemInterface thermoSystem;

    double pressureDrop = 0.1;

    /**
     * Constructor for PressureDrop.
     *
     * @param name the name of the pressure drop unit
     */
    public PressureDrop(String name) {
        super(name);
    }

    public void setPressureDrop(double pressureDrop, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for PressureDropUnit.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public PressureDrop(String name, StreamInterface inletStream) {
        this(name);
        setInletStream(inletStream);
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
