package neqsim.process.fastsimulation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.GsonBuilder;

/**
 * Result from a K-value fast process simulation.
 *
 * <p>
 * The result is component-resolved on a molar-flow basis. Convenience methods provide molar and mass totals for any
 * named source, internal outlet, wrapper stream alias or terminal product stream included in the proxy result map.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class KValueProcessResult implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * JSON schema version.
     */
    public static final String SCHEMA_VERSION = "1.0";

    /**
     * Component names used by all stream vectors.
     */
    private final String[] componentNames;

    /**
     * Component molar masses in kg/mol.
     */
    private final double[] molarMass;

    /**
     * Component flow map keyed by stream/result name.
     */
    private final Map<String, double[]> streamComponentFlows;

    /**
     * Terminal product stream keys.
     */
    private final List<String> terminalStreamNames;

    /**
     * Source stream names.
     */
    private final List<String> sourceStreamNames;

    /**
     * Number of fixed-point iterations used.
     */
    private final int iterations;

    /**
     * Final maximum relative stream-flow residual.
     */
    private final double maxResidual;

    /**
     * Wall-clock run time for the proxy in nanoseconds.
     */
    private final long runTimeNanos;

    /**
     * Creates a process result.
     *
     * @param componentNames component names; must be non-null
     * @param molarMass component molar masses in kg/mol; must match the component count
     * @param streamComponentFlows component flow map keyed by result stream name; values are mole/sec
     * @param terminalStreamNames terminal product stream keys; must be non-null
     * @param sourceStreamNames source stream names; must be non-null
     * @param iterations number of fixed-point iterations used
     * @param maxResidual final maximum relative residual
     * @param runTimeNanos wall-clock proxy runtime in nanoseconds
     */
    KValueProcessResult(String[] componentNames, double[] molarMass, Map<String, double[]> streamComponentFlows, List<String> terminalStreamNames, List<String> sourceStreamNames, int iterations, double maxResidual, long runTimeNanos) {
        this.componentNames = componentNames.clone();
        this.molarMass = molarMass.clone();
        this.streamComponentFlows = copyFlowMap(streamComponentFlows);
        this.terminalStreamNames = new ArrayList<String>(terminalStreamNames);
        this.sourceStreamNames = new ArrayList<String>(sourceStreamNames);
        this.iterations = iterations;
        this.maxResidual = maxResidual;
        this.runTimeNanos = runTimeNanos;
    }

    public String[] getComponentNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getStreamNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getTerminalStreamNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getSourceStreamNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStreamComponentFlow(String streamName, String componentName, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStreamTotalFlow(String streamName, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStreamMoleFraction(String streamName, String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTerminalTotalFlow(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getRunTimeNanos() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Finds a component index.
     *
     * @param componentName component name
     * @return component index
     * @throws IllegalArgumentException if the component is not present
     */
    private int getComponentIndex(String componentName) {
        for (int i = 0; i < componentNames.length; i++) {
            if (componentNames[i].equals(componentName)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Unknown component: " + componentName);
    }

    /**
     * Gets a stream vector or throws a useful exception.
     *
     * @param streamName stream name
     * @return component-flow vector in mole/sec
     * @throws IllegalArgumentException if the stream is not present
     */
    private double[] requireStream(String streamName) {
        double[] flow = streamComponentFlows.get(streamName);
        if (flow == null) {
            throw new IllegalArgumentException("Unknown stream: " + streamName);
        }
        return flow;
    }

    /**
     * Converts a component molar flow to the requested unit.
     *
     * @param molePerSec component molar flow in mole/sec
     * @param componentIndex component index
     * @param unit requested unit
     * @return converted flow
     */
    private double convertComponentFlow(double molePerSec, int componentIndex, String unit) {
        String normalizedUnit = unit == null ? "mole/sec" : unit.trim().toLowerCase();
        if (normalizedUnit.equals("mole/sec") || normalizedUnit.equals("mol/sec")) {
            return molePerSec;
        }
        if (normalizedUnit.equals("mole/hr") || normalizedUnit.equals("mol/hr")) {
            return molePerSec * 3600.0;
        }
        if (normalizedUnit.equals("kg/sec")) {
            return molePerSec * molarMass[componentIndex];
        }
        if (normalizedUnit.equals("kg/hr")) {
            return molePerSec * molarMass[componentIndex] * 3600.0;
        }
        throw new IllegalArgumentException("Unsupported unit: " + unit);
    }

    /**
     * Copies a stream flow map defensively.
     *
     * @param source source map
     * @return copied map
     */
    private static Map<String, double[]> copyFlowMap(Map<String, double[]> source) {
        Map<String, double[]> copy = new LinkedHashMap<String, double[]>();
        for (Map.Entry<String, double[]> entry : source.entrySet()) {
            copy.put(entry.getKey(), entry.getValue().clone());
        }
        return copy;
    }
}
