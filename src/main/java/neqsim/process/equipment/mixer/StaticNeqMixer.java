/*
 * StaticNeqMixer.java
 *
 * Created on 11. mars 2001, 01:49
 */
package neqsim.process.equipment.mixer;

import java.util.UUID;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * StaticNeqMixer class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class StaticNeqMixer extends StaticMixer {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for StaticNeqMixer.
     *
     * @param name a {@link java.lang.String} object
     */
    public StaticNeqMixer(String name) {
        super(name);
    }

    @Override
    public void mixStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
