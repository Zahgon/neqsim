package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentCPAInterface;
import neqsim.thermo.mixingrule.CPAMixingRulesInterface;

/**
 * PhaseCPAInterface interface.
 *
 * <p>
 * This interface defines the contract for CPA (Cubic Plus Association) phase implementations. It provides default
 * implementations for the radial distribution function and its derivatives, which are the same for all cubic equations
 * of state (SRK, PR, UMR) based on the simplified Carnahan-Starling hard-sphere model.
 * </p>
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public interface PhaseCPAInterface extends PhaseEosInterface {

    /**
     * Getter for property hcpatot.
     *
     * @return a double
     */
    double getHcpatot();

    /**
     * getCrossAssosiationScheme.
     *
     * @param comp1 a int
     * @param comp2 a int
     * @param site1 a int
     * @param site2 a int
     * @return a int
     */
    int getCrossAssosiationScheme(int comp1, int comp2, int site1, int site2);

    /**
     * getGcpa.
     *
     * @return a double
     */
    public double getGcpa();

    /**
     * getGcpav.
     *
     * @return a double
     */
    public double getGcpav();

    /**
     * getTotalNumberOfAccociationSites.
     *
     * @return a int
     */
    public int getTotalNumberOfAccociationSites();

    /**
     * setTotalNumberOfAccociationSites.
     *
     * @param totalNumberOfAccociationSites a int
     */
    public void setTotalNumberOfAccociationSites(int totalNumberOfAccociationSites);

    /**
     * getCpaMixingRule.
     *
     * @return a {@link neqsim.thermo.mixingrule.CPAMixingRulesInterface} object
     */
    public CPAMixingRulesInterface getCpaMixingRule();

    // ==================== Default CPA Calculation Methods ====================
    // These radial distribution functions are the same for all cubic EOS (SRK, PR, UMR)
    // based on the simplified Carnahan-Starling hard-sphere model.
    default double calc_hCPA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default double calc_g() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default double calc_lngV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default double calc_lngVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default double calc_lngVVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
