/*
 * Kinetics.java
 *
 * Created on 3. august 2001, 23:05
 */
package neqsim.chemicalreactions.kinetics;

import java.util.Iterator;
import neqsim.chemicalreactions.ChemicalReactionOperations;
import neqsim.chemicalreactions.chemicalreaction.ChemicalReaction;
import neqsim.thermo.phase.PhaseInterface;

/**
 * Kinetics class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class Kinetics implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected ChemicalReactionOperations operations;

    double phiInfinite = 0.0;

    boolean isIrreversible;

    /**
     * Constructor for Kinetics.
     *
     * @param operations a {@link neqsim.chemicalreactions.ChemicalReactionOperations} object
     */
    public Kinetics(ChemicalReactionOperations operations) {
        this.operations = operations;
    }

    public void calcKinetics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcReacMatrix(PhaseInterface phase, PhaseInterface interPhase, int comp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPhiInfinite() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPseudoFirstOrderCoef(PhaseInterface phase, PhaseInterface interPhase, int comp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIrreversible() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
