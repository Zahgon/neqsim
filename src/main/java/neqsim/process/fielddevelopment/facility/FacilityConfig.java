package neqsim.process.fielddevelopment.facility;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import neqsim.process.fielddevelopment.concept.FieldConcept;

/**
 * Immutable configuration for a complete facility.
 *
 * <p>
 * Created by {@link FacilityBuilder}, this class holds all the block configurations and parameters needed to
 * instantiate a facility.
 *
 * @author ESOL
 * @version 1.0
 */
public final class FacilityConfig implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final String name;

    private final FieldConcept concept;

    private final List<BlockConfig> blocks;

    private final List<String> redundancyRequirements;

    private final double designMargin;

    FacilityConfig(String name, FieldConcept concept, List<BlockConfig> blocks, List<String> redundancyRequirements, double designMargin) {
        this.name = name;
        this.concept = concept;
        this.blocks = Collections.unmodifiableList(new ArrayList<>(blocks));
        this.redundancyRequirements = Collections.unmodifiableList(new ArrayList<>(redundancyRequirements));
        this.designMargin = designMargin;
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FieldConcept getConcept() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<BlockConfig> getBlocks() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<BlockConfig> getBlocksOfType(BlockType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasBlock(BlockType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getRedundancyRequirements() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getBlockCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasCompression() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasCo2Removal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasDehydration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTotalCompressionStages() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isComplex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
