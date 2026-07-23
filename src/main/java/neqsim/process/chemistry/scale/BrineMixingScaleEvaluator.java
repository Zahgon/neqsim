package neqsim.process.chemistry.scale;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Mixing-induced scale evaluation for two incompatible brines (for example seawater injection breaking through into
 * formation water).
 *
 * <p>
 * Sulphate scales (BaSO4, SrSO4, CaSO4) are the classic incompatibility problem: sulphate-rich seawater mixed with a
 * barium/strontium-rich formation water precipitates sulphate scale even though neither brine is scaling on its own.
 * The worst supersaturation frequently occurs at an intermediate mixing ratio, not at either end member.
 * </p>
 *
 * <p>
 * This evaluator linearly blends the two brine ion analyses across a set of mixing fractions (fraction of brine A in
 * the mixture), evaluates an activity-corrected {@link ElectrolyteScaleCalculator} at each blend, and reports the
 * saturation index of each mineral versus mixing fraction plus the worst-case fraction and mineral. Common-ion effects
 * are captured because the shared ions (SO4, Ba, Sr, Ca) are mixed on a mass-concentration basis before the saturation
 * calculation.
 * </p>
 *
 * <p>
 * Standards informational: NACE TM0374, Oddo-Tomson, NORSOK M-001.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 * @see ElectrolyteScaleCalculator
 */
public class BrineMixingScaleEvaluator implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Immutable ion analysis of a brine (all concentrations in mg/L).
     */
    public static class BrineComposition implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double calciumMgL;

        private final double bariumMgL;

        private final double strontiumMgL;

        private final double magnesiumMgL;

        private final double sodiumMgL;

        private final double potassiumMgL;

        private final double chlorideMgL;

        private final double sulphateMgL;

        private final double bicarbonateMgL;

        /**
         * Creates a brine composition from ion concentrations in mg/L.
         *
         * @param calciumMgL calcium concentration [mg/L]
         * @param bariumMgL barium concentration [mg/L]
         * @param strontiumMgL strontium concentration [mg/L]
         * @param magnesiumMgL magnesium concentration [mg/L]
         * @param sodiumMgL sodium concentration [mg/L]
         * @param potassiumMgL potassium concentration [mg/L]
         * @param chlorideMgL chloride concentration [mg/L]
         * @param sulphateMgL sulphate concentration [mg/L]
         * @param bicarbonateMgL bicarbonate concentration [mg/L]
         */
        public BrineComposition(double calciumMgL, double bariumMgL, double strontiumMgL, double magnesiumMgL, double sodiumMgL, double potassiumMgL, double chlorideMgL, double sulphateMgL, double bicarbonateMgL) {
            this.calciumMgL = calciumMgL;
            this.bariumMgL = bariumMgL;
            this.strontiumMgL = strontiumMgL;
            this.magnesiumMgL = magnesiumMgL;
            this.sodiumMgL = sodiumMgL;
            this.potassiumMgL = potassiumMgL;
            this.chlorideMgL = chlorideMgL;
            this.sulphateMgL = sulphateMgL;
            this.bicarbonateMgL = bicarbonateMgL;
        }
    }

    /**
     * Result of the mineral saturation at one mixing fraction.
     */
    public static class MixPoint implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double fractionA;

        private final double caco3SI;

        private final double baso4SI;

        private final double caso4SI;

        private final double srso4SI;

        /**
         * Creates a mixing-fraction result point.
         *
         * @param fractionA fraction of brine A in the mixture (0 to 1)
         * @param caco3SI CaCO3 saturation index
         * @param baso4SI BaSO4 saturation index
         * @param caso4SI CaSO4 saturation index
         * @param srso4SI SrSO4 saturation index
         */
        public MixPoint(double fractionA, double caco3SI, double baso4SI, double caso4SI, double srso4SI) {
            this.fractionA = fractionA;
            this.caco3SI = caco3SI;
            this.baso4SI = baso4SI;
            this.caso4SI = caso4SI;
            this.srso4SI = srso4SI;
        }

        public double getFractionA() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCaCO3SI() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBaSO4SI() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCaSO4SI() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSrSO4SI() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private final BrineComposition brineA;

    private final BrineComposition brineB;

    private double temperatureC = 25.0;

    private double pressureBara = 1.0;

    private double pH = 6.5;

    private int steps = 11;

    private final List<MixPoint> points = new ArrayList<MixPoint>();

    private double worstFractionA = Double.NaN;

    private String worstMineral = "NONE";

    private double worstSI = Double.NEGATIVE_INFINITY;

    private boolean evaluated = false;

    /**
     * Constructs an evaluator for two brines.
     *
     * @param brineA the first brine end member (for example formation water); must not be null
     * @param brineB the second brine end member (for example injection seawater); must not be null
     */
    public BrineMixingScaleEvaluator(BrineComposition brineA, BrineComposition brineB) {
        if (brineA == null || brineB == null) {
            throw new IllegalArgumentException("both brine compositions must be non-null");
        }
        this.brineA = brineA;
        this.brineB = brineB;
    }

    public BrineMixingScaleEvaluator setConditions(double temperatureC, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BrineMixingScaleEvaluator setPH(double pH) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BrineMixingScaleEvaluator setSteps(int steps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BrineMixingScaleEvaluator evaluate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Blends two concentrations by mixing fractions.
     *
     * @param a concentration in brine A
     * @param b concentration in brine B
     * @param fA fraction of brine A
     * @param fB fraction of brine B
     * @return the blended concentration
     */
    private double blend(double a, double b, double fA, double fB) {
        return a * fA + b * fB;
    }

    /**
     * Updates the worst-case record if the supplied saturation index is the highest seen so far.
     *
     * @param fractionA the mixing fraction of brine A at this point
     * @param mineral the mineral name
     * @param si the saturation index
     */
    private void updateWorst(double fractionA, String mineral, double si) {
        if (si > worstSI) {
            worstSI = si;
            worstMineral = mineral;
            worstFractionA = fractionA;
        }
    }

    public List<MixPoint> getPoints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWorstFractionA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getWorstMineral() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWorstSI() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Ensures {@link #evaluate()} has been called before returning a result.
     */
    private void ensureEvaluated() {
        if (!evaluated) {
            evaluate();
        }
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
