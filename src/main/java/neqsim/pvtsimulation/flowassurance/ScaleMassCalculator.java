package neqsim.pvtsimulation.flowassurance;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Calculates the mass of mineral scale that would precipitate from a supersaturated brine.
 *
 * <p>
 * Given a supersaturated solution (SI &gt; 0), determines how much solid precipitates to reach equilibrium. Uses the
 * stoichiometry of the dissolution reaction and the difference between the ion activity product and the solubility
 * product to estimate the amount of scale formed.
 * </p>
 *
 * <p>
 * The calculation is performed by systematically removing equimolar amounts of the cation and anion until the
 * saturation index reaches zero (equilibrium). The mass of removed ions corresponds to the mass of precipitated
 * mineral.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class ScaleMassCalculator implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * The scale prediction calculator to use for SI calculations.
     */
    private final ScalePredictionCalculator calculator;

    /**
     * The water volume in litres.
     */
    private double waterVolumeLitres = 1.0;

    /**
     * Results map for each scale type.
     */
    private Map<String, ScaleMassResult> results = new LinkedHashMap<String, ScaleMassResult>();

    /**
     * Creates a ScaleMassCalculator linked to an existing ScalePredictionCalculator.
     *
     * @param calculator the configured and calculated ScalePredictionCalculator
     */
    public ScaleMassCalculator(ScalePredictionCalculator calculator) {
        this.calculator = calculator;
    }

    public void setWaterVolume(double litres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCaCO3Mass(double cCaMolL, double cCO3MolL, double si) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcBaSO4Mass(double cBaMolL, double cSO4MolL, double si) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSrSO4Mass(double cSrMolL, double cSO4MolL, double si) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCaSO4Mass(double cCaMolL, double cSO4MolL, double si) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcFeCO3Mass(double cFeMolL, double cCO3MolL, double si) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Inner class to hold scale mass results for a single mineral.
     */
    public static class ScaleMassResult implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000L;

        /**
         * Scale type name.
         */
        public final String scaleType;

        /**
         * Saturation index.
         */
        public final double saturationIndex;

        /**
         * Mass precipitated in mg per litre of water.
         */
        public final double massMgPerLitre;

        /**
         * Total mass precipitated in mg for the given water volume.
         */
        public final double totalMassMg;

        /**
         * Constructs a ScaleMassResult.
         *
         * @param scaleType name of scale mineral
         * @param si saturation index
         * @param mgPerL mass in mg/L
         * @param totalMg total mass in mg
         */
        public ScaleMassResult(String scaleType, double si, double mgPerL, double totalMg) {
            this.scaleType = scaleType;
            this.saturationIndex = si;
            this.massMgPerLitre = mgPerL;
            this.totalMassMg = totalMg;
        }
    }
}
