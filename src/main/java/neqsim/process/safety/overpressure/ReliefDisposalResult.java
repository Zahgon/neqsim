package neqsim.process.safety.overpressure;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import com.google.gson.GsonBuilder;

/**
 * Immutable result of a {@link ReliefDisposalNetwork} aggregation.
 *
 * <p>
 * Reports the total simultaneous relief load that the shared flare or vent header must handle (the sum of all
 * concurrent contributions per API STD 521 section 5.3), the peak single non-concurrent contribution, and the governing
 * contributor.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class ReliefDisposalResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String networkName;

    private final double totalSimultaneousKgPerS;

    private final double peakSingleKgPerS;

    private final String governingContributor;

    private final List<ReliefLoadContribution> contributions;

    private final List<String> warnings;

    /**
     * Creates an immutable relief disposal result.
     *
     * @param networkName the network name; not null
     * @param totalSimultaneousKgPerS the summed concurrent relief load [kg/s]
     * @param peakSingleKgPerS the largest single contribution [kg/s]
     * @param governingContributor the name of the largest single contributor; may be null when no contributions exist
     * @param contributions the contributions; not null
     * @param warnings any warnings raised during aggregation; not null
     */
    public ReliefDisposalResult(String networkName, double totalSimultaneousKgPerS, double peakSingleKgPerS, String governingContributor, List<ReliefLoadContribution> contributions, List<String> warnings) {
        this.networkName = networkName;
        this.totalSimultaneousKgPerS = totalSimultaneousKgPerS;
        this.peakSingleKgPerS = peakSingleKgPerS;
        this.governingContributor = governingContributor;
        this.contributions = Collections.unmodifiableList(contributions);
        this.warnings = Collections.unmodifiableList(warnings);
    }

    public String getNetworkName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalSimultaneousKgPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalSimultaneousKgPerHr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeakSingleKgPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getGoverningContributor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ReliefLoadContribution> getContributions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
