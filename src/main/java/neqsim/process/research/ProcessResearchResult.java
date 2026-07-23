package neqsim.process.research;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Result from a process research run.
 *
 * <p>
 * The result contains all generated candidates sorted by score, plus study-level messages. Failed candidates are
 * retained so users can understand why process alternatives were rejected.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class ProcessResearchResult {

    private final List<ProcessCandidate> candidates = new ArrayList<>();

    private final List<String> messages = new ArrayList<>();

    public void addCandidate(ProcessCandidate candidate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addMessage(String message) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void sortCandidates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessCandidate> getCandidates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessCandidate> getNonDominatedCandidates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getMessages() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessCandidate getBestCandidate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
