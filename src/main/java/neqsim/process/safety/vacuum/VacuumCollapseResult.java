package neqsim.process.safety.vacuum;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.GsonBuilder;
import neqsim.process.safety.vacuum.VacuumCollapseAnalyzer.CoolingPoint;
import neqsim.process.safety.vacuum.VacuumCollapseAnalyzer.VacuumVerdict;

/**
 * Result of a {@link VacuumCollapseAnalyzer} constant-volume cooling screening.
 *
 * <p>
 * Summarises the minimum internal pressure reached on cooldown, the vacuum depth relative to atmospheric pressure, the
 * margin to the vessel external-pressure (vacuum) rating, the verdict, and a screening-level make-up (pad-gas /
 * vacuum-breaker) requirement to restore a chosen set point. The full constant-volume cooling curve is retained for
 * plotting and traceability.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class VacuumCollapseResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double initialPressureBara;

    private final double initialTemperatureK;

    private final double coldEndTemperatureK;

    private final double finalPressureBara;

    private final double minimumPressureBara;

    private final double minimumPressureTemperatureK;

    private final double atmosphericPressureBara;

    private final double externalRatingBara;

    private final boolean ratingProvided;

    private final double vacuumDepthBar;

    private final double marginToRatingBar;

    private final boolean vacuumPresent;

    private final boolean withinRating;

    private final VacuumVerdict verdict;

    private final double makeupSetpointBara;

    private final double makeupGasMoles;

    private final double makeupGasMassKg;

    private final double makeupGasMolarMass;

    private final List<CoolingPoint> coolingCurve;

    private final List<String> warnings;

    /**
     * Construct a vacuum-collapse result.
     *
     * @param initialPressureBara initial blocked-in pressure in bara
     * @param initialTemperatureK initial blocked-in temperature in K
     * @param coldEndTemperatureK cold-end temperature in K
     * @param finalPressureBara internal pressure at the cold-end temperature in bara
     * @param minimumPressureBara minimum internal pressure over the cooling sweep in bara
     * @param minimumPressureTemperatureK temperature at which the minimum pressure occurs in K
     * @param atmosphericPressureBara atmospheric reference pressure in bara
     * @param externalRatingBara vessel external-pressure (vacuum) rating in bara
     * @param ratingProvided true if the external-pressure rating was explicitly supplied
     * @param vacuumDepthBar vacuum depth below atmospheric in bar (clamped at 0)
     * @param marginToRatingBar minimum internal pressure minus the external rating in bar
     * @param vacuumPresent true if a vacuum develops
     * @param withinRating true if the minimum pressure stays at or above the external rating
     * @param verdict the screening verdict
     * @param makeupSetpointBara make-up / pad-gas set point in bara
     * @param makeupGasMoles screening make-up gas requirement in mol
     * @param makeupGasMassKg screening make-up gas requirement in kg
     * @param makeupGasMolarMass make-up gas molar mass used in kg/mol
     * @param coolingCurve constant-volume cooling curve points
     * @param warnings list of warnings; never null
     */
    public VacuumCollapseResult(double initialPressureBara, double initialTemperatureK, double coldEndTemperatureK, double finalPressureBara, double minimumPressureBara, double minimumPressureTemperatureK, double atmosphericPressureBara, double externalRatingBara, boolean ratingProvided, double vacuumDepthBar, double marginToRatingBar, boolean vacuumPresent, boolean withinRating, VacuumVerdict verdict, double makeupSetpointBara, double makeupGasMoles, double makeupGasMassKg, double makeupGasMolarMass, List<CoolingPoint> coolingCurve, List<String> warnings) {
        this.initialPressureBara = initialPressureBara;
        this.initialTemperatureK = initialTemperatureK;
        this.coldEndTemperatureK = coldEndTemperatureK;
        this.finalPressureBara = finalPressureBara;
        this.minimumPressureBara = minimumPressureBara;
        this.minimumPressureTemperatureK = minimumPressureTemperatureK;
        this.atmosphericPressureBara = atmosphericPressureBara;
        this.externalRatingBara = externalRatingBara;
        this.ratingProvided = ratingProvided;
        this.vacuumDepthBar = vacuumDepthBar;
        this.marginToRatingBar = marginToRatingBar;
        this.vacuumPresent = vacuumPresent;
        this.withinRating = withinRating;
        this.verdict = verdict;
        this.makeupSetpointBara = makeupSetpointBara;
        this.makeupGasMoles = makeupGasMoles;
        this.makeupGasMassKg = makeupGasMassKg;
        this.makeupGasMolarMass = makeupGasMolarMass;
        this.coolingCurve = coolingCurve != null ? coolingCurve : new ArrayList<CoolingPoint>();
        this.warnings = warnings != null ? warnings : new ArrayList<String>();
    }

    public double getInitialPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInitialTemperatureK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getColdEndTemperatureK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFinalPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumPressureTemperatureK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAtmosphericPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExternalRatingBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRatingProvided() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVacuumDepthBar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMarginToRatingBar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isVacuumPresent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isWithinRating() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VacuumVerdict getVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMakeupSetpointBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMakeupGasMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMakeupGasMassKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMakeupGasMolarMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<CoolingPoint> getCoolingCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
