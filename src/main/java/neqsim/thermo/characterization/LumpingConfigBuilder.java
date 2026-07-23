package neqsim.thermo.characterization;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Builder class for configuring lumping models with a fluent API.
 *
 * <p>
 * This builder provides a clear and intuitive way to configure lumping settings, avoiding the confusion between
 * {@code setNumberOfLumpedComponents} and {@code setNumberOfPseudoComponents}.
 * </p>
 *
 * <p>
 * Example usage:
 * </p>
 *
 * <pre>
 * // For PVTlumpingModel: keep C6-C9 separate, lump C10+ into 5 groups
 * fluid.getCharacterization().configureLumping().model("PVTlumpingModel").plusFractionGroups(5).build();
 *
 * // For standard model: create exactly 6 total pseudo-components from C6+
 * fluid.getCharacterization().configureLumping().model("standard").totalPseudoComponents(6).build();
 *
 * // No lumping: keep all individual SCN components
 * fluid.getCharacterization().configureLumping().noLumping().build();
 * </pre>
 *
 * @author ESOL
 * @version 1.0
 */
public class LumpingConfigBuilder {

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(LumpingConfigBuilder.class);

    private final Characterise characterise;

    private String modelName = "PVTlumpingModel";

    private int plusFractionGroups = -1;

    private int totalPseudoComponents = -1;

    /**
     * Constructor for LumpingConfigBuilder.
     *
     * @param characterise the Characterise instance to configure
     */
    public LumpingConfigBuilder(Characterise characterise) {
        this.characterise = characterise;
    }

    public LumpingConfigBuilder model(String modelName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LumpingConfigBuilder noLumping() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LumpingConfigBuilder plusFractionGroups(int n) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LumpingConfigBuilder totalPseudoComponents(int n) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LumpingConfigBuilder customBoundaries(int... boundaries) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Custom carbon number boundaries.
     */
    private int[] customBoundaries = null;

    public Characterise build() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
