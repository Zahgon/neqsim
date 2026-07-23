package neqsim.process.fielddevelopment.tieback.capacity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aggregated result from a host tie-in capacity and holdback study.
 *
 * @author ESOL
 * @version 1.0
 */
public final class TieInCapacityResult implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Host name.
     */
    private final String hostName;

    /**
     * Allocation policy used.
     */
    private final CapacityAllocationPolicy allocationPolicy;

    /**
     * Holdback policy used.
     */
    private final HoldbackPolicy holdbackPolicy;

    /**
     * Period-by-period results.
     */
    private final List<TieInPeriodResult> periodResults;

    /**
     * Debottleneck decisions.
     */
    private final List<DebottleneckDecision> debottleneckDecisions;

    /**
     * Text summary.
     */
    private final String summary;

    /**
     * Creates an aggregated capacity result.
     *
     * @param hostName host facility name
     * @param allocationPolicy allocation policy used
     * @param holdbackPolicy holdback policy used
     * @param periodResults period-by-period results
     * @param debottleneckDecisions debottleneck decisions
     * @param summary summary text
     */
    public TieInCapacityResult(String hostName, CapacityAllocationPolicy allocationPolicy, HoldbackPolicy holdbackPolicy, List<TieInPeriodResult> periodResults, List<DebottleneckDecision> debottleneckDecisions, String summary) {
        this.hostName = hostName;
        this.allocationPolicy = allocationPolicy;
        this.holdbackPolicy = holdbackPolicy;
        this.periodResults = new ArrayList<TieInPeriodResult>(periodResults);
        this.debottleneckDecisions = new ArrayList<DebottleneckDecision>(debottleneckDecisions);
        Collections.sort(this.debottleneckDecisions);
        this.summary = summary;
    }

    public String getHostName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityAllocationPolicy getAllocationPolicy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HoldbackPolicy getHoldbackPolicy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<TieInPeriodResult> getPeriodResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<DebottleneckDecision> getDebottleneckDecisions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasHoldback() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalAcceptedGasMSm3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalHeldBackGasMSm3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalAcceptedOilBbl() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalHeldBackOilBbl() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalHeldBackWaterM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalHeldBackLiquidM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalDeferredValueMusd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalDeferredValueNpvMusd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPrimaryBottleneck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toMarkdownTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toCsv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
