/*
 * ChemicalReactionList.java
 *
 * Created on 4. februar 2001, 15:32
 */
package neqsim.chemicalreactions.chemicalreaction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * ChemicalReactionList class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ChemicalReactionList implements ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ChemicalReactionList.class);

    ArrayList<ChemicalReaction> chemicalReactionList = new ArrayList<ChemicalReaction>();

    String[] reactiveComponentList;

    double[][] reacMatrix;

    double[][] reacGMatrix;

    double[][] tempReacMatrix;

    double[][] tempStocMatrix;

    /**
     * Components array for reference potential calculations.
     */
    private ComponentInterface[] refPotComponents;

    public void readReactions(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ChemicalReaction getReaction(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ChemicalReaction getReaction(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void removeJunkReactions(String[] names) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void removeDependentReactions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void checkReactions(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initMoleNumbers(PhaseInterface phase, ComponentInterface[] components, double[][] Amatrix, double[] chemRefPot) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getAllComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] createReactionMatrix(PhaseInterface phase, ComponentInterface[] components) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] updateReferencePotentials(PhaseInterface phase, ComponentInterface[] components) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getReactionGMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getReactionMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calcReferencePotentials() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcReacMatrix(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getReacMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getStocMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Matrix calcReacRates(PhaseInterface phase, ComponentInterface[] components) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ArrayList<ChemicalReaction> getChemicalReactionList() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setChemicalReactionList(ArrayList<ChemicalReaction> chemicalReactionList) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double reacHeat(PhaseInterface phase, String comp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
