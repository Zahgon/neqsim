/*
 * PTPhaseEnvelopeMichelsen.java
 *
 * Unified phase envelope calculation using the Michelsen continuation method. Replaces the
 * fragmented implementations (PTphaseEnvelope1, PTphaseEnvelopeMay, PTphaseEnvelopeNew,
 * PTphaseEnvelopeNew2) with a single robust algorithm. Note: PTphaseEnvelopeNew3 (grid-based) and
 * PTphaseEnvelope (base class for CricondenBarFlash/CricondenThermFlash) are retained separately.
 *
 * Algorithm: Michelsen (1980) natural parameter continuation with: - 3rd-order polynomial predictor
 * through last 4 converged points - Adaptive step size control based on Newton iteration count -
 * Automatic specification variable selection (most sensitive variable) - Iterative (non-recursive)
 * restart with automatic branch switching - Critical point detection using K-value convergence
 * monitoring - Dynamic ArrayList storage for arbitrary-length envelopes
 *
 * References: - Michelsen, M.L. (1980). "Calculation of phase envelopes and critical points for
 * multicomponent mixtures." Fluid Phase Equilibria, 4, 1-10. - Michelsen, M.L. and Mollerup, J.M.
 * (2004). "Thermodynamic Models: Fundamentals &amp; Computational Aspects." Tie-Line Publications.
 */
package neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.BaseOperation;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Unified PT phase envelope calculation using the Michelsen continuation method.
 *
 * <p>
 * This implementation traces the two-phase boundary (bubble and dew point curves) in pressure-temperature space for
 * multicomponent mixtures. The algorithm uses a predictor-corrector approach with natural parameter continuation to
 * follow the envelope through the critical point region.
 * </p>
 *
 * <p>
 * The algorithm traces from one end of the envelope (dew or bubble side at low pressure), through the cricondenbar and
 * cricondentherm, across the critical point, and back down the other side. If the trace crashes before completing the
 * full envelope, it automatically restarts from the opposite side to fill in the gap.
 * </p>
 *
 * <p>
 * Key improvements over legacy implementations:
 * </p>
 * <ul>
 * <li>Non-recursive restart (no stack overflow risk)</li>
 * <li>Dynamic ArrayList storage (no fixed 10,000-point limit)</li>
 * <li>Configurable step limits and pressure bounds</li>
 * <li>K-value reset and Tmin stopping criterion for restart branch</li>
 * <li>Clean separated data output for bubble and dew point branches</li>
 * </ul>
 *
 * @author asmund
 * @version 2.0
 */
