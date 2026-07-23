package neqsim.process.safety.overpressure;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.google.gson.GsonBuilder;
import neqsim.process.util.fire.ReliefValveSizing;

/**
 * Result of an {@link OverpressureProtectionStudy} evaluation for one protected item.
 *
 * <p>
 * The result records the governing relief scenario (largest credible relief rate), the full set of documented
 * scenarios, the pressure relief device sizing for the governing case, whether the selected standard orifice has
 * adequate capacity, and the accumulated-pressure acceptance check.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class OverpressureStudyResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final ProtectedItem item;

    private final ReliefScenario governingScenario;

    private final List<ReliefScenario> scenarios;

    private final double requiredAreaM2;

    private final double requiredAreaIn2;

    private final String recommendedOrifice;

    private final double selectedAreaIn2;

    private final double selectedOrificeCapacityKgPerS;

    private final boolean capacityAdequate;

    private final AcceptanceResult acceptance;

    private final List<String> warnings;

    private final transient ReliefValveSizing.PSVSizingResult sizingResult;

    /**
     * Creates an immutable overpressure study result.
     *
     * @param item the protected item; not null
     * @param governingScenario the governing relief scenario; may be null when no credible scenario exists
     * @param scenarios the full list of documented scenarios; not null
     * @param requiredAreaM2 the required relief orifice area in m^2, or NaN when not sized
     * @param requiredAreaIn2 the required relief orifice area in in^2, or NaN when not sized
     * @param recommendedOrifice the recommended standard orifice letter, or null when not sized
     * @param selectedAreaIn2 the selected standard orifice area in in^2, or NaN when not sized
     * @param selectedOrificeCapacityKgPerS the selected orifice mass-flow capacity in kg/s, or NaN
     * @param capacityAdequate true if the selected orifice capacity meets the governing relief rate
     * @param acceptance the accumulated-pressure acceptance result; may be null when not checked
     * @param warnings the list of warnings raised during evaluation; not null
     * @param sizingResult the full PSV sizing result (transient), or null when not sized
     */
    public OverpressureStudyResult(ProtectedItem item, ReliefScenario governingScenario, List<ReliefScenario> scenarios, double requiredAreaM2, double requiredAreaIn2, String recommendedOrifice, double selectedAreaIn2, double selectedOrificeCapacityKgPerS, boolean capacityAdequate, AcceptanceResult acceptance, List<String> warnings, ReliefValveSizing.PSVSizingResult sizingResult) {
        this.item = item;
        this.governingScenario = governingScenario;
        this.scenarios = Collections.unmodifiableList(new ArrayList<ReliefScenario>(scenarios));
        this.requiredAreaM2 = requiredAreaM2;
        this.requiredAreaIn2 = requiredAreaIn2;
        this.recommendedOrifice = recommendedOrifice;
        this.selectedAreaIn2 = selectedAreaIn2;
        this.selectedOrificeCapacityKgPerS = selectedOrificeCapacityKgPerS;
        this.capacityAdequate = capacityAdequate;
        this.acceptance = acceptance;
        this.warnings = Collections.unmodifiableList(new ArrayList<String>(warnings));
        this.sizingResult = sizingResult;
    }

    public ProtectedItem getItem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefScenario getGoverningScenario() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ReliefScenario> getScenarios() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRequiredAreaM2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRequiredAreaIn2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRecommendedOrifice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSelectedAreaIn2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSelectedOrificeCapacityKgPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCapacityAdequate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AcceptanceResult getAcceptance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefValveSizing.PSVSizingResult getSizingResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
