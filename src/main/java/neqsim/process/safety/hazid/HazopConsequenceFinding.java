package neqsim.process.safety.hazid;

import java.io.Serializable;
import com.google.gson.GsonBuilder;
import neqsim.process.safety.hazid.HAZOPTemplate.GuideWord;
import neqsim.process.safety.hazid.HAZOPTemplate.Parameter;

/**
 * A single quantified HAZOP consequence finding produced by
 * {@link HazopConsequenceAutoPopulator#quantify(neqsim.process.processmodel.ProcessSystem, HazopQuantificationLimits)}.
 *
 * <p>
 * Where the static catalogue in {@link HazopConsequenceAutoPopulator} only states <em>which</em> NeqSim calculator
 * applies to a guide-word/parameter deviation, a finding carries the <em>computed number</em> from running that
 * calculation against the live flowsheet state, the design limit it was compared against, and a deterministic
 * {@link Verdict}. This is the part of the HAZOP that an annotation- or rule-based P&amp;ID checker cannot produce on
 * its own — the consequence value comes from the thermodynamic engine (for example, a compressor discharge temperature
 * from polytropic compression plus a flash, or a valve outlet temperature from an isenthalpic Joule-Thomson flash).
 * </p>
 *
 * <p>
 * Findings are immutable. They are intended as screening evidence for a HAZOP facilitator and a competent review team,
 * not as a finished HAZOP record.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class HazopConsequenceFinding implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Deterministic verdict for a quantified deviation.
     */
    public enum Verdict {

        /**
         * The computed consequence stays within the supplied design limit.
         */
        PASS,
        /**
         * The computed consequence breaches the supplied design limit.
         */
        EXCEEDS,
        /**
         * The consequence could not be quantified from the available flowsheet state.
         */
        NOT_EVALUATED
    }

    private final String nodeId;

    private final String unitName;

    private final GuideWord guideWord;

    private final Parameter parameter;

    private final double computedValue;

    private final double designLimit;

    private final String valueUnit;

    private final Verdict verdict;

    private final String calculator;

    private final String standardReference;

    private final String message;

    private final String limitBasis;

    /**
     * Construct a quantified HAZOP consequence finding without an explicit limit basis. The limit basis defaults to
     * {@code "not specified"}; prefer the
     * {@linkplain #HazopConsequenceFinding(String, String, GuideWord, Parameter, double, double, String, Verdict, String, String, String, String)
     * twelve-argument constructor} so the verdict carries an auditable explanation of which policy threshold was applied.
     *
     * @param nodeId the HAZOP node identifier, in the same format as {@link HAZOPTemplate#fromProcessSystem}
     * @param unitName the name of the unit operation the finding relates to
     * @param guideWord the HAZOP guide-word of the deviation
     * @param parameter the HAZOP parameter of the deviation
     * @param computedValue the consequence value computed from the flowsheet state; NaN when not evaluated
     * @param designLimit the design limit the consequence was compared against; NaN when not evaluated
     * @param valueUnit the unit of both the computed value and the design limit, for example "C"
     * @param verdict the deterministic verdict
     * @param calculator a short description of the NeqSim calculation that produced the value
     * @param standardReference the governing standard reference, for example "API 617 / API 521"
     * @param message a human-readable explanation of the finding
     */
    public HazopConsequenceFinding(String nodeId, String unitName, GuideWord guideWord, Parameter parameter, double computedValue, double designLimit, String valueUnit, Verdict verdict, String calculator, String standardReference, String message) {
        this(nodeId, unitName, guideWord, parameter, computedValue, designLimit, valueUnit, verdict, calculator, standardReference, message, "not specified");
    }

    /**
     * Construct a quantified HAZOP consequence finding with an explicit limit basis.
     *
     * @param nodeId the HAZOP node identifier, in the same format as {@link HAZOPTemplate#fromProcessSystem}
     * @param unitName the name of the unit operation the finding relates to
     * @param guideWord the HAZOP guide-word of the deviation
     * @param parameter the HAZOP parameter of the deviation
     * @param computedValue the consequence value computed from the flowsheet state; NaN when not evaluated
     * @param designLimit the design limit the consequence was compared against; NaN when not evaluated
     * @param valueUnit the unit of both the computed value and the design limit, for example "C"
     * @param verdict the deterministic verdict
     * @param calculator a short description of the NeqSim calculation that produced the value
     * @param standardReference the governing standard reference, for example "API 617 / API 521"
     * @param message a human-readable explanation of the finding
     * @param limitBasis an auditable explanation of where the design limit came from (default value, per-unit override,
     * equipment data sheet, governing standard), so the green/red verdict is traceable
     */
    public HazopConsequenceFinding(String nodeId, String unitName, GuideWord guideWord, Parameter parameter, double computedValue, double designLimit, String valueUnit, Verdict verdict, String calculator, String standardReference, String message, String limitBasis) {
        this.nodeId = nodeId;
        this.unitName = unitName;
        this.guideWord = guideWord;
        this.parameter = parameter;
        this.computedValue = computedValue;
        this.designLimit = designLimit;
        this.valueUnit = valueUnit;
        this.verdict = verdict;
        this.calculator = calculator;
        this.standardReference = standardReference;
        this.message = message;
        this.limitBasis = limitBasis;
    }

    public String getNodeId() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnitName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public GuideWord getGuideWord() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Parameter getParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getComputedValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getValueUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Verdict getVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean exceedsLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCalculator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getStandardReference() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getLimitBasis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
