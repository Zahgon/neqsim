package neqsim.standards.oilquality;

import java.io.Serializable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.stream.StreamInterface;

/**
 * Crude-oil electrostatic desalter performance screening calculator.
 *
 * <p>
 * Estimates the residual salt content of crude oil leaving a one- or two-stage electrostatic desalter using a
 * wash-water dilution model. Each stage mixes the incoming brine with fresh wash water; the residual brine carried with
 * the oil is diluted by the effective wash water:
 * </p>
 *
 * <ul>
 * <li>effective wash fraction = wash-water fraction &middot; stage efficiency;</li>
 * <li>per-stage dilution = residual brine / (residual brine + effective wash);</li>
 * <li>one stage: S_out = S_in &middot; dilution;</li>
 * <li>two stages: S_out = S_in &middot; dilution&sup2;;</li>
 * <li>removal efficiency = 1 - S_out / S_in.</li>
 * </ul>
 *
 * <p>
 * This screening model complements {@link Standard_ASTM_D3230}, which measures salt content in crude oil.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class CrudeDesalterCalculator implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Logger for this class.
     */
    private static final Logger logger = LogManager.getLogger(CrudeDesalterCalculator.class);

    // ===== Inputs =====
    /**
     * Inlet salt content in PTB (pounds of salt per thousand barrels) or mg/kg.
     */
    private double inletSaltContent = 50.0;

    /**
     * Wash-water fraction as a fraction of crude (0-1).
     */
    private double washWaterFraction = 0.06;

    /**
     * Mixing-valve pressure drop in bar.
     */
    private double mixingValveDp = 1.5;

    /**
     * Number of desalting stages (1 or 2).
     */
    private int numberOfStages = 1;

    /**
     * Per-stage water-wash efficiency (0-1).
     */
    private double stageEfficiency = 0.9;

    /**
     * Residual brine volume fraction carried with the oil (0-1).
     */
    private double residualBrineVolFraction = 0.003;

    // ===== Results =====
    /**
     * Effective wash-water fraction after applying stage efficiency.
     */
    private double effectiveWashFraction;

    /**
     * Per-stage dilution factor.
     */
    private double stageDilution;

    /**
     * Outlet salt content in the same units as the inlet.
     */
    private double outletSaltContent;

    /**
     * Overall salt-removal efficiency (0-1).
     */
    private double removalEfficiency;

    /**
     * Default constructor for CrudeDesalterCalculator.
     */
    public CrudeDesalterCalculator() {
    }

    public void setFeedConditions(double inletSaltContentValue, double washWaterFractionValue, double mixingValveDpBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStageConfiguration(int numberOfStagesValue, double stageEfficiencyValue, double residualBrineVolFractionValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void fromStreams(StreamInterface crudeStream, StreamInterface washWaterStream, double inletSaltContentValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPerformance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEffectiveWashFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStageDilution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletSaltContent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRemovalEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