public class PTPhaseEnvelopeMichelsen extends BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(PTPhaseEnvelopeMichelsen.class);

    /**
     * Constant in the Wilson K-value correlation (5.373).
     */
    private static final double WILSON_CONST = 5.373;

    /**
     * Maximum Newton iterations for Wilson temperature estimate.
     */
    private static final int MAX_WILSON_ITERATIONS = 1000;

    /**
     * Maximum number of attempts when estimating the first point.
     */
    private static final int FIRST_POINT_ATTEMPTS = 5;

    /**
     * Temperature step (K) used when searching for the first point.
     */
    private static final double FIRST_POINT_STEP = 2.0;

    /**
     * Maximum envelope points per branch to prevent infinite loops.
     */
    private static final int MAX_ENVELOPE_ITERATIONS = 9980;

    /**
     * Maximum points per quality line.
     */
    private static final int MAX_QUALITY_LINE_POINTS = 5000;

    /**
     * Multiple of the maximum continuation step ({@code dTmax}/{@code dPmax}) above which two consecutive points are
     * treated as belonging to disjoint branch segments. A NaN break is inserted between them so plotters do not draw a
     * spurious straight chord across a discontinuity (e.g. between a near-critical sub-branch and the low-pressure tail).
     */
    private static final double JUMP_BREAK_FACTOR = 3.0;

    // --- Configuration ---
    private double maxPressure = 1000.0;

    private double minPressure = 1.0;

    private double lowPres = 1.0;

    private double dTmax = 10.0;

    private double dPmax = 10.0;

    private double phaseFraction = 1e-10;

    private boolean bubblePointFirst = true;

    // --- System reference ---
    private SystemInterface system;

    // --- State tracking ---
    /**
     * True while adding points to dew lists; false for bubble lists.
     */
    private boolean isDewPhase = true;

    /**
     * Starting component index for Wilson estimate.
     */
    private int speceq = 0;

    /**
     * True once K-values have diverged sufficiently after a CP (for multiple CP detection).
     */
    private boolean kValuesDivergedAfterCP = false;

    // --- Results: dynamic storage ---
    private ArrayList<Double> dewPointTemperatures = new ArrayList<Double>();

    private ArrayList<Double> dewPointPressures = new ArrayList<Double>();

    private ArrayList<Double> bubblePointTemperatures = new ArrayList<Double>();

    private ArrayList<Double> bubblePointPressures = new ArrayList<Double>();

    private ArrayList<Double> dewPointEnthalpies = new ArrayList<Double>();

    private ArrayList<Double> bubblePointEnthalpies = new ArrayList<Double>();

    private ArrayList<Double> dewPointDensities = new ArrayList<Double>();

    private ArrayList<Double> bubblePointDensities = new ArrayList<Double>();

    private ArrayList<Double> dewPointEntropies = new ArrayList<Double>();

    private ArrayList<Double> bubblePointEntropies = new ArrayList<Double>();

    // --- Output arrays (built after run) ---
    private double[] dewTempArray = new double[0];

    private double[] dewPresArray = new double[0];

    private double[] dewEnthalpyArray = new double[0];

    private double[] dewDensityArray = new double[0];

    private double[] dewEntropyArray = new double[0];

    private double[] bubTempArray = new double[0];

    private double[] bubPresArray = new double[0];

    private double[] bubEnthalpyArray = new double[0];

    private double[] bubDensityArray = new double[0];

    private double[] bubEntropyArray = new double[0];

    /**
     * Structured per-branch view of the envelope (built after run).
     */
    private List<EnvelopeSegment> segments = Collections.emptyList();

    // --- Critical point and characteristic points ---
    private double[] cricondenTherm = new double[3];

    private double[] cricondenBar = new double[3];

    private double[] cricondenThermX = new double[100];

    private double[] cricondenThermY = new double[100];

    private double[] cricondenBarX = new double[100];

    private double[] cricondenBarY = new double[100];

    // --- Saved first-pass data for merging after restart ---
    private double[] cricondenThermFirst = new double[3];

    private double[] cricondenBarFirst = new double[3];

    private double[] cricondenThermXFirst = new double[100];

    private double[] cricondenThermYFirst = new double[100];

    private double[] cricondenBarXFirst = new double[100];

    private double[] cricondenBarYFirst = new double[100];

    // --- Critical points (supports multiple CPs for complex mixtures) ---
    private ArrayList<double[]> criticalPoints = new ArrayList<double[]>();

    // --- Quality line data (keyed by "qualityT_0.5", "qualityP_0.5", etc.) ---
    private Map<String, double[]> qualityLineData = new HashMap<String, double[]>();

    /**
     * Traced quality line beta values.
     */
    private double[] qualityBetaValues = new double[0];

    // --- Three-phase stability analysis results ---
    /**
     * Temperatures of envelope points where 3+ phases detected.
     */
    private double[] threePhaseRegionT = new double[0];

    /**
     * Pressures of envelope points where 3+ phases detected.
     */
    private double[] threePhaseRegionP = new double[0];

    /**
     * Default constructor.
     */
    public PTPhaseEnvelopeMichelsen() {
    }

    /**
     * Constructor for PTPhaseEnvelopeMichelsen.
     *
     * @param system the thermodynamic system
     * @param name output file name (unused, kept for API compatibility)
     * @param phaseFraction initial phase fraction (near 0 = bubble, near 1 = dew)
     * @param lowPres starting low pressure in bara
     * @param bubfirst if true, trace bubble point curve first
     */
    public PTPhaseEnvelopeMichelsen(SystemInterface system, String name, double phaseFraction, double lowPres, boolean bubfirst) {
        this.system = system;
        this.phaseFraction = phaseFraction;
        this.lowPres = lowPres;
        this.bubblePointFirst = bubfirst;
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEnvelopeClosed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfCriticalPoints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcQualityLines(double[] betaValues) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Format a beta value as a clean string key (e.g. 0.5 becomes "0.5", 0.25 becomes "0.25").
     *
     * @param beta the molar vapor fraction
     * @return formatted string key
     */
    private String formatBetaKey(double beta) {
        if (beta == (int) beta) {
            return String.valueOf((int) beta);
        }
        String s = String.valueOf(beta);
        // Remove trailing zeros but keep at least one decimal
        while (s.endsWith("0") && !s.endsWith(".0")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    /**
     * Estimate the initial temperature using Wilson correlation for a given system.
     *
     * @param sys the thermodynamic system to use
     * @param beta overall vapor fraction
     * @param pressure pressure in bara
     * @return estimated temperature in Kelvin
     */
    private double tempKWilsonForSystem(SystemInterface sys, double beta, double pressure) {
        int numberOfComponents = sys.getPhase(0).getNumberOfComponents();
        int lcIdx = 0;
        int hcIdx = 0;
        double minTc = 1e10;
        double maxTc = 0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (sys.getPhase(0).getComponent(i).getTC() > maxTc) {
                maxTc = sys.getPhase(0).getComponent(i).getTC();
                hcIdx = i;
            }
            if (sys.getPhase(0).getComponent(i).getTC() < minTc) {
                minTc = sys.getPhase(0).getComponent(i).getTC();
                lcIdx = i;
            }
        }
        int refIdx = beta <= 0.5 ? lcIdx : hcIdx;
        double refTc = sys.getPhase(0).getComponent(refIdx).getTC();
        double refPc = sys.getPhase(0).getComponent(refIdx).getPC();
        double refAc = sys.getPhase(0).getComponent(refIdx).getAcentricFactor();
        double lnPr = Math.log(pressure / refPc);
        double tEst = refTc * WILSON_CONST * (1 + refAc) / (WILSON_CONST * (1 + refAc) - lnPr);
        double tOld = 0;
        try {
            double[] kw = new double[numberOfComponents];
            for (int iter = 0; iter < MAX_WILSON_ITERATIONS; iter++) {
                double f = 0;
                double df = 0;
                for (int j = 0; j < numberOfComponents; j++) {
                    kw[j] = sys.getPhase(0).getComponent(j).getPC() / pressure * Math.exp(WILSON_CONST * (1.0 + sys.getPhase(0).getComponent(j).getAcentricFactor()) * (1.0 - sys.getPhase(0).getComponent(j).getTC() / tEst));
                }
                for (int j = 0; j < numberOfComponents; j++) {
                    double zj = sys.getPhase(0).getComponent(j).getz();
                    double tc = sys.getPhase(0).getComponent(j).getTC();
                    double ac = sys.getPhase(0).getComponent(j).getAcentricFactor();
                    if (beta < 0.5) {
                        f += zj * kw[j];
                        df += zj * kw[j] * WILSON_CONST * (1 + ac) * tc / (tEst * tEst);
                    } else {
                        f += zj / kw[j];
                        df -= zj / kw[j] * WILSON_CONST * (1 + ac) * tc / (tEst * tEst);
                    }
                }
                f -= 1.0;
                if (Math.abs(f / df) > 0.1 * tEst) {
                    tEst -= 0.001 * f / df;
                } else {
                    tEst -= f / df;
                }
                if (Math.abs(tEst - tOld) < 1e-5) {
                    return tEst;
                }
                tOld = tEst;
            }
        } catch (Exception ex) {
            lnPr = Math.log(pressure / refPc);
            tEst = refTc * WILSON_CONST * (1 + refAc) / (WILSON_CONST * (1 + refAc) - lnPr);
        }
        if (Double.isNaN(tEst) || Double.isInfinite(tEst)) {
            tEst = refTc * WILSON_CONST * (1 + refAc) / (WILSON_CONST * (1 + refAc) - Math.log(pressure / refPc));
        }
        return tEst;
    }

    public double[] getQualityBetaValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getQualityLine(double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void checkStabilityAlongEnvelope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int checkPhaseCount(double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getThreePhaseRegionT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getThreePhaseRegionP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Reset K-values on the system using the Wilson correlation at the configured low pressure. Called before the restart
     * pass to ensure fresh initial estimates after a crash.
     */
    private void resetKValuesWithWilson() {
        double restartTemp = tempKWilson(phaseFraction, lowPres);
        if (Double.isNaN(restartTemp)) {
            restartTemp = system.getPhase(0).getComponent(speceq).getTC() - 20.0;
        }
        for (int ic = 0; ic < system.getPhase(0).getNumberOfComponents(); ic++) {
            double Kwil = system.getPhase(0).getComponent(ic).getPC() / lowPres * Math.exp(WILSON_CONST * (1.0 + system.getPhase(0).getComponent(ic).getAcentricFactor()) * (1.0 - system.getPhase(0).getComponent(ic).getTC() / restartTemp));
            system.getPhase(0).getComponent(ic).setK(Kwil);
            system.getPhase(1).getComponent(ic).setK(Kwil);
        }
    }

    /**
     * Insert a NaN sentinel into every per-point list so that plotting libraries render the dew and bubble curves as
     * disjoint polylines across branch transitions (primary-to-restart pass and critical-point crossings). Without this
     * break plotters draw a spurious straight line across the two-phase region.
     */
    private void addBranchBreak() {
        dewPointTemperatures.add(Double.NaN);
        dewPointPressures.add(Double.NaN);
        dewPointEnthalpies.add(Double.NaN);
        dewPointDensities.add(Double.NaN);
        dewPointEntropies.add(Double.NaN);
        bubblePointTemperatures.add(Double.NaN);
        bubblePointPressures.add(Double.NaN);
        bubblePointEnthalpies.add(Double.NaN);
        bubblePointDensities.add(Double.NaN);
        bubblePointEntropies.add(Double.NaN);
    }

    /**
     * Convert all ArrayList results to primitive arrays for efficient access via get(), and build the structured
     * per-branch segment list.
     */
    private void buildOutputArrays() {
        dewTempArray = toDoubleArray(dewPointTemperatures);
        dewPresArray = toDoubleArray(dewPointPressures);
        dewEnthalpyArray = toDoubleArray(dewPointEnthalpies);
        dewDensityArray = toDoubleArray(dewPointDensities);
        dewEntropyArray = toDoubleArray(dewPointEntropies);
        bubTempArray = toDoubleArray(bubblePointTemperatures);
        bubPresArray = toDoubleArray(bubblePointPressures);
        bubEnthalpyArray = toDoubleArray(bubblePointEnthalpies);
        bubDensityArray = toDoubleArray(bubblePointDensities);
        bubEntropyArray = toDoubleArray(bubblePointEntropies);
        // Re-break each branch wherever consecutive points jump much further than a single
        // continuation step can travel. The tracer already inserts NaN sentinels at
        // critical-point crossings and restart passes, but a disjoint sub-branch (e.g. a
        // near-critical segment separated from the low-pressure tail) can still leave two far
        // apart points adjacent in the same list; without a break a plotter draws a straight
        // chord across the gap. Inserting NaN here makes get()/getSegments() robust regardless
        // of how the caller renders the curve.
        insertJumpBreaks();
        segments = buildSegments();
    }

    /**
     * Insert NaN break sentinels into both branches wherever consecutive non-NaN points are separated by more than
     * {@link #JUMP_BREAK_FACTOR} times the maximum continuation step. This guarantees that disjoint sub-branches are
     * rendered as separate polylines even when the tracer stored them adjacently in the same list.
     */
    private void insertJumpBreaks() {
        double dTbreak = JUMP_BREAK_FACTOR * dTmax;
        double dPbreak = JUMP_BREAK_FACTOR * dPmax;
        double[][] dew = insertJumpBreaks(dTbreak, dPbreak, dewTempArray, dewPresArray, dewEnthalpyArray, dewDensityArray, dewEntropyArray);
        dewTempArray = dew[0];
        dewPresArray = dew[1];
        dewEnthalpyArray = dew[2];
        dewDensityArray = dew[3];
        dewEntropyArray = dew[4];
        double[][] bub = insertJumpBreaks(dTbreak, dPbreak, bubTempArray, bubPresArray, bubEnthalpyArray, bubDensityArray, bubEntropyArray);
        bubTempArray = bub[0];
        bubPresArray = bub[1];
        bubEnthalpyArray = bub[2];
        bubDensityArray = bub[3];
        bubEntropyArray = bub[4];
    }

    /**
     * Copy a single branch's parallel arrays, inserting a NaN sentinel into every array at the same index wherever the
     * temperature or pressure step between two consecutive non-NaN points exceeds the supplied thresholds.
     *
     * @param dTbreak temperature jump (K) above which a break is inserted
     * @param dPbreak pressure jump (bara) above which a break is inserted
     * @param T temperatures (may already contain NaN sentinels)
     * @param P pressures, same length as T
     * @param H mass enthalpies, same length as T
     * @param D mass densities, same length as T
     * @param S mass entropies, same length as T
     * @return five new arrays {T, P, H, D, S} with NaN breaks inserted at large discontinuities
     */
    private double[][] insertJumpBreaks(double dTbreak, double dPbreak, double[] T, double[] P, double[] H, double[] D, double[] S) {
        int n = T.length;
        ArrayList<Double> oT = new ArrayList<Double>(n);
        ArrayList<Double> oP = new ArrayList<Double>(n);
        ArrayList<Double> oH = new ArrayList<Double>(n);
        ArrayList<Double> oD = new ArrayList<Double>(n);
        ArrayList<Double> oS = new ArrayList<Double>(n);
        for (int i = 0; i < n; i++) {
            if (i > 0 && !Double.isNaN(T[i]) && !Double.isNaN(T[i - 1]) && (Math.abs(T[i] - T[i - 1]) > dTbreak || Math.abs(P[i] - P[i - 1]) > dPbreak)) {
                oT.add(Double.NaN);
                oP.add(Double.NaN);
                oH.add(Double.NaN);
                oD.add(Double.NaN);
                oS.add(Double.NaN);
            }
            oT.add(T[i]);
            oP.add(P[i]);
            oH.add(H[i]);
            oD.add(D[i]);
            oS.add(S[i]);
        }
        return new double[][] { toDoubleArray(oT), toDoubleArray(oP), toDoubleArray(oH), toDoubleArray(oD), toDoubleArray(oS) };
    }

    /**
     * Split the NaN-delimited per-point arrays into contiguous branch segments.
     *
     * @return unmodifiable list of dew and bubble segments in the order they were traced
     */
    private List<EnvelopeSegment> buildSegments() {
        ArrayList<EnvelopeSegment> out = new ArrayList<EnvelopeSegment>();
        extractSegmentsInto(out, EnvelopeSegment.PhaseType.DEW, dewTempArray, dewPresArray, dewEnthalpyArray, dewDensityArray, dewEntropyArray);
        extractSegmentsInto(out, EnvelopeSegment.PhaseType.BUBBLE, bubTempArray, bubPresArray, bubEnthalpyArray, bubDensityArray, bubEntropyArray);
        return Collections.unmodifiableList(out);
    }

    /**
     * Append every contiguous non-NaN run of a flat branch array as a segment.
     *
     * @param out list to append to
     * @param type phase type for the segments being extracted
     * @param T temperatures (possibly containing NaN break sentinels)
     * @param P pressures, same length as T
     * @param H mass enthalpies, same length as T
     * @param D mass densities, same length as T
     * @param S mass entropies, same length as T
     */
    private static void extractSegmentsInto(ArrayList<EnvelopeSegment> out, EnvelopeSegment.PhaseType type, double[] T, double[] P, double[] H, double[] D, double[] S) {
        int i = 0;
        int n = T.length;
        while (i < n) {
            // skip leading NaN sentinels
            while (i < n && Double.isNaN(T[i])) {
                i++;
            }
            int start = i;
            while (i < n && !Double.isNaN(T[i])) {
                i++;
            }
            int len = i - start;
            if (len <= 0) {
                continue;
            }
            double[] segT = new double[len];
            double[] segP = new double[len];
            double[] segH = new double[len];
            double[] segD = new double[len];
            double[] segS = new double[len];
            System.arraycopy(T, start, segT, 0, len);
            System.arraycopy(P, start, segP, 0, len);
            System.arraycopy(H, start, segH, 0, len);
            System.arraycopy(D, start, segD, 0, len);
            System.arraycopy(S, start, segS, 0, len);
            out.add(new EnvelopeSegment(type, segT, segP, segH, segD, segS));
        }
    }

    /**
     * Convert an ArrayList of Double to a primitive double array.
     *
     * @param list the list to convert
     * @return primitive double array
     */
    private double[] toDoubleArray(ArrayList<Double> list) {
        double[] result = new double[list.size()];
        for (int i = 0; i < list.size(); i++) {
            result[i] = list.get(i).doubleValue();
        }
        return result;
    }

    /**
     * Estimate the initial temperature using the Wilson correlation.
     *
     * <p>
     * Iteratively solves for the temperature at which the Wilson K-value correlation satisfies the Rachford-Rice equation
     * for the given phase fraction and pressure.
     * </p>
     *
     * @param beta overall vapor fraction
     * @param P pressure in bara
     * @return estimated temperature in Kelvin
     */
    private double tempKWilson(double beta, double P) {
        int numberOfComponents = system.getPhase(0).getNumberOfComponents();
        int lc = 0;
        int hc = 0;
        double min = 1e10;
        double max = 0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (system.getPhase(0).getComponent(i).getTC() > max) {
                max = system.getPhase(0).getComponent(i).getTC();
                hc = i;
            }
            if (system.getPhase(0).getComponent(i).getTC() < min) {
                min = system.getPhase(0).getComponent(i).getTC();
                lc = i;
            }
        }
        double initTc;
        double initPc;
        double initAc;
        if (beta <= 0.5) {
            initTc = system.getPhase(0).getComponent(lc).getTC();
            initPc = system.getPhase(0).getComponent(lc).getPC();
            initAc = system.getPhase(0).getComponent(lc).getAcentricFactor();
        } else {
            initTc = system.getPhase(0).getComponent(hc).getTC();
            initPc = system.getPhase(0).getComponent(hc).getPC();
            initAc = system.getPhase(0).getComponent(hc).getAcentricFactor();
        }
        double lnPratio = Math.log(P / initPc);
        double Tstart = initTc * WILSON_CONST * (1 + initAc) / (WILSON_CONST * (1 + initAc) - lnPratio);
        double Tstartold = 0;
        try {
            double[] Kwil = new double[numberOfComponents];
            for (int i = 0; i < MAX_WILSON_ITERATIONS; i++) {
                double initT = 0;
                double dinitT = 0;
                for (int j = 0; j < numberOfComponents; j++) {
                    Kwil[j] = system.getPhase(0).getComponent(j).getPC() / P * Math.exp(WILSON_CONST * (1.0 + system.getPhase(0).getComponent(j).getAcentricFactor()) * (1.0 - system.getPhase(0).getComponent(j).getTC() / Tstart));
                }
                for (int j = 0; j < numberOfComponents; j++) {
                    if (beta < 0.5) {
                        initT += system.getPhase(0).getComponent(j).getz() * Kwil[j];
                        dinitT += system.getPhase(0).getComponent(j).getz() * Kwil[j] * WILSON_CONST * (1 + system.getPhase(0).getComponent(j).getAcentricFactor()) * system.getPhase(0).getComponent(j).getTC() / (Tstart * Tstart);
                    } else {
                        initT += system.getPhase(0).getComponent(j).getz() / Kwil[j];
                        dinitT -= system.getPhase(0).getComponent(j).getz() / Kwil[j] * WILSON_CONST * (1 + system.getPhase(0).getComponent(j).getAcentricFactor()) * system.getPhase(0).getComponent(j).getTC() / (Tstart * Tstart);
                    }
                }
                initT -= 1.0;
                if (Math.abs(initT / dinitT) > 0.1 * Tstart) {
                    Tstart -= 0.001 * initT / dinitT;
                } else {
                    Tstart -= initT / dinitT;
                }
                if (Math.abs(Tstart - Tstartold) < 1e-5) {
                    return Tstart;
                }
                Tstartold = Tstart;
            }
        } catch (Exception ex) {
            lnPratio = Math.log(P / initPc);
            Tstart = initTc * WILSON_CONST * (1 + initAc) / (WILSON_CONST * (1 + initAc) - lnPratio);
        }
        if (Double.isNaN(Tstart) || Double.isInfinite(Tstart)) {
            lnPratio = Math.log(P / initPc);
            Tstart = initTc * WILSON_CONST * (1 + initAc) / (WILSON_CONST * (1 + initAc) - lnPratio);
        }
        return Tstart;
    }

    // ==================== Configuration setters ====================
    public void setMaxPressure(double maxPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinPressure(double minPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDTmax(double dTmax) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDPmax(double dPmax) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Result getters ====================
    public double[] getDewPointTemperatures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getDewPointPressures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getBubblePointTemperatures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getBubblePointPressures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getCricondenTherm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getCricondenBar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCriticalTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCriticalPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== OperationInterface implementation ====================
    @Override
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getPoints(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<EnvelopeSegment> getSegments() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] get(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
