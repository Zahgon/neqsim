package neqsim.process.fastsimulation;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import com.google.gson.GsonBuilder;

/**
 * Timing and conservation summary for a K-value proxy benchmark against rigorous process reruns.
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class KValueProcessBenchmarkResult implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Number of benchmark cases.
     */
    private final int caseCount;

    /**
     * Total rigorous rerun time in nanoseconds.
     */
    private final long rigorousTotalTimeNanos;

    /**
     * Total proxy rerun time in nanoseconds.
     */
    private final long proxyTotalTimeNanos;

    /**
     * Maximum relative terminal mass deviation between proxy and rigorous runs.
     */
    private final double maxTerminalMassDeviation;

    /**
     * Creates a benchmark result.
     *
     * @param caseCount number of benchmark cases
     * @param rigorousTotalTimeNanos total rigorous rerun time in nanoseconds
     * @param proxyTotalTimeNanos total proxy rerun time in nanoseconds
     * @param maxTerminalMassDeviation maximum relative terminal mass deviation
     */
    KValueProcessBenchmarkResult(int caseCount, long rigorousTotalTimeNanos, long proxyTotalTimeNanos, double maxTerminalMassDeviation) {
        this.caseCount = caseCount;
        this.rigorousTotalTimeNanos = rigorousTotalTimeNanos;
        this.proxyTotalTimeNanos = proxyTotalTimeNanos;
        this.maxTerminalMassDeviation = maxTerminalMassDeviation;
    }

    public int getCaseCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getRigorousTotalTimeNanos() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getProxyTotalTimeNanos() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRigorousAverageTimeNanos() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProxyAverageTimeNanos() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpeedup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxTerminalMassDeviation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
