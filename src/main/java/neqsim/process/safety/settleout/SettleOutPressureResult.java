package neqsim.process.safety.settleout;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.GsonBuilder;
import neqsim.process.safety.settleout.SettleOutPressureAnalyzer.SettleOutVerdict;

/**
 * Result of a {@link SettleOutPressureAnalyzer} settle-out (gas-volume equalisation) screening.
 *
 * <p>
 * Summarises the common settle-out pressure reached after a compressor trip, the settle-out temperature and
 * compressibility used, the total inventory and volume, the margin to the protected (low-pressure) system rating, the
 * verdict, and the per-compartment inventory breakdown.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class SettleOutPressureResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double settleOutPressureBara;

    private final double settleOutTemperatureK;

    private final double settleOutZFactor;

    private final double totalMoles;

    private final double totalVolumeM3;

    private final double maxCompartmentPressureBara;

    private final double minCompartmentPressureBara;

    private final double protectedRatingBara;

    private final boolean ratingProvided;

    private final double marginToRatingBar;

    private final boolean exceedsRating;

    private final SettleOutVerdict verdict;

    private final List<CompartmentResult> compartments;

    private final List<String> warnings;

    /**
     * Construct a settle-out pressure result.
     *
     * @param settleOutPressureBara common settle-out pressure in bara
     * @param settleOutTemperatureK settle-out temperature in K
     * @param settleOutZFactor compressibility factor at the settle-out condition
     * @param totalMoles total conserved inventory in mol
     * @param totalVolumeM3 combined connected volume in m3
     * @param maxCompartmentPressureBara highest initial compartment pressure in bara
     * @param minCompartmentPressureBara lowest initial compartment pressure in bara
     * @param protectedRatingBara protected-system design / relief set pressure in bara
     * @param ratingProvided true if the protected-system rating was supplied
     * @param marginToRatingBar protected rating minus settle-out pressure in bar; NaN when no rating supplied
     * @param exceedsRating true if the settle-out pressure exceeds the protected rating
     * @param verdict the screening verdict
     * @param compartments per-compartment inventory breakdown
     * @param warnings list of warnings; never null
     */
    public SettleOutPressureResult(double settleOutPressureBara, double settleOutTemperatureK, double settleOutZFactor, double totalMoles, double totalVolumeM3, double maxCompartmentPressureBara, double minCompartmentPressureBara, double protectedRatingBara, boolean ratingProvided, double marginToRatingBar, boolean exceedsRating, SettleOutVerdict verdict, List<CompartmentResult> compartments, List<String> warnings) {
        this.settleOutPressureBara = settleOutPressureBara;
        this.settleOutTemperatureK = settleOutTemperatureK;
        this.settleOutZFactor = settleOutZFactor;
        this.totalMoles = totalMoles;
        this.totalVolumeM3 = totalVolumeM3;
        this.maxCompartmentPressureBara = maxCompartmentPressureBara;
        this.minCompartmentPressureBara = minCompartmentPressureBara;
        this.protectedRatingBara = protectedRatingBara;
        this.ratingProvided = ratingProvided;
        this.marginToRatingBar = marginToRatingBar;
        this.exceedsRating = exceedsRating;
        this.verdict = verdict;
        this.compartments = compartments != null ? compartments : new ArrayList<CompartmentResult>();
        this.warnings = warnings != null ? warnings : new ArrayList<String>();
    }

    public double getSettleOutPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSettleOutTemperatureK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSettleOutZFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalVolumeM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxCompartmentPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinCompartmentPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProtectedRatingBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRatingProvided() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMarginToRatingBar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isExceedsRating() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SettleOutVerdict getVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<CompartmentResult> getCompartments() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Inventory contribution of a single connected gas volume.
     */
    public static class CompartmentResult implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Compartment label.
         */
        public final String name;

        /**
         * Volume in m3.
         */
        public final double volumeM3;

        /**
         * Initial pressure in bara.
         */
        public final double pressureBara;

        /**
         * Initial temperature in K.
         */
        public final double temperatureK;

        /**
         * Compressibility factor at the initial state.
         */
        public final double zFactor;

        /**
         * Molar inventory in mol.
         */
        public final double moles;

        /**
         * Construct a compartment result.
         *
         * @param name compartment label
         * @param volumeM3 volume in m3
         * @param pressureBara initial pressure in bara
         * @param temperatureK initial temperature in K
         * @param zFactor compressibility factor at the initial state
         * @param moles molar inventory in mol
         */
        public CompartmentResult(String name, double volumeM3, double pressureBara, double temperatureK, double zFactor, double moles) {
            this.name = name;
            this.volumeM3 = volumeM3;
            this.pressureBara = pressureBara;
            this.temperatureK = temperatureK;
            this.zFactor = zFactor;
            this.moles = moles;
        }
    }
}
