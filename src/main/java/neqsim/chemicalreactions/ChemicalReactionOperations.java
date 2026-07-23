/*
 * ChemicalReactionOperations.java
 *
 * Created on 4. februar 2001, 20:06
 */
package neqsim.chemicalreactions;

import java.util.HashSet;
import java.util.Iterator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.chemicalreactions.chemicalequilibrium.ChemicalEquilibrium;
import neqsim.chemicalreactions.chemicalequilibrium.LinearProgrammingChemicalEquilibrium;
import neqsim.chemicalreactions.chemicalreaction.ChemicalReactionList;
import neqsim.chemicalreactions.kinetics.Kinetics;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * ChemicalReactionOperations class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ChemicalReactionOperations implements neqsim.thermo.ThermodynamicConstantsInterface, Cloneable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ChemicalReactionOperations.class);

    SystemInterface system;

    ComponentInterface[] components;

    ChemicalReactionList reactionList = new ChemicalReactionList();

    String[] componentNames;

    String[] allComponentNames;

    String[] elements;

    double[][] Amatrix;

    double[] nVector;

    int iter = 0;

    double[] bVector;

    int phase = 1;

    double[] chemRefPot;

    double[] newMoles;

    double inertMoles = 0.0;

    ChemicalEquilibrium solver;

    double deltaReactionHeat = 0.0;

    boolean firsttime = false;

    Kinetics kineticsSolver;

    LinearProgrammingChemicalEquilibrium initCalc;

    /**
     * Chemical reactions are only solved in the aqueous phase.
     *
     * <p>
     * Chemical equilibrium calculations (e.g., water dissociation for pH) are only meaningful in an aqueous phase. This
     * method returns the index of the aqueous phase if one exists, or -1 if no aqueous phase is present.
     * </p>
     *
     * @return index of the reactive (aqueous) phase, or -1 if no aqueous phase exists
     */
    private int getReactivePhaseIndex() {
        int nPhases = system.getNumberOfPhases();
        if (nPhases <= 0) {
            return -1;
        }
        // Look for aqueous phase by checking actual phase type, not just asking system
        // (system.getPhaseNumberOfPhase returns 0 as default if not found, which is wrong)
        for (int i = 0; i < nPhases; i++) {
            String phaseTypeName = system.getPhase(i).getPhaseTypeName();
            if ("aqueous".equalsIgnoreCase(phaseTypeName)) {
                return i;
            }
        }
        // Fallback: look for liquid phase (used during initialization before flash assigns phase types)
        for (int i = 0; i < nPhases; i++) {
            String phaseTypeName = system.getPhase(i).getPhaseTypeName();
            if ("liquid".equalsIgnoreCase(phaseTypeName) || "oil".equalsIgnoreCase(phaseTypeName)) {
                return i;
            }
        }
        // No aqueous/liquid phase found - return -1 to signal chemical equilibrium should be skipped.
        return -1;
    }

    /**
     * Check if a phase is actually aqueous (not just liquid). This is stricter than getReactivePhaseIndex() which also
     * accepts liquid.
     *
     * @param phaseNum the phase number to check
     * @return true if the phase is aqueous, false otherwise
     */
    private boolean isPhaseAqueous(int phaseNum) {
        if (phaseNum < 0 || phaseNum >= system.getNumberOfPhases()) {
            return false;
        }
        String phaseTypeName = system.getPhase(phaseNum).getPhaseTypeName();
        return "aqueous".equalsIgnoreCase(phaseTypeName);
    }

    /**
     * Re-initialize equilibrium helpers for the selected reactive phase.
     *
     * <p>
     * The internal matrices (A, b, initial-estimate solver) depend on which phase is treated as the reactive phase. When
     * the system changes between 1/2/3-phase configurations during a flash, the reactive phase index can change and we
     * must rebuild these structures.
     * </p>
     *
     * @param phaseNum phase index to use as reactive phase
     */
    private void reinitializeForReactivePhase(int phaseNum) {
        this.phase = phaseNum;
        setReactiveComponents(phaseNum);
        reactionList.checkReactions(system.getPhase(phaseNum));
        reactionList.createReactionMatrix(system.getPhase(phaseNum), components);
        chemRefPot = calcChemRefPot(phaseNum);
        elements = getAllElements();
        initCalc = null;
        Amatrix = null;
        try {
            initCalc = new LinearProgrammingChemicalEquilibrium(chemRefPot, components, elements, this, phase);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        setComponents(phaseNum);
        Amatrix = calcAmatrix();
        nVector = calcNVector();
        bVector = calcBVector();
        firsttime = true;
    }

    /**
     * Constructor for ChemicalReactionOperations.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ChemicalReactionOperations(SystemInterface system) {
        boolean newcomps = true;
        int old = system.getPhase(0).getNumberOfComponents();
        this.system = system;
        // During initialization, use the reactive phase if available, else default to phase 0.
        // Actual chemical equilibrium solving will only occur on aqueous phases.
        int reactivePhase = getReactivePhaseIndex();
        this.phase = reactivePhase >= 0 ? reactivePhase : 0;
        do {
            // if statement added by Procede
            if (!newcomps) {
                break;
            }
            componentNames = system.getComponentNames();
            reactionList.readReactions(system);
            reactionList.removeJunkReactions(componentNames);
            reactionList.removeDependentReactions();
            allComponentNames = reactionList.getAllComponents();
            this.addNewComponents();
            if (system.getPhase(0).getNumberOfComponents() == old) {
                newcomps = false;
            }
            old = system.getPhase(0).getNumberOfComponents();
        } while (newcomps);
        components = new ComponentInterface[allComponentNames.length];
        if (components.length > 0) {
            reactivePhase = getReactivePhaseIndex();
            this.phase = reactivePhase >= 0 ? reactivePhase : 0;
            setReactiveComponents();
            reactionList.checkReactions(system.getPhase(phase));
            reactionList.createReactionMatrix(system.getPhase(phase), components);
            chemRefPot = calcChemRefPot(phase);
            elements = getAllElements();
            try {
                initCalc = new LinearProgrammingChemicalEquilibrium(chemRefPot, components, elements, this, phase);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
            setComponents();
            Amatrix = calcAmatrix();
            nVector = calcNVector();
            bVector = calcBVector();
        } else {
            system.isChemicalSystem(false);
        }
        kineticsSolver = new Kinetics(this);
    }

    public void setSystem(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ChemicalReactionOperations clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setComponents(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReactiveComponents(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReactiveComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcInertMoles(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void sortReactiveComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addNewComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getAllElements() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasReactions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calcNVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calcBVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] calcAmatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calcChemRefPot(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void updateMoles(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean solveChemEq(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean solveChemEq(int phaseNum, int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double solveKinetics(int phaseNum, PhaseInterface interPhase, int component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Kinetics getKinetics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ChemicalReactionList getReactionList() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ComponentInterface[] getComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getAmatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double reacHeat(int phaseNum, String component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeltaReactionHeat() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDeltaReactionHeat(double deltaReactionHeat) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // public Matrix calcReacRates(int phaseNum){
    // // System.out.println(" vol " + system.getPhase()[0].getMolarVolume());
    // return getReactionList().calcReacRates(system.getPhase(phaseNum), components);
    // }
    public void setReactionList(ChemicalReactionList reactionList) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
