/*
 * ComponentGE.java
 *
 * Created on 10. juli 2000, 21:05
 */
package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseGE;
import neqsim.thermo.phase.PhaseInterface;

/**
 * Abstract class ComponentGE.
 *
 * @author Even Solbraa
 */
public abstract class ComponentGE extends Component implements ComponentGEInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected double gamma = 0;

    protected double gammaRefCor = 0;

    protected double lngamma = 0;

    protected double dlngammadt = 0;

    protected double dlngammadp = 0;

    protected double dlngammadtdt = 0.0;

    protected double[] dlngammadn;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentGE.class);

    /**
     * Constructor for ComponentGE.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentGE(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    @Override
    public double fugcoef(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fugcoefDiffPres(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fugcoefDiffTemp(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGamma() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLnGamma() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLnGammadt() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLnGammadtdt() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLnGammadn(int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLnGammadn(int k, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGammaRefCor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
