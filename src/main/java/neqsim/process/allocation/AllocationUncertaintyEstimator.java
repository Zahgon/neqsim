package neqsim.process.allocation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.ejml.simple.SimpleMatrix;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.stream.StreamInterface;

/**
 * Closed-form first-order uncertainty propagation for the linear recovery-factor allocation network.
 *
 * <p>
 * Because the per-source allocation {@code v_k = (I - A_k)^-1 b_k} is linear in the metered source injections,
 * metering-noise covariance propagates analytically:
 * </p>
 *
 * <p>
 * {@code Sigma_v_k = J_k * Sigma_b_k * J_k^T} with {@code J_k = (I - A_k)^-1}.
 * </p>
 *
 * <p>
 * This class implements the common case of <b>independent per-source metering</b>, i.e. a diagonal input covariance
 * {@code Sigma_b_k}. For each component {@code k}, source {@code s} entering at node {@code e_s} with
 * measured-injection standard deviation {@code sigma_{s,k}}, and custody outlet {@code j} produced by node {@code w}
 * with frozen split factor {@code f_w(j,k)}, the variance of the allocated component flow is
 * </p>
 *
 * <p>
 * {@code Var(alloc(s, j, k)) = f_w(j, k)^2 * (J_k[w, e_s])^2 * sigma_{s,k}^2}.
 * </p>
 *
 * <p>
 * Per-source per-outlet variances on the totalised molar and mass flows follow by summing independent component
 * contributions. Standard deviations and one-sigma molar/mass intervals are exposed by {@link UncertaintyResult}.
 * </p>
 *
 * <p>
 * Algorithmic cost is the same {@code O(K N^3) + O(K N^2 S)} as the deterministic solve in
 * {@link LinearAllocationSolver}: one LU per component, one back-substitution per source. No flash or equation-of-state
 * evaluation is performed.
 * </p>
 *
 * <p>
 * Correlated metering, frozen-split-factor uncertainty, and sensitivity-corrected drift terms are left for future work;
 * see the accompanying paper for the derivation.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class AllocationUncertaintyEstimator implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger instance.
     */
    private static final Logger logger = LogManager.getLogger(AllocationUncertaintyEstimator.class);

    /**
     * Magnitude below which a tiny negative variance from round-off is clipped to zero.
     */
    private double negativeClipTolerance = 1.0e-12;

    /**
     * Result of an uncertainty-propagation run: per-source, per-custody, per-component variances of the allocated
     * component flow plus aggregated totals.
     */
    public static class UncertaintyResult implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000L;

        /**
         * Schema version identifier for {@link #toJson()}.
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
         * Custody product types, length {@code C}.
         */
        private final ProductType[] custodyTypes;

        /**
         * Component names, length {@code K}.
         */
        private final String[] componentNames;

        /**
         * Component molar masses (kg/kmol), length {@code K}.
         */
        private final double[] molarMass;

        /**
         * Per-source per-custody per-component allocated-flow variance (mole/sec)^2.
         */
        private final double[][][] allocMoleVariance;

        /**
         * Source name to index lookup.
         */
        private final Map<String, Integer> sourceIndex;

        /**
         * Custody name to index lookup.
         */
        private final Map<String, Integer> custodyIndex;

        /**
         * Creates an uncertainty result.
         *
         * @param sourceNames source names; must be non-null and length {@code S}
         * @param custodyNames custody outlet names; must be non-null and length {@code C}
         * @param custodyTypes product types of each custody outlet; must be non-null and length {@code C}
         * @param componentNames component names; must be non-null and length {@code K}
         * @param molarMass component molar masses in kg/kmol; must be non-null and length {@code K}
         * @param allocMoleVariance per-source per-custody per-component allocated-flow variance in (mole/sec)^2; must be
         * non-null and shape {@code [S][C][K]}
         */
        public UncertaintyResult(String[] sourceNames, String[] custodyNames, ProductType[] custodyTypes, String[] componentNames, double[] molarMass, double[][][] allocMoleVariance) {
            this.sourceNames = sourceNames.clone();
            this.custodyNames = custodyNames.clone();
            this.custodyTypes = custodyTypes.clone();
            this.componentNames = componentNames.clone();
            this.molarMass = molarMass.clone();
            this.allocMoleVariance = allocMoleVariance;
            this.sourceIndex = new LinkedHashMap<>();
            for (int i = 0; i < sourceNames.length; i++) {
                sourceIndex.put(sourceNames[i], i);
            }
            this.custodyIndex = new LinkedHashMap<>();
            for (int i = 0; i < custodyNames.length; i++) {
                custodyIndex.put(custodyNames[i], i);
            }
        }

        public double getAllocatedFlowVariance(String source, String custody) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getAllocatedFlowStdDevMoles(String source, String custody) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getAllocatedFlowStdDevKgPerHr(String source, String custody) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getAllocatedComponentFlowStdDevMoles(String source, String custody, String component) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getProductAllocationStdDev(String source, ProductType productType, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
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

        public String toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Looks up the index of a name in a map and throws if missing.
         *
         * @param map the index map; must be non-null
         * @param name the name to find; must be non-null
         * @param label a label for the error message; must be non-null
         * @return the zero-based index
         */
        private static int lookup(Map<String, Integer> map, String name, String label) {
            Integer i = map.get(name);
            if (i == null) {
                throw new IllegalArgumentException("Unknown " + label + ": " + name);
            }
            return i;
        }

        /**
         * Finds the master-slate index of a component.
         *
         * @param component the component name; must be non-null
         * @return the zero-based component index
         */
        private int componentIndexOf(String component) {
            for (int k = 0; k < componentNames.length; k++) {
                if (componentNames[k].equals(component)) {
                    return k;
                }
            }
            throw new IllegalArgumentException("Unknown component: " + component);
        }

        /**
         * Returns the per-component weight to convert mole/sec into the requested unit.
         *
         * @param componentIndex zero-based component index
         * @param unit either {@code "mole/sec"} or {@code "kg/hr"}
         * @return the multiplicative weight
         */
        private double unitWeight(int componentIndex, String unit) {
            if ("mole/sec".equals(unit)) {
                return 1.0;
            }
            if ("kg/hr".equals(unit)) {
                return molarMass[componentIndex] * 3.6;
            }
            throw new IllegalArgumentException("Unsupported unit: " + unit + " (use mole/sec or kg/hr)");
        }
    }

    public UncertaintyResult propagate(SourceAllocator allocator, double[][] injectionVariance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UncertaintyResult propagate(AllocationNetwork network, int[] sourceEntryUnits, List<CustodyOutlet> custodyOutlets, String[] sourceNames, String[] custodyNames, ProductType[] custodyTypes, String[] componentNames, double[] molarMass, double[][] injectionVariance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNegativeClipTolerance(double negativeClipTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Collects the configured (or auto-detected) sources from an allocator. Mirrors the same fallback rule used by
     * {@link SourceAllocator#allocate()}: if no sources are registered, auto-detect them from external feed streams.
     *
     * @param allocator the allocator; must be non-null with a base case set
     * @return the source list in result order
     */
    private static List<AllocationSource> collectSources(SourceAllocator allocator) {
        if (!allocator.getSources().isEmpty()) {
            return new ArrayList<>(allocator.getSources());
        }
        List<AllocationSource> list = new ArrayList<>();
        List<StreamInterface> external = allocator.getNetwork().findSourceStreams();
        int i = 1;
        for (StreamInterface feed : external) {
            String name = feed.getName();
            if (name == null || name.trim().isEmpty()) {
                name = "Source-" + i;
            }
            list.add(new AllocationSource(name, feed));
            i++;
        }
        return list;
    }

    /**
     * Collects the configured (or auto-detected) custody outlets from an allocator. Mirrors the same fallback rule used
     * by {@link SourceAllocator#allocate()}: if no outlets are registered, auto-detect them from terminal product
     * streams.
     *
     * @param allocator the allocator; must be non-null with a base case set
     * @return the custody outlet list in result order
     */
    private static List<CustodyOutlet> collectCustody(SourceAllocator allocator) {
        if (!allocator.getCustodyOutlets().isEmpty()) {
            return new ArrayList<>(allocator.getCustodyOutlets());
        }
        List<CustodyOutlet> list = new ArrayList<>();
        List<StreamInterface> terminal = allocator.getNetwork().findCustodyStreams();
        int i = 1;
        for (StreamInterface product : terminal) {
            String name = product.getName();
            if (name == null || name.trim().isEmpty()) {
                name = "Custody-" + i;
            }
            list.add(new CustodyOutlet(name, product, SourceAllocator.inferProductType(product)));
            i++;
        }
        return list;
    }

    /**
     * Converts a primitive matrix to an EJML {@link SimpleMatrix}.
     *
     * @param a the matrix; must be non-null and rectangular
     * @return the equivalent {@code SimpleMatrix}
     */
    private static SimpleMatrix toSimple(double[][] a) {
        int rows = a.length;
        int cols = rows == 0 ? 0 : a[0].length;
        SimpleMatrix m = new SimpleMatrix(rows, cols);
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                m.set(i, j, a[i][j]);
            }
        }
        return m;
    }

    /**
     * Checks whether all entries of a matrix are finite.
     *
     * @param m the matrix; must be non-null
     * @return {@code true} if every entry is finite
     */
    private static boolean isFinite(SimpleMatrix m) {
        for (int i = 0; i < m.numRows(); i++) {
            for (int j = 0; j < m.numCols(); j++) {
                if (!Double.isFinite(m.get(i, j))) {
                    return false;
                }
            }
        }
        return true;
    }
}
