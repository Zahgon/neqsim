package neqsim.process.safety;

import java.util.List;

/**
 * Optional persistence contract for safety analysis results.
 */
public interface ProcessSafetyResultRepository {

    /**
     * Persist a safety analysis summary.
     *
     * @param summary summary to persist
     */
    void save(ProcessSafetyAnalysisSummary summary);

    default List<ProcessSafetyAnalysisSummary> findAll() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
