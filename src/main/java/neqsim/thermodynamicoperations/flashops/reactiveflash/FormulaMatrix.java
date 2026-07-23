package neqsim.thermodynamicoperations.flashops.reactiveflash;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Formula matrix (A) for the modified RAND method.
 *
 * <p>
 * Maps chemical components to their elemental composition. For NC components and NE elements, the matrix A has
 * dimensions (NE x NC), where A[k][i] is the number of atoms of element k in component i.
 * </p>
 *
 * <p>
 * The element balance constraint for simultaneous chemical and phase equilibrium is: A * n_total = b where n_total[i] =
 * sum over all phases j of n[i][j], and b[k] = sum_i A[k][i] * z[i] * F (total element amounts from the feed).
 * </p>
 *
 * <p>
 * References:
 * <ul>
 * <li>White, Johnson, Dantzig (1958) J. Chem. Phys. 28, 751-755</li>
 * <li>Smith, Missen (1982) Chemical Reaction Equilibrium Analysis, Wiley</li>
 * <li>Tsanas, Stenby, Yan (2017) Ind. Eng. Chem. Res. 56, 11983-11995</li>
 * </ul>
 *
 * @author copilot
 * @version 1.0
 */
public class FormulaMatrix implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Element names in order (rows of A).
     */
    private String[] elementNames;

    /**
     * Component names in order (columns of A).
     */
    private String[] componentNames;

    /**
     * The formula matrix A[NE][NC]. A[k][i] = count of element k in component i.
     */
    private double[][] A;

    /**
     * Number of elements (rows), including charge balance row if ionic species present.
     */
    private int numElements;

    /**
     * Number of components (columns).
     */
    private int numComponents;

    /**
     * Whether the system contains ionic species (at least one component with nonzero charge).
     */
    private boolean hasIonicSpecies;

    /**
     * Ionic charges for each component (0 for non-ionic).
     */
    private double[] ionicCharges;

    /**
     * Construct formula matrix from a NeqSim system.
     *
     * <p>
     * Extracts elemental composition from each component's Element data (stored in the NeqSim database). Components
     * without element data (e.g. pseudo-components) are assigned a unique pseudo-element so that their conservation is
     * still enforced.
     * </p>
     *
     * @param system the thermodynamic system
     */
    public FormulaMatrix(SystemInterface system) {
        PhaseInterface phase = system.getPhase(0);
        numComponents = phase.getNumberOfComponents();
        componentNames = new String[numComponents];
        // Collect all unique element names from all components
        Set<String> elementSet = new LinkedHashSet<String>();
        List<Map<String, Double>> componentElements = new ArrayList<Map<String, Double>>();
        // Detect ionic species and collect charges
        ionicCharges = new double[numComponents];
        hasIonicSpecies = false;
        for (int i = 0; i < numComponents; i++) {
            ComponentInterface comp = phase.getComponent(i);
            componentNames[i] = comp.getComponentName();
            ionicCharges[i] = comp.getIonicCharge();
            if (ionicCharges[i] != 0.0) {
                hasIonicSpecies = true;
            }
            Map<String, Double> elemMap = new LinkedHashMap<String, Double>();
            neqsim.thermo.atomelement.Element elems = comp.getElements();
            if (elems != null && elems.getElementNames() != null && elems.getElementNames().length > 0) {
                String[] names = elems.getElementNames();
                double[] coefs = elems.getElementCoefs();
                for (int k = 0; k < names.length; k++) {
                    elementSet.add(names[k]);
                    elemMap.put(names[k], coefs[k]);
                }
            } else {
                // No element data: assign a unique pseudo-element for mass conservation
                String pseudoElem = "Pseudo_" + componentNames[i];
                elementSet.add(pseudoElem);
                elemMap.put(pseudoElem, 1.0);
            }
            componentElements.add(elemMap);
        }
        // Build element name array; add "Charge" as final element if ionic species present
        List<String> elemList = new ArrayList<String>(elementSet);
        if (hasIonicSpecies) {
            elemList.add("Charge");
        }
        elementNames = elemList.toArray(new String[0]);
        numElements = elementNames.length;
        // Build A matrix
        A = new double[numElements][numComponents];
        // number of actual elements (before charge row)
        int baseElements = elementSet.size();
        for (int i = 0; i < numComponents; i++) {
            Map<String, Double> elemMap = componentElements.get(i);
            for (int k = 0; k < baseElements; k++) {
                Double coef = elemMap.get(elementNames[k]);
                if (coef != null) {
                    A[k][i] = coef;
                }
            }
        }
        // Add charge balance row: A[chargeRow][i] = ionicCharge of component i
        // This enforces electroneutrality: sum_i (n_i * z_i) = 0
        if (hasIonicSpecies) {
            int chargeRow = numElements - 1;
            for (int i = 0; i < numComponents; i++) {
                A[chargeRow][i] = ionicCharges[i];
            }
        }
    }

    /**
     * Construct formula matrix from explicit data.
     *
     * @param elementNames array of element names
     * @param componentNames array of component names
     * @param A the formula matrix A[NE][NC]
     */
    public FormulaMatrix(String[] elementNames, String[] componentNames, double[][] A) {
        this.elementNames = elementNames.clone();
        this.componentNames = componentNames.clone();
        this.numElements = elementNames.length;
        this.numComponents = componentNames.length;
        this.A = new double[numElements][numComponents];
        for (int k = 0; k < numElements; k++) {
            for (int i = 0; i < numComponents; i++) {
                this.A[k][i] = A[k][i];
            }
        }
        // Detect if charge row is present (named "Charge")
        this.hasIonicSpecies = false;
        this.ionicCharges = new double[numComponents];
        for (int k = 0; k < numElements; k++) {
            if ("Charge".equals(elementNames[k])) {
                this.hasIonicSpecies = true;
                for (int i = 0; i < numComponents; i++) {
                    this.ionicCharges[i] = A[k][i];
                }
                break;
            }
        }
    }

    public double[] computeElementVector(double[] z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double get(int element, int component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getElementNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getComponentNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfElements() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getRank() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfIndependentReactions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasIonicSpecies() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getIonicCharges() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIon(int componentIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
