/*
 * Flash.java
 *
 * Created on 2. oktober 2000, 22:22
 */
package neqsim.thermodynamicoperations.flashops;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.BaseOperation;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Abstract base class for all flash classes.
 *
 * @author Even Solbraa
 */
public abstract class Flash extends BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Flash.class);

    SystemInterface system;

    SystemInterface minimumGibbsEnergySystem;

    public double[] minGibsPhaseLogZ;

    public double[] minGibsLogFugCoef;

    int i = 0;

    int j = 0;

    int iterations = 0;

    int maxNumberOfIterations = 50;

    double gibbsEnergy = 0;

    double gibbsEnergyOld = 0;

    double Kold = 0;

    double deviation = 0;

    double g0 = 0;

    double g1 = 0;

    double[] lnOldOldOldK;

    double[] lnOldOldK;

    double[] lnK;

    double[] lnOldK;

    double[] oldoldDeltalnK;

    double[] oldDeltalnK;

    double[] deltalnK;

    double[] tm;

    double tmLimit = -1e-8;

    private static final double LOG_MIN_EXP = Math.log(Double.MIN_NORMAL);

    private static final double LOG_MAX_EXP = Math.log(Double.MAX_VALUE);

    private static final String STABILITY_OUTCOME_NOT_EVALUATED = "not evaluated";

    private String lastStabilityOutcome = STABILITY_OUTCOME_NOT_EVALUATED;

    private boolean lastStabilityAnalysisFailed = false;

    private String lastStabilityAnalysisFailureMessage = "";

    private double[] lastTangentPlaneDistances = new double[0];

    protected double safeExp(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected void resetStabilityDiagnostics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected void recordStabilityOutcome(String outcome) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected void recordStabilityAnalysisFailure(Exception exception) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected void recordTangentPlaneDistances() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getLastStabilityOutcome() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasLastStabilityAnalysisFailed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getLastStabilityAnalysisFailureMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLastTangentPlaneDistances() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    int lowestGibbsEnergyPhase = 0;

    SysNewtonRhapsonTPflash secondOrderSolver;

    /**
     * Set true to do solid phase check and calculations
     */
    protected boolean solidCheck = false;

    protected boolean stabilityCheck = false;

    protected boolean findLowestGibbsPhaseIsChecked = false;

    public int findLowestGibbsEnergyPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Retry stability analysis with amplified Wilson K-values using an independent system clone. Called when the standard
     * stability analysis declares the system stable, to catch near-critical instability (e.g. near the cricondenbar where
     * Wilson K values approach 1 and standard trials converge to trivial solutions).
     *
     * <p>
     * Only runs when Wilson K-values indicate near-critical conditions (trial sums close to 1.0), avoiding false
     * positives in clearly non-critical systems.
     *
     * @return true if instability was found (K-values on system are updated)
     */
    private boolean amplifiedKStabilityRetry() {
        int numComp = system.getPhase(0).getNumberOfComponents();
        double tempK = system.getTemperature();
        double presBar = system.getPressure();
        // Detect trivial solution: standard analysis set tm ≈ 0 instead of finding
        // a meaningful stationary point. Bypass all pre-screening gates in this case.
        // Exception: nearly-pure systems (max z > 0.999) legitimately have tm ≈ 0
        // because a single dominant component is genuinely stable — not a trivial
        // convergence failure — so skip the bypass for those systems.
        double maxZ = 0.0;
        for (int i = 0; i < numComp; i++) {
            double zi = system.getPhase(0).getComponent(i).getz();
            if (zi > maxZ) {
                maxZ = zi;
            }
        }
        boolean nearlyPure = maxZ > 0.999;
        boolean trivialSolution = !nearlyPure && ((Math.abs(tm[0]) < 1e-12) || (Math.abs(tm[1]) < 1e-12));
        // Only retry at moderate-to-high pressures where near-critical VLE issues occur.
        if (system.getPressure() < 50.0) {
            return false;
        }
        double sumwVapor = 0.0;
        double sumwLiquid = 0.0;
        double[] wilsonK = new double[numComp];
        for (int i = 0; i < numComp; i++) {
            double zi = system.getPhase(0).getComponent(i).getz();
            if (zi < 1e-100 || system.getPhase(0).getComponent(i).getIonicCharge() != 0) {
                wilsonK[i] = 1.0;
                continue;
            }
            double tc = system.getPhase(0).getComponent(i).getTC();
            double pc = system.getPhase(0).getComponent(i).getPC();
            double omega = system.getPhase(0).getComponent(i).getAcentricFactor();
            wilsonK[i] = (pc / presBar) * Math.exp(5.373 * (1.0 + omega) * (1.0 - tc / tempK));
            sumwVapor += zi * wilsonK[i];
            if (wilsonK[i] > 1e-30) {
                sumwLiquid += zi / wilsonK[i];
            }
        }
        // Only retry when Wilson K sums indicate proximity to a phase boundary.
        // At the bubble point sum(z*K)=1; at the dew point sum(z/K)=1.
        // Use range [0.7, 2.4] to catch near-cricondenbar (sumw ≈ 0.7-1.8)
        // while excluding supercritical single-component systems (e.g. CO2 at
        // 100 bar, 298K gives sumwVapor ≈ 0.65) and well-separated phases.
        boolean nearBubblePoint = (sumwVapor > 0.7 && sumwVapor < 2.4);
        boolean nearDewPoint = (sumwLiquid > 0.7 && sumwLiquid < 2.4);
        // Also retry when standard stability analysis produced marginal tm values
        // (|tm| < 0.1). This catches cases where Wilson K sums are outside [0.7, 2.4]
        // due to highly asymmetric K-values (e.g. methane/n-heptane) but the stability
        // result is genuinely uncertain. Wilson K is only an approximation — the actual
        // EOS K-values can differ significantly for asymmetric systems.
        boolean tmNearZero = (Math.abs(tm[0]) < 0.1 || Math.abs(tm[1]) < 0.1);
        if (!trivialSolution && !nearBubblePoint && !nearDewPoint && !tmNearZero) {
            return false;
        }
        // Skip retry for near-pure component systems: for a single component,
        // sumwVapor * sumwLiquid = K * (1/K) = 1. For multicomponent mixtures
        // near a phase boundary, this product is >> 1 due to K-value spread.
        // A threshold of 2.0 reliably discriminates the two cases.
        // However, when Wilson K ≈ 1 for all components (very near-critical),
        // sumwVapor * sumwLiquid can drop below 2.0 even for multicomponent
        // mixtures. Detect this and skip the filter when K-values show no spread.
        double maxLnK = 0.0;
        for (int i = 0; i < numComp; i++) {
            double zi = system.getPhase(0).getComponent(i).getz();
            if (zi > 1e-100 && system.getPhase(0).getComponent(i).getIonicCharge() == 0) {
                maxLnK = Math.max(maxLnK, Math.abs(Math.log(wilsonK[i])));
            }
        }
        boolean wilsonKNearUnity = maxLnK < 0.5;
        if (sumwVapor * sumwLiquid < 2.0 && !wilsonKNearUnity) {
            return false;
        }
        // Compute reference chemical potentials (d vector)
        double[] d = new double[numComp];
        for (int i = 0; i < numComp; i++) {
            d[i] = minGibsPhaseLogZ[i] + minGibsLogFugCoef[i];
        }
        // Reuse the existing clone from findLowestGibbsEnergyPhase() instead of creating
        // a second clone. stabilityAnalysis() has already run on this system, but
        // amplifiedKStabilityRetry sets its own trial compositions and re-initializes,
        // so the prior state doesn't matter. The calling code (stabilityCheck) always
        // reinitializes the original system after this method returns.
        SystemInterface testSystem = minimumGibbsEnergySystem;
        // Determine if we need composition-perturbation trials.
        // When Wilson K ≈ 1 for all components (near-critical), simple amplification
        // of ln(K) ≈ 0 produces trivial initial guesses. In this case, use
        // heavy/light component weighting to generate non-trivial trial compositions.
        boolean useCompositionPerturbation = wilsonKNearUnity || trivialSolution;
        // Number of trials: 2 standard (amplified K vapor/liquid) + 2 perturbation
        // (heavy-enriched / light-enriched) when near-critical or trivial solution
        // + 1 near-pure heaviest component trial for dew-point detection
        int numTrials = useCompositionPerturbation ? 5 : 2;
        for (int trial = 0; trial < numTrials; trial++) {
            double[] Wi = new double[numComp];
            double[] logWi = new double[numComp];
            double[] oldlogw = new double[numComp];
            double sumwTrial = 0.0;
            if (trial < 2) {
                // Standard amplified Wilson K-value trials
                for (int i = 0; i < numComp; i++) {
                    double zi = testSystem.getPhase(0).getComponent(i).getz();
                    if (zi < 1e-100 || testSystem.getPhase(0).getComponent(i).getIonicCharge() != 0) {
                        Wi[i] = 1e-50;
                        logWi[i] = Math.log(Wi[i]);
                        oldlogw[i] = logWi[i];
                        sumwTrial += Wi[i];
                        continue;
                    }
                    double tc = testSystem.getPhase(0).getComponent(i).getTC();
                    double pc = testSystem.getPhase(0).getComponent(i).getPC();
                    double omega = testSystem.getPhase(0).getComponent(i).getAcentricFactor();
                    double lnKwilson = Math.log(pc / presBar) + 5.373 * (1.0 + omega) * (1.0 - tc / tempK);
                    // Use stronger amplification factor (4.0 instead of 2.5) when near-critical
                    double ampFactor = useCompositionPerturbation ? 4.0 : 2.5;
                    double amplifiedLnK = ampFactor * lnKwilson;
                    if (trial == 0) {
                        Wi[i] = zi * Math.exp(amplifiedLnK);
                    } else {
                        Wi[i] = zi * Math.exp(-amplifiedLnK);
                    }
                    logWi[i] = Math.log(Wi[i]);
                    oldlogw[i] = logWi[i];
                    sumwTrial += Wi[i];
                }
            } else if (trial <= 3) {
                // Composition-perturbation trials for near-critical systems.
                // Trial 2: heavy-enriched (weight by Tc — higher Tc components get more)
                // Trial 3: light-enriched (weight by 1/Tc — lower Tc components get more)
                double maxTc = 0.0;
                for (int i = 0; i < numComp; i++) {
                    double tc = testSystem.getPhase(0).getComponent(i).getTC();
                    if (tc > maxTc) {
                        maxTc = tc;
                    }
                }
                if (maxTc < 1.0) {
                    maxTc = 1.0;
                }
                for (int i = 0; i < numComp; i++) {
                    double zi = testSystem.getPhase(0).getComponent(i).getz();
                    if (zi < 1e-100 || testSystem.getPhase(0).getComponent(i).getIonicCharge() != 0) {
                        Wi[i] = 1e-50;
                        logWi[i] = Math.log(Wi[i]);
                        oldlogw[i] = logWi[i];
                        sumwTrial += Wi[i];
                        continue;
                    }
                    double tc = testSystem.getPhase(0).getComponent(i).getTC();
                    double tcNorm = tc / maxTc;
                    if (trial == 2) {
                        // Heavy-enriched: boost components with high Tc (liquid-like)
                        Wi[i] = zi * Math.pow(tcNorm, 3.0);
                    } else {
                        // Light-enriched: boost components with low Tc (vapor-like)
                        Wi[i] = zi * Math.pow(1.0 / (tcNorm + 0.01), 3.0);
                    }
                    logWi[i] = Math.log(Wi[i]);
                    oldlogw[i] = logWi[i];
                    sumwTrial += Wi[i];
                }
            } else {
                // Trial 4: near-pure heaviest component trial for dew-point detection.
                int heaviestIdx = 0;
                double heaviestTc = 0.0;
                for (int i = 0; i < numComp; i++) {
                    double zi = testSystem.getPhase(0).getComponent(i).getz();
                    if (zi < 1e-100) {
                        continue;
                    }
                    double tc = testSystem.getPhase(0).getComponent(i).getTC();
                    if (tc > heaviestTc) {
                        heaviestTc = tc;
                        heaviestIdx = i;
                    }
                }
                for (int i = 0; i < numComp; i++) {
                    if (testSystem.getPhase(0).getComponent(i).getz() < 1e-100 || testSystem.getPhase(0).getComponent(i).getIonicCharge() != 0) {
                        Wi[i] = 1e-50;
                    } else if (i == heaviestIdx) {
                        Wi[i] = 1.0;
                    } else {
                        Wi[i] = 1e-6;
                    }
                    logWi[i] = Math.log(Wi[i]);
                    oldlogw[i] = logWi[i];
                    sumwTrial += Wi[i];
                }
            }
            // Normalize and set trial composition on phase 1 of the test system
            for (int i = 0; i < numComp; i++) {
                testSystem.getPhase(1).getComponent(i).setx(Wi[i] / sumwTrial);
            }
            // Successive substitution iteration with DEM acceleration
            int maxiter = 100;
            int accelInterval = 5;
            double err;
            Matrix f = new Matrix(numComp, 1);
            double fNorm = 1e10;
            double fNormOld;
            boolean converged = false;
            double[] prevDelta = new double[numComp];
            for (int iter = 1; iter <= maxiter; iter++) {
                err = 0.0;
                System.arraycopy(logWi, 0, oldlogw, 0, numComp);
                try {
                    testSystem.init(1, 1);
                } catch (Exception ex) {
                    // NaN or other error in molar volume — abandon this trial
                    break;
                }
                fNormOld = fNorm;
                for (int i = 0; i < numComp; i++) {
                    f.set(i, 0, Math.sqrt(Wi[i]) * (Math.log(Wi[i]) + testSystem.getPhase(1).getComponent(i).getLogFugacityCoefficient() - d[i]));
                }
                fNorm = f.norm2();
                if (fNorm > fNormOld && iter > 3) {
                    if (iter > 10) {
                        break;
                    }
                }
                // Standard successive substitution step
                for (int i = 0; i < numComp; i++) {
                    logWi[i] = d[i] - testSystem.getPhase(1).getComponent(i).getLogFugacityCoefficient();
                    Wi[i] = safeExp(logWi[i]);
                }
                double[] curDelta = new double[numComp];
                for (int i = 0; i < numComp; i++) {
                    curDelta[i] = logWi[i] - oldlogw[i];
                }
                // DEM acceleration every accelInterval steps
                if (iter % accelInterval == 0 && fNorm < fNormOld && iter > accelInterval) {
                    double dot1 = 0.0;
                    double dot2 = 0.0;
                    for (int i = 0; i < numComp; i++) {
                        dot1 += curDelta[i] * prevDelta[i];
                        dot2 += prevDelta[i] * prevDelta[i];
                    }
                    if (dot2 > 1e-20) {
                        double lambda = dot1 / dot2;
                        if (lambda > 0.0 && lambda < 1.0) {
                            double accelFactor = lambda / (1.0 - lambda);
                            for (int i = 0; i < numComp; i++) {
                                logWi[i] += accelFactor * curDelta[i];
                                Wi[i] = safeExp(logWi[i]);
                            }
                        }
                    }
                }
                // Track SSI step delta for next acceleration (use raw, not accelerated)
                for (int i = 0; i < numComp; i++) {
                    prevDelta[i] = curDelta[i];
                    err += Math.abs(curDelta[i]);
                }
                sumwTrial = 0.0;
                for (int i = 0; i < numComp; i++) {
                    sumwTrial += Wi[i];
                }
                for (int i = 0; i < numComp; i++) {
                    testSystem.getPhase(1).getComponent(i).setx(Wi[i] / sumwTrial);
                }
                if (f.norm1() < 1e-6 && err < 1e-6) {
                    converged = true;
                    break;
                }
                // Early termination: if sum(Wi) is well below 1 after enough iterations,
                // the system is clearly stable — no phase split. Skip remaining iterations.
                if (iter > 5 && sumwTrial < 0.8) {
                    break;
                }
            }
            // Compute tm = 1 - sum(Wi)
            double tmVal = 1.0;
            for (int i = 0; i < numComp; i++) {
                tmVal -= Wi[i];
            }
            // If first standard trial converged to clearly stable (tmVal > 0.1),
            // skip the second standard trial — both directions agree on stability.
            if (trial == 0 && converged && tmVal > 0.1) {
                // Jump to perturbation trials if near-critical, otherwise done
                if (useCompositionPerturbation) {
                    // Will increment to 2 on next loop iteration
                    trial = 1;
                    continue;
                } else {
                    break;
                }
            }
            // Only accept instability if SS converged and tm is clearly negative.
            // Non-converged results are unreliable and may give spurious instability.
            double tmThreshold = -1e-4;
            if (converged && tmVal < tmThreshold) {
                // Verify non-trivial: trial composition different from feed
                double dot = 0.0;
                double nW = 0.0;
                double nF = 0.0;
                for (int i = 0; i < numComp; i++) {
                    double xT = testSystem.getPhase(1).getComponent(i).getx();
                    double xF = testSystem.getPhase(0).getComponent(i).getz();
                    dot += xT * xF;
                    nW += xT * xT;
                    nF += xF * xF;
                }
                double cos = dot / (Math.sqrt(nW) * Math.sqrt(nF) + 1e-100);
                if (cos < 0.9999) {
                    // Found genuine instability — set K-values on the system
                    for (int i = 0; i < numComp; i++) {
                        double xTrial = testSystem.getPhase(1).getComponent(i).getx();
                        double zFeed = testSystem.getPhase(0).getComponent(i).getz();
                        if (zFeed > 1e-100 && xTrial > 1e-100) {
                            double kVal = zFeed / xTrial;
                            system.getPhase(0).getComponent(i).setK(kVal);
                            system.getPhase(1).getComponent(i).setK(kVal);
                        }
                    }
                    return true;
                }
            }
        }
        return false;
    }

    public void stabilityAnalysis() throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected boolean pureComponentStabilityTrials() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected boolean shouldRunAutomaticLLECheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected boolean shouldApplyEnhancedMultiPhaseCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Checks whether a component name is associated with enhanced multiphase stability behavior.
     *
     * @param lowerComponentName component name converted to lower case
     * @return true if the component should keep enhanced multiphase stability checks active
     */
    private boolean isEnhancedStabilityComponent(String lowerComponentName) {
        return lowerComponentName.equals("water") || lowerComponentName.equals("co2") || lowerComponentName.equals("carbon dioxide") || lowerComponentName.equals("h2s") || lowerComponentName.equals("hydrogen sulfide") || lowerComponentName.equals("methanol") || lowerComponentName.equals("ethanol") || lowerComponentName.equals("meg") || lowerComponentName.equals("deg") || lowerComponentName.equals("teg") || lowerComponentName.equals("mea") || lowerComponentName.equals("dea") || lowerComponentName.equals("mdea") || lowerComponentName.equals("ammonia") || lowerComponentName.equals("nh3") || lowerComponentName.equals("so2");
    }

    public boolean stabilityCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void solidPhaseFlash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getPoints(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addData(String name, double[][] data) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
