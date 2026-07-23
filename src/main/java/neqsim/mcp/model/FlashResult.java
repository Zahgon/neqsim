package neqsim.mcp.model;

import java.util.ArrayList;
import java.util.List;
import neqsim.process.util.monitor.FluidResponse;

/**
 * Typed result model for flash calculations.
 *
 * <p>
 * Contains the flash metadata (model, flash type, number of phases, phase names) and the full fluid response. This
 * object is the typed counterpart to the JSON returned by {@code FlashRunner.run(String)}.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class FlashResult {

    private final String model;

    private final String flashType;

    private final int numberOfPhases;

    private final List<String> phases;

    private final FluidResponse fluidResponse;

    /**
     * Creates a flash result.
     *
     * @param model the thermodynamic model name
     * @param flashType the flash type performed
     * @param numberOfPhases the number of phases found
     * @param phases the list of phase names
     * @param fluidResponse the full fluid response
     */
    public FlashResult(String model, String flashType, int numberOfPhases, List<String> phases, FluidResponse fluidResponse) {
        this.model = model;
        this.flashType = flashType;
        this.numberOfPhases = numberOfPhases;
        this.phases = phases != null ? phases : new ArrayList<String>();
        this.fluidResponse = fluidResponse;
    }

    public String getModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFlashType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfPhases() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getPhases() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FluidResponse getFluidResponse() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
