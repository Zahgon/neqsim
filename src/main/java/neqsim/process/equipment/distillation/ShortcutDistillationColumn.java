package neqsim.process.equipment.distillation;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Short-cut distillation column using the Fenske-Underwood-Gilliland (FUG) method.
 *
 * <p>
 * This class provides rapid conceptual design estimates for distillation columns without requiring full rigorous
 * tray-by-tray calculations. It calculates:
 * </p>
 * <ul>
 * <li>Minimum number of stages (Fenske equation)</li>
 * <li>Minimum reflux ratio (Underwood equations)</li>
 * <li>Actual number of stages for a given reflux ratio (Gilliland correlation)</li>
 * <li>Optimal feed tray location (Kirkbride equation)</li>
 * <li>Condenser and reboiler duties</li>
 * </ul>
 *
 * <p>
 * The user must specify the light key component, heavy key component, and desired recoveries or product compositions.
 * The column operates at the feed pressure.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class ShortcutDistillationColumn extends ProcessEquipmentBaseClass implements DistillationInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ShortcutDistillationColumn.class);

    /**
     * Feed stream.
     */
    private StreamInterface feedStream;

    /**
     * Light key component name.
     */
    private String lightKey;

    /**
     * Heavy key component name.
     */
    private String heavyKey;

    /**
     * Recovery of light key in distillate (molar fraction, 0 to 1).
     */
    private double lightKeyRecoveryDistillate = 0.99;

    /**
     * Recovery of heavy key in bottoms (molar fraction, 0 to 1).
     */
    private double heavyKeyRecoveryBottoms = 0.99;

    /**
     * Reflux ratio multiplier (actual / minimum).
     */
    private double refluxRatioMultiplier = 1.2;

    /**
     * Condenser pressure in bara.
     */
    private double condenserPressure = -1.0;

    /**
     * Reboiler pressure in bara (default = feed pressure).
     */
    private double reboilerPressure = -1.0;

    // --- Results ---
    /**
     * Minimum number of theoretical stages (Fenske).
     */
    private double nMin = 0.0;

    /**
     * Minimum reflux ratio (Underwood).
     */
    private double rMin = 0.0;

    /**
     * Actual number of theoretical stages (Gilliland).
     */
    private double nActual = 0.0;

    /**
     * Actual reflux ratio.
     */
    private double rActual = 0.0;

    /**
     * Optimal feed tray number from top (Kirkbride).
     */
    private int feedTrayNumber = 0;

    /**
     * Condenser duty in Watts.
     */
    private double condenserDuty = 0.0;

    /**
     * Reboiler duty in Watts.
     */
    private double reboilerDuty = 0.0;

    /**
     * Relative volatility of light key to heavy key.
     */
    private double alphaLKHK = 0.0;

    /**
     * Distillate stream.
     */
    private StreamInterface distillateStream;

    /**
     * Bottoms stream.
     */
    private StreamInterface bottomsStream;

    /**
     * Flag indicating if the column has been solved.
     */
    private boolean solved = false;

    /**
     * Constructor for ShortcutDistillationColumn.
     *
     * @param name column name
     */
    public ShortcutDistillationColumn(String name) {
        super(name);
    }

    /**
     * Constructor for ShortcutDistillationColumn.
     *
     * @param name column name
     * @param feedStream the feed stream
     */
    public ShortcutDistillationColumn(String name, StreamInterface feedStream) {
        super(name);
        this.feedStream = feedStream;
    }

    public void setFeedStream(StreamInterface feedStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLightKey(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeavyKey(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLightKeyRecoveryDistillate(double recovery) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeavyKeyRecoveryBottoms(double recovery) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRefluxRatioMultiplier(double multiplier) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCondenserPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCondenserPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReboilerPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfTrays(int number) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compute feed quality parameter q. q = 1 for saturated liquid, q = 0 for saturated vapor.
     *
     * @param feedFluid the feed fluid after flash
     * @return feed quality q
     */
    private double computeFeedQuality(SystemInterface feedFluid) {
        if (feedFluid.getNumberOfPhases() == 1) {
            if (feedFluid.getPhase(0).getType() == PhaseType.GAS) {
                // Saturated vapor
                return 0.0;
            } else {
                // Saturated liquid
                return 1.0;
            }
        }
        int gasPhaseIndex = findPhaseIndex(feedFluid, "gas");
        int liquidPhaseIndex = findLiquidPhaseIndex(feedFluid);
        if (gasPhaseIndex >= 0 && liquidPhaseIndex >= 0 && gasPhaseIndex != liquidPhaseIndex) {
            double vaporMoles = Math.max(0.0, feedFluid.getPhase(gasPhaseIndex).getNumberOfMolesInPhase());
            double liquidMoles = Math.max(0.0, feedFluid.getPhase(liquidPhaseIndex).getNumberOfMolesInPhase());
            double totalMoles = vaporMoles + liquidMoles;
            if (totalMoles > 1.0e-20) {
                return liquidMoles / totalMoles;
            }
        }
        return 1.0 - feedFluid.getBeta();
    }

    /**
     * Find a phase by phase type name.
     *
     * @param system thermodynamic system to inspect
     * @param phaseTypeName phase type name to find
     * @return phase index, or {@code -1} if absent
     */
    private int findPhaseIndex(SystemInterface system, String phaseTypeName) {
        for (int phaseIndex = 0; phaseIndex < system.getNumberOfPhases(); phaseIndex++) {
            if (phaseTypeName.equals(system.getPhase(phaseIndex).getPhaseTypeName())) {
                return phaseIndex;
            }
        }
        return -1;
    }

    /**
     * Find a liquid-like phase index.
     *
     * @param system thermodynamic system to inspect
     * @return liquid-like phase index, or {@code -1} if absent
     */
    private int findLiquidPhaseIndex(SystemInterface system) {
        for (int phaseIndex = 0; phaseIndex < system.getNumberOfPhases(); phaseIndex++) {
            String phaseTypeName = system.getPhase(phaseIndex).getPhaseTypeName();
            if ("liquid".equals(phaseTypeName) || "oil".equals(phaseTypeName) || "aqueous".equals(phaseTypeName)) {
                return phaseIndex;
            }
        }
        for (int phaseIndex = 0; phaseIndex < system.getNumberOfPhases(); phaseIndex++) {
            if (!"gas".equals(system.getPhase(phaseIndex).getPhaseTypeName())) {
                return phaseIndex;
            }
        }
        return -1;
    }

    /**
     * Solve the Underwood equation for theta using bisection.
     *
     * @param alpha relative volatilities
     * @param zFeed feed composition
     * @param q feed quality
     * @param n number of components
     * @return theta value
     */
    private double solveUnderwood(double[] alpha, double[] zFeed, double q, int n) {
        // theta is between alpha_HK (=1.0) and alpha_LK
        double thetaLow = 1.0 + 1.0e-6;
        double thetaHigh = alphaLKHK - 1.0e-6;
        for (int iter = 0; iter < 200; iter++) {
            double thetaMid = 0.5 * (thetaLow + thetaHigh);
            double fMid = underwoodFunction(alpha, zFeed, thetaMid, q, n);
            if (Math.abs(fMid) < 1.0e-10 || (thetaHigh - thetaLow) < 1.0e-12) {
                return thetaMid;
            }
            double fLow = underwoodFunction(alpha, zFeed, thetaLow, q, n);
            if (fLow * fMid < 0.0) {
                thetaHigh = thetaMid;
            } else {
                thetaLow = thetaMid;
            }
        }
        return 0.5 * (thetaLow + thetaHigh);
    }

    /**
     * Evaluate the Underwood function: sum(alpha_i * z_i / (alpha_i - theta)) - (1 - q).
     *
     * @param alpha relative volatilities
     * @param zFeed feed composition
     * @param theta current theta estimate
     * @param q feed quality
     * @param n number of components
     * @return function value
     */
    private double underwoodFunction(double[] alpha, double[] zFeed, double theta, double q, int n) {
        double sum = 0.0;
        for (int i = 0; i < n; i++) {
            if (Math.abs(alpha[i] - theta) > 1.0e-10) {
                sum += alpha[i] * zFeed[i] / (alpha[i] - theta);
            }
        }
        return sum - (1.0 - q);
    }

    /**
     * Estimate distillate composition based on key component recoveries.
     *
     * @param zFeed feed composition
     * @param alpha relative volatilities
     * @param n number of components
     * @param lkIdx light key index
     * @param hkIdx heavy key index
     * @return estimated distillate mole fractions (normalized)
     */
    private double[] estimateDistillateComposition(double[] zFeed, double[] alpha, int n, int lkIdx, int hkIdx) {
        double[] xD = new double[n];
        double[] distillateFractions = estimateDistillateFractions(alpha, n, lkIdx, hkIdx);
        double totalD = 0.0;
        for (int i = 0; i < n; i++) {
            xD[i] = zFeed[i] * distillateFractions[i];
            totalD += xD[i];
        }
        // Normalize
        if (totalD > 0.0) {
            for (int i = 0; i < n; i++) {
                xD[i] /= totalD;
            }
        }
        return xD;
    }

    /**
     * Compute bottoms to distillate molar ratio.
     *
     * @param zFeed feed composition
     * @param alpha relative volatilities
     * @param n number of components
     * @param lkIdx light key index
     * @param hkIdx heavy key index
     * @return B/D ratio
     */
    private double computeBottomsToDistillateRatio(double[] zFeed, double[] alpha, int n, int lkIdx, int hkIdx) {
        double[] distillateFractions = estimateDistillateFractions(alpha, n, lkIdx, hkIdx);
        double totalD = 0.0;
        double totalB = 0.0;
        for (int i = 0; i < n; i++) {
            double distFrac = distillateFractions[i];
            totalD += zFeed[i] * distFrac;
            totalB += zFeed[i] * (1.0 - distFrac);
        }
        return (totalD > 1.0e-15) ? totalB / totalD : 1.0;
    }

    /**
     * Estimate component split fractions to the distillate product.
     *
     * @param alpha relative volatilities
     * @param n number of components
     * @param lkIdx light key index
     * @param hkIdx heavy key index
     * @return fraction of each feed component recovered in the distillate
     */
    private double[] estimateDistillateFractions(double[] alpha, int n, int lkIdx, int hkIdx) {
        double[] distillateFractions = new double[n];
        for (int i = 0; i < n; i++) {
            if (i == lkIdx) {
                distillateFractions[i] = lightKeyRecoveryDistillate;
            } else if (i == hkIdx) {
                distillateFractions[i] = 1.0 - heavyKeyRecoveryBottoms;
            } else if (alpha[i] > alphaLKHK) {
                distillateFractions[i] = 0.999;
            } else if (alpha[i] < 1.0) {
                distillateFractions[i] = 0.001;
            } else {
                double recovery = 1.0 / (1.0 + Math.pow(alpha[i] / alphaLKHK, -nMin) * (1.0 - lightKeyRecoveryDistillate) / lightKeyRecoveryDistillate);
                distillateFractions[i] = recovery;
            }
            distillateFractions[i] = boundedSplitFraction(distillateFractions[i]);
        }
        return distillateFractions;
    }

    /**
     * Bound a component split fraction away from singular zero and one values.
     *
     * @param splitFraction split fraction to bound
     * @return finite split fraction between zero and one
     */
    private double boundedSplitFraction(double splitFraction) {
        if (!Double.isFinite(splitFraction)) {
            return 0.5;
        }
        return Math.max(1.0e-12, Math.min(1.0 - 1.0e-12, splitFraction));
    }

    /**
     * Compute condenser and reboiler duties.
     *
     * @param feedFluid the feed fluid
     * @param reflux actual reflux ratio
     * @param zFeed feed composition
     * @param alpha relative volatility array
     * @param n number of components
     * @param lkIdx light key index
     * @param hkIdx heavy key index
     */
    private void computeDuties(SystemInterface feedFluid, double reflux, double[] zFeed, double[] alpha, int n, int lkIdx, int hkIdx) {
        double feedMoles = feedFluid.getTotalNumberOfMoles();
        double[] distillateFractions = estimateDistillateFractions(alpha, n, lkIdx, hkIdx);
        double totalDistillateFrac = 0.0;
        for (int i = 0; i < n; i++) {
            totalDistillateFrac += zFeed[i] * distillateFractions[i];
        }
        totalDistillateFrac = Math.min(totalDistillateFrac, 0.999);
        totalDistillateFrac = Math.max(totalDistillateFrac, 0.001);
        double D = feedMoles * totalDistillateFrac;
        double V = D * (reflux + 1.0);
        // Estimate latent heat from feed enthalpy
        double feedEnthalpy = feedFluid.getEnthalpy();
        // J/mol approximate
        double avgHvap = 30000.0;
        condenserDuty = -V * avgHvap;
        // Approximate energy balance
        reboilerDuty = -condenserDuty + feedEnthalpy * 0.01;
    }

    /**
     * Create output streams for distillate and bottoms.
     *
     * @param feedFluid feed fluid
     * @param zFeed feed composition
     * @param alpha relative volatility array
     * @param n number of components
     * @param lkIdx light key index
     * @param hkIdx heavy key index
     */
    private void createOutputStreams(SystemInterface feedFluid, double[] zFeed, double[] alpha, int n, int lkIdx, int hkIdx) {
        double[] feedComponentMoles = getComponentMoles(feedFluid);
        double[] distillateFractions = estimateDistillateFractions(alpha, n, lkIdx, hkIdx);
        double[] distComp = new double[n];
        double[] botComp = new double[n];
        for (int i = 0; i < n; i++) {
            distComp[i] = Math.max(0.0, feedComponentMoles[i] * distillateFractions[i]);
            botComp[i] = Math.max(0.0, feedComponentMoles[i] - distComp[i]);
        }
        SystemInterface distFluid = feedFluid.clone();
        distFluid.setMolarFlowRates(distComp);
        if (condenserPressure > 0) {
            distFluid.setPressure(condenserPressure);
        }
        ThermodynamicOperations distOps = new ThermodynamicOperations(distFluid);
        distOps.TPflash();
        distFluid.initProperties();
        distillateStream = new Stream(getName() + " distillate", distFluid);
        SystemInterface botFluid = feedFluid.clone();
        botFluid.setMolarFlowRates(botComp);
        if (reboilerPressure > 0) {
            botFluid.setPressure(reboilerPressure);
        }
        ThermodynamicOperations botOps = new ThermodynamicOperations(botFluid);
        botOps.TPflash();
        botFluid.initProperties();
        bottomsStream = new Stream(getName() + " bottoms", botFluid);
    }

    /**
     * Get component mole amounts from all phases in a system.
     *
     * @param system thermodynamic system to inspect
     * @return component mole amounts
     */
    private double[] getComponentMoles(SystemInterface system) {
        double[] componentMoles = new double[system.getNumberOfComponents()];
        for (int componentIndex = 0; componentIndex < componentMoles.length; componentIndex++) {
            double componentTotal = 0.0;
            for (int phaseIndex = 0; phaseIndex < system.getNumberOfPhases(); phaseIndex++) {
                componentTotal += system.getPhase(phaseIndex).getComponent(componentIndex).getNumberOfMolesInPhase();
            }
            if (componentTotal <= 0.0) {
                componentTotal = system.getPhase(0).getComponent(componentIndex).getNumberOfmoles();
            }
            componentMoles[componentIndex] = Math.max(0.0, componentTotal);
        }
        return componentMoles;
    }

    public double getMinimumNumberOfStages() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumRefluxRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActualNumberOfStages() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActualRefluxRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getFeedTrayNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCondenserDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReboilerDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRelativeVolatility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getDistillateStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getBottomsStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSolved() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getResultsJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
