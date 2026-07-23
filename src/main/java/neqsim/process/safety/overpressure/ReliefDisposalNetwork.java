package neqsim.process.safety.overpressure;

import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Aggregates the governing relief loads of several protected items that discharge into a shared disposal system (flare
 * or vent header), so that the total simultaneous load can be established for header and flare-tip sizing.
 *
 * <p>
 * Per API STD 521 section 5.3 and TR3001 section 4.9, the relief loads that can occur at the same time (for example all
 * vessels exposed to a single fire zone) are summed to give the network design load. Loads flagged as non-simultaneous
 * contribute only to the peak-single comparison. A typical workflow runs an {@link OverpressureProtectionStudy} per
 * protected item and feeds each {@link OverpressureStudyResult} into this network.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class ReliefDisposalNetwork {

    private static final Logger logger = LogManager.getLogger(ReliefDisposalNetwork.class);

    private final String name;

    private final List<ReliefLoadContribution> contributions = new ArrayList<ReliefLoadContribution>();

    private final List<String> warnings = new ArrayList<String>();

    /**
     * Creates a relief disposal network.
     *
     * @param name the network name; not null
     */
    public ReliefDisposalNetwork(String name) {
        this.name = name;
    }

    public ReliefDisposalNetwork addRelief(OverpressureStudyResult result) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefDisposalNetwork addRelief(OverpressureStudyResult result, boolean simultaneous) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefDisposalNetwork addContribution(ReliefLoadContribution contribution) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefDisposalResult calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
