/*
 * PhaseGEUniquacmodifiedHV.java
 *
 * Created on 18. juli 2000, 20:30
 */
package neqsim.thermo.phase;

/**
 * PhaseGEUniquacmodifiedHV class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseGEUniquacmodifiedHV extends PhaseGEUniquac {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PhaseGEUniquacmodifiedHV.
     */
    public PhaseGEUniquacmodifiedHV() {
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExcessGibbsEnergy(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
