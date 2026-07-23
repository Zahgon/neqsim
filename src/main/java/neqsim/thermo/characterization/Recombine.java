package neqsim.thermo.characterization;

import neqsim.thermo.system.SystemInterface;

/**
 * Recombine class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class Recombine {

    SystemInterface gas, oil;

    private SystemInterface recombinedSystem = null;

    private double GOR = 1000.0;

    private double oilDesnity = 0.8;

    /**
     * Constructor for Recombine.
     *
     * @param gas a {@link neqsim.thermo.system.SystemInterface} object
     * @param oil a {@link neqsim.thermo.system.SystemInterface} object
     */
    public Recombine(SystemInterface gas, SystemInterface oil) {
    }

    public SystemInterface runRecombination() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGOR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGOR(double GOR) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilDesnity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilDesnity(double oilDesnity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface getRecombinedSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
