package neqsim.process.allocation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.GsonBuilder;
import neqsim.process.allocation.LinearAllocationSolver.ComponentDiagnostics;

/**
 * Result of a linear production-allocation run: how much of each source ends up in each custody outlet, resolved per
 * component and aggregated to product groups and mass/mole totals.
 *
 * <p>
 * Allocations are stored on a molar basis (mole/sec) and converted on demand to mass-based units. The class supports
 * per-stream, per-component and per-product-type queries, optional mass-closure renormalisation to measured (base-case)
 * custody totals, and schema-versioned JSON export.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class ProductionAllocationResult implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * JSON schema version of the allocation result.
     */
    public static final String SCHEMA_VERSION = "1.0";

    /**
     * Source names, length {@code S}.
     */
    private final String[] sourceNames;

    /**
     * Custody outlet names, length {@code C}.
     */
    private final String[] custodyNames;

    /**
     * Custody product categories, length {@code C}.
     */
    private final ProductType[] custodyTypes;

    /**
     * Master component slate, length {@code K}.
     */
    private final String[] componentNames;

    /**
     * Molar mass per component (kg/mol), length {@code K}.
     */
    private final double[] molarMass;

    /**
     * Allocated molar flow {@code [source][custody][component]} in mole/sec.
     */
    private final double[][][] allocMole;

    /**
     * Per-component solver diagnostics.
     */
    private final List<ComponentDiagnostics> diagnostics;

    /**
     * Index lookup from source name to index.
     */
    private final Map<String, Integer> sourceIndex;

    /**
     * Index lookup from custody name to index.
     */
    private final Map<String, Integer> custodyIndex;

    /**
     * Creates an allocation result.
     *
     * @param sourceNames source names; must be non-null
     * @param custodyNames custody outlet names; must be non-null
     * @param custodyTypes custody product categories; must be non-null and same length as {@code custodyNames}
     * @param componentNames master component slate; must be non-null
     * @param molarMass molar mass per component (kg/mol); must be non-null and same length as {@code componentNames}
     * @param allocMole allocated molar flow {@code [source][custody][component]} in mole/sec; must be non-null
     * @param diagnostics per-component solver diagnostics; must be non-null
     */
    public ProductionAllocationResult(String[] sourceNames, String[] custodyNames, ProductType[] custodyTypes, String[] componentNames, double[] molarMass, double[][][] allocMole, List<ComponentDiagnostics> diagnostics) {
        this.sourceNames = sourceNames.clone();
        this.custodyNames = custodyNames.clone();
        this.custodyTypes = custodyTypes.clone();
        this.componentNames = componentNames.clone();
        this.molarMass = molarMass.clone();
        this.allocMole = allocMole;
        this.diagnostics = diagnostics;
        this.sourceIndex = new LinkedHashMap<>();
        for (int j = 0; j < sourceNames.length; j++) {
            sourceIndex.put(sourceNames[j], j);
        }
        this.custodyIndex = new LinkedHashMap<>();
        for (int c = 0; c < custodyNames.length; c++) {
            custodyIndex.put(custodyNames[c], c);
        }
    }

    /**
     * Converts a molar flow (mole/sec) of a single component to the requested unit.
     *
     * @param mole molar flow in mole/sec
     * @param componentIndex component index (for molar mass)
     * @param unit target unit (see {@link #getAllocatedFlow(String, String, String)})
     * @return the converted flow
     */
    private double convert(double mole, int componentIndex, String unit) {
        switch(unit) {
            case "mole/sec":
            case "mol/sec":
                return mole;
            case "mole/hr":
            case "mol/hr":
                return mole * 3600.0;
            case "kmole/hr":
            case "kmol/hr":
                return mole * 3.6;
            case "kg/sec":
                return mole * molarMass[componentIndex];
            case "kg/hr":
                return mole * molarMass[componentIndex] * 3600.0;
            case "kg/day":
                return mole * molarMass[componentIndex] * 86400.0;
            case "tonnes/year":
                return mole * molarMass[componentIndex] * 3600.0 * 8760.0 / 1000.0;
            default:
                throw new IllegalArgumentException("Unsupported allocation unit: " + unit);
        }
    }

    public double getAllocatedFlow(String source, String custody, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAllocatedComponentFlow(String source, String custody, String component, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductAllocation(String source, ProductType productType, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSourceTotal(String source, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCustodyTotal(String custody, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductTotal(ProductType productType, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAllocationFactor(String source, String custody) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getComponentRecoveryFactor(String custody, String component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void renormalizeMassClosure(double[][] custodyComponentTargetMole) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Resolves a source name to its index, throwing if unknown.
     *
     * @param source the source name
     * @return the source index
     */
    private int requireSource(String source) {
        Integer j = sourceIndex.get(source);
        if (j == null) {
            throw new IllegalArgumentException("Unknown source: " + source);
        }
        return j;
    }

    /**
     * Resolves a custody name to its index, throwing if unknown.
     *
     * @param custody the custody outlet name
     * @return the custody index
     */
    private int requireCustody(String custody) {
        Integer c = custodyIndex.get(custody);
        if (c == null) {
            throw new IllegalArgumentException("Unknown custody outlet: " + custody);
        }
        return c;
    }

    /**
     * Resolves a component name to its index, throwing if unknown.
     *
     * @param component the component name
     * @return the component index
     */
    private int requireComponent(String component) {
        for (int k = 0; k < componentNames.length; k++) {
            if (componentNames[k].equals(component)) {
                return k;
            }
        }
        throw new IllegalArgumentException("Unknown component: " + component);
    }

    public String[] getSourceNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getCustodyNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getComponentNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ComponentDiagnostics> getDiagnostics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
