package neqsim.process.equipment.mixer;

import java.util.UUID;
import neqsim.thermo.phase.PhaseType;

/**
 * StaticPhaseMixer class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class StaticPhaseMixer extends StaticMixer {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for StaticPhaseMixer.
     *
     * @param name a {@link java.lang.String} object
     */
    public StaticPhaseMixer(String name) {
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
