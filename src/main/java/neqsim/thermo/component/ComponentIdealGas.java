package neqsim.thermo.component;

import java.util.Arrays;
import neqsim.thermo.phase.PhaseInterface;

/**
 * Component implementation for the ideal gas model.
 *
 * @author esol
 */
public class ComponentIdealGas extends Component {

    private static final long serialVersionUID = 1000L;

    /**
     * Constructor for ComponentIdealGas.
     */
    public ComponentIdealGas() {
        this("default", 0.0, 0.0, 0);
    }

    /**
     * Constructor for ComponentIdealGas.
     *
     * @param name a {@link java.lang.String} object
     * @param moles a double
     * @param molesInPhase a double
     * @param compIndex a int
     */
    public ComponentIdealGas(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    @Override
    public ComponentIdealGas clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoef(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double logfugcoefdT(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double logfugcoefdP(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] logfugcoefdN(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double logfugcoefdNi(PhaseInterface phase, int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
