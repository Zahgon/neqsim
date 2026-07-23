package neqsim.process.safety.pump;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.GsonBuilder;
import neqsim.process.safety.pump.PumpDeadheadAnalyzer.DeadheadVerdict;

/**
 * Result of a {@link PumpDeadheadAnalyzer} pump deadhead and minimum-flow screening.
 *
 * <p>
 * Holds the estimated shut-off (deadhead) discharge pressure, the comparison against the protected pressure rating and
 * the minimum-flow recirculation temperature rise that supports the "No Flow" HAZOP cause for centrifugal pumps.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class PumpDeadheadResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double suctionPressureBara;

    private final double normalDischargePressureBara;

    private final double shutoffHeadRatio;

    private final double ratedDifferentialBara;

    private final double deadheadPressureBara;

    private final double protectedPressureRatingBara;

    private final boolean ratingDataProvided;

    private final double pressureMarginBara;

    private final boolean pressureRatingExceeded;

    private final double shutoffHeadM;

    private final double liquidDensityKgPerM3;

    private final double specificHeatJPerKgK;

    private final double minimumFlowEfficiency;

    private final double recirculationTempRiseK;

    private final boolean tempRiseDataAvailable;

    private final double maxAllowableTempRiseK;

    private final boolean tempRiseExceeded;

    private final DeadheadVerdict verdict;

    private final List<String> warnings;

    /**
     * Construct a pump deadhead result.
     *
     * @param suctionPressureBara pump suction pressure in bara
     * @param normalDischargePressureBara normal (rated) discharge pressure in bara
     * @param shutoffHeadRatio shut-off head as a multiple of rated differential head
     * @param ratedDifferentialBara rated differential pressure in bar
     * @param deadheadPressureBara estimated deadhead (shut-off) discharge pressure in bara
     * @param protectedPressureRatingBara protected system or casing pressure rating in bara; NaN when not supplied
     * @param ratingDataProvided true if a protected pressure rating was supplied
     * @param pressureMarginBara rating minus deadhead pressure in bar; negative when exceeded, NaN when no rating
     * supplied
     * @param pressureRatingExceeded true if the deadhead pressure exceeds the protected rating
     * @param shutoffHeadM shut-off differential head in metres of liquid; NaN when density unknown
     * @param liquidDensityKgPerM3 liquid density used in kg/m3; NaN when not available
     * @param specificHeatJPerKgK liquid specific heat used in J/(kg K); NaN when not available
     * @param minimumFlowEfficiency pump efficiency assumed at minimum continuous flow
     * @param recirculationTempRiseK minimum-flow recirculation temperature rise in K; NaN when properties unavailable
     * @param tempRiseDataAvailable true if the temperature rise could be evaluated
     * @param maxAllowableTempRiseK maximum allowable temperature rise in K; NaN when not supplied
     * @param tempRiseExceeded true if the recirculation temperature rise exceeds the allowable
     * @param verdict the screening verdict
     * @param warnings list of warnings; never null
     */
    public PumpDeadheadResult(double suctionPressureBara, double normalDischargePressureBara, double shutoffHeadRatio, double ratedDifferentialBara, double deadheadPressureBara, double protectedPressureRatingBara, boolean ratingDataProvided, double pressureMarginBara, boolean pressureRatingExceeded, double shutoffHeadM, double liquidDensityKgPerM3, double specificHeatJPerKgK, double minimumFlowEfficiency, double recirculationTempRiseK, boolean tempRiseDataAvailable, double maxAllowableTempRiseK, boolean tempRiseExceeded, DeadheadVerdict verdict, List<String> warnings) {
        this.suctionPressureBara = suctionPressureBara;
        this.normalDischargePressureBara = normalDischargePressureBara;
        this.shutoffHeadRatio = shutoffHeadRatio;
        this.ratedDifferentialBara = ratedDifferentialBara;
        this.deadheadPressureBara = deadheadPressureBara;
        this.protectedPressureRatingBara = protectedPressureRatingBara;
        this.ratingDataProvided = ratingDataProvided;
        this.pressureMarginBara = pressureMarginBara;
        this.pressureRatingExceeded = pressureRatingExceeded;
        this.shutoffHeadM = shutoffHeadM;
        this.liquidDensityKgPerM3 = liquidDensityKgPerM3;
        this.specificHeatJPerKgK = specificHeatJPerKgK;
        this.minimumFlowEfficiency = minimumFlowEfficiency;
        this.recirculationTempRiseK = recirculationTempRiseK;
        this.tempRiseDataAvailable = tempRiseDataAvailable;
        this.maxAllowableTempRiseK = maxAllowableTempRiseK;
        this.tempRiseExceeded = tempRiseExceeded;
        this.verdict = verdict;
        this.warnings = warnings != null ? warnings : new ArrayList<String>();
    }

    public double getSuctionPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNormalDischargePressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShutoffHeadRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatedDifferentialBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeadheadPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProtectedPressureRatingBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRatingDataProvided() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureMarginBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPressureRatingExceeded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShutoffHeadM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidDensityKgPerM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpecificHeatJPerKgK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumFlowEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecirculationTempRiseK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isTempRiseDataAvailable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxAllowableTempRiseK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isTempRiseExceeded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DeadheadVerdict getVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
