package neqsim.thermo.characterization;

/**
 * Configuration options for fluid characterization operations.
 *
 * <p>
 * This class provides a fluent API for configuring how pseudo-component characterization is performed, including
 * options for:
 * <ul>
 * <li>Binary interaction parameter (BIP) transfer from reference fluids</li>
 * <li>Component naming conventions</li>
 * <li>Composition normalization</li>
 * <li>Validation report generation</li>
 * </ul>
 *
 * <p>
 * Example usage:
 *
 * <pre>
 * CharacterizationOptions options = CharacterizationOptions.builder().transferBinaryInteractionParameters(true)
 *     .normalizeComposition(true).namingScheme(NamingScheme.REFERENCE).build();
 *
 * SystemInterface characterized = PseudoComponentCombiner.characterizeToReference(source, reference, options);
 * </pre>
 *
 * @author ESOL
 */
public class CharacterizationOptions {

    /**
     * Naming scheme for pseudo-components in the characterized fluid.
     */
    public enum NamingScheme {

        /**
         * Use names from the reference fluid (e.g., C7_PC, C10_PC).
         */
        REFERENCE,
        /**
         * Use sequential naming (PC1, PC2, PC3, ...).
         */
        SEQUENTIAL,
        /**
         * Use carbon number based naming (C7, C10, C15, ...).
         */
        CARBON_NUMBER
    }

    private final boolean transferBinaryInteractionParameters;

    private final boolean normalizeComposition;

    private final NamingScheme namingScheme;

    private final boolean generateValidationReport;

    private final double compositionTolerance;

    private final boolean inheritReferenceProperties;

    private final boolean delumpBeforeRecharacterization;

    private final int delumpResolution;

    private final boolean sharedImaginaryBoundaries;

    private CharacterizationOptions(Builder builder) {
        this.transferBinaryInteractionParameters = builder.transferBinaryInteractionParameters;
        this.normalizeComposition = builder.normalizeComposition;
        this.namingScheme = builder.namingScheme;
        this.generateValidationReport = builder.generateValidationReport;
        this.compositionTolerance = builder.compositionTolerance;
        this.inheritReferenceProperties = builder.inheritReferenceProperties;
        this.delumpBeforeRecharacterization = builder.delumpBeforeRecharacterization;
        this.delumpResolution = builder.delumpResolution;
        this.sharedImaginaryBoundaries = builder.sharedImaginaryBoundaries;
    }

    public boolean isTransferBinaryInteractionParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isNormalizeComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NamingScheme getNamingScheme() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isGenerateValidationReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompositionTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInheritReferenceProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDelumpBeforeRecharacterization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getDelumpResolution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSharedImaginaryBoundaries() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static CharacterizationOptions defaults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static CharacterizationOptions withBipTransfer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for CharacterizationOptions.
     */
    public static class Builder {

        private boolean transferBinaryInteractionParameters = false;

        private boolean normalizeComposition = false;

        private NamingScheme namingScheme = NamingScheme.REFERENCE;

        private boolean generateValidationReport = false;

        private double compositionTolerance = 1e-10;

        private boolean inheritReferenceProperties = true;

        private boolean delumpBeforeRecharacterization = false;

        private int delumpResolution = 12;

        private boolean sharedImaginaryBoundaries = false;

        public Builder transferBinaryInteractionParameters(boolean transfer) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder normalizeComposition(boolean normalize) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder namingScheme(NamingScheme scheme) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder generateValidationReport(boolean generate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder compositionTolerance(double tolerance) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder inheritReferenceProperties(boolean inherit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder delumpBeforeRecharacterization(boolean delump) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder delumpResolution(int resolution) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder sharedImaginaryBoundaries(boolean shared) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public CharacterizationOptions build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
