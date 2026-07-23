/*
 * MultiStreamHeatExchanger2.java
 *
 * Created on [Date]
 */
package neqsim.process.equipment.heatexchanger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.util.monitor.MultiStreamHeatExchanger2Response;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

// ================================================================
// ---- UNIT INITIATION ----
// ================================================================
/**
 * MultiStreamHeatExchanger2 class.
 *
 * @author esol
 */
public class MultiStreamHeatExchanger2 extends Heater implements MultiStreamHeatExchangerInterface {

    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(MultiStreamHeatExchanger2.class);

    SystemInterface thermoSystem;

    private double tolerance = 1e-3;

    private int maxIterations = 1000;

    private double jacobiDelta = 1e-4;

    /**
     * Message used when the Jacobian is singular.
     */
    private static final String SINGULAR_JACOBIAN_MSG = "Jacobian determinant is zero";

    private final double extremeEnergy = 0.3;

    private final double extremeUA = 2.0;

    private final int extremeAttempts = 1000;

    private List<Double> prevOutletTemps = null;

    private int stallCounter = 0;

    private final int stallLimit = 50;

    private double localRange = 5.0;

    private double damping = 1.0;

    private Double approachTemperature = 5.0;

    private Double UA = null;

    private double hotLoad;

    private double coldLoad;

    private java.util.Map<String, java.util.List<java.util.Map<String, Object>>> compositeCurvePoints = new java.util.HashMap<>();

    private List<Double> hInlet = new ArrayList<>();

    private List<SystemInterface> fluidInlet = new ArrayList<>();

    private List<Double> allLoad = new ArrayList<>();

    private List<Double> hotTempAll = new ArrayList<>();

    private List<Double> coldTempAll = new ArrayList<>();

    private List<Double> tempDiff = new ArrayList<>();

    private List<StreamInterface> inStreams = new ArrayList<>();

    private List<StreamInterface> outStreams = new ArrayList<>();

    private List<String> streamTypes = new ArrayList<>();

    private List<Double> inletTemps = new ArrayList<>();

    private List<Double> outletTemps = new ArrayList<>();

    private List<Boolean> unknownOutlets = new ArrayList<>();

    private List<Double> pressures = new ArrayList<>();

    private List<Double> massFlows = new ArrayList<>();

    private List<Double> streamLoads = new ArrayList<>();

    /**
     * Constructor for MultiStreamHeatExchanger2.
     *
     * @param name Name of the heat exchanger
     */
    public MultiStreamHeatExchanger2(String name) {
        super(name);
    }

    @Override
    public void addInStream(StreamInterface inStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addInStreamMSHE(StreamInterface inStream, String streamType, Double outletTemp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void addStreamState(StreamInterface inStream, String streamType, Double outletTemp) {
        this.inStreams.add(inStream);
        StreamInterface outStream = inStream.clone();
        outStreams.add(outStream);
        streamTypes.add(streamType);
        inletTemps.add(inStream.getFluid().getTemperature("C"));
        outletTemps.add(outletTemp);
        unknownOutlets.add(outletTemp == null);
        pressures.add(inStream.getFluid().getPressure("bara"));
        massFlows.add(inStream.getFlowRate("kg/sec"));
        streamLoads.add(0.0);
    }

    private void updateStreamState(int index, StreamInterface inStream) {
        if (index < 0 || index >= inStreams.size()) {
            throw new IndexOutOfBoundsException("Stream index out of bounds.");
        }
        this.inStreams.set(index, inStream);
        StreamInterface outStream = inStream.clone();
        outStreams.set(index, outStream);
        inletTemps.set(index, inStream.getFluid().getTemperature("C"));
        pressures.set(index, inStream.getFluid().getPressure("bara"));
        massFlows.set(index, inStream.getFlowRate("kg/sec"));
        streamLoads.set(index, 0.0);
    }

    public void setTemperatureApproach(double temperatureApproach) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setUAvalue(double UAvalue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================
    // ---- RUN SOLVER SELECTION ----
    // ================================================================
    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================
    // ---- ONE UNKNOWN ----
    // ================================================================
    public void oneUnknown() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double[] residualFunctionOneUnknown() {
        return new double[] { energyDiff() };
    }

    private double[][] numericalJacobiOneUnknown(List<Integer> unknownIndices) {
        List<Double> baseTemps = new ArrayList<>();
        for (int idx : unknownIndices) {
            baseTemps.add(outletTemps.get(idx));
        }
        double[] baseResiduals = residualFunctionOneUnknown();
        List<double[]> J = new ArrayList<>();
        for (int i = 0; i < unknownIndices.size(); i++) {
            int idx = unknownIndices.get(i);
            outletTemps.set(idx, baseTemps.get(i) + jacobiDelta);
            double[] perturbed = residualFunctionOneUnknown();
            double[] column = new double[1];
            column[0] = (perturbed[0] - baseResiduals[0]) / jacobiDelta;
            J.add(column);
            outletTemps.set(idx, baseTemps.get(i));
        }
        // Transpose manually
        double[][] jacobian = new double[1][J.size()];
        for (int i = 0; i < J.size(); i++) {
            jacobian[0][i] = J.get(i)[0];
        }
        return jacobian;
    }

    private double[] linearSystemOneUnknown(double[][] A, double[] b) {
        if (Math.abs(A[0][0]) < 1e-12) {
            throw new ArithmeticException(SINGULAR_JACOBIAN_MSG);
        }
        return new double[] { b[0] / A[0][0] };
    }

    // ================================================================
    // ---- TWO UNKNOWN ----
    // ================================================================
    public void twoUnknowns() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double[] residualFunctionTwoUnknowns() {
        return new double[] { energyDiff(), pinch() - approachTemperature };
    }

    private double[][] numericalJacobiTwoUnknowns(List<Integer> unknownIndices) {
        double[] baseTemps = new double[2];
        for (int i = 0; i < 2; i++) {
            baseTemps[i] = outletTemps.get(unknownIndices.get(i));
        }
        double[] baseResiduals = residualFunctionTwoUnknowns();
        double[][] J = new double[2][2];
        for (int i = 0; i < 2; i++) {
            int idx = unknownIndices.get(i);
            outletTemps.set(idx, baseTemps[i] + jacobiDelta);
            double[] perturbed = residualFunctionTwoUnknowns();
            for (int j = 0; j < 2; j++) {
                J[j][i] = (perturbed[j] - baseResiduals[j]) / jacobiDelta;
            }
            outletTemps.set(idx, baseTemps[i]);
        }
        return J;
    }

    private double[] linearSystemTwoUnknowns(double[][] A, double[] b) {
        double det = A[0][0] * A[1][1] - A[0][1] * A[1][0];
        if (Math.abs(det) < 1e-12) {
            // Add a small regularisation to the diagonal to avoid singular matrices
            double eps = 1e-8;
            A[0][0] += eps;
            A[1][1] += eps;
            det = A[0][0] * A[1][1] - A[0][1] * A[1][0];
            if (Math.abs(det) < 1e-12) {
                throw new ArithmeticException("Jacobian determinant is zero");
            }
        }
        double dx = b[0] * A[1][1] - b[1] * A[0][1];
        double dy = A[0][0] * b[1] - A[1][0] * b[0];
        return new double[] { dx / det, dy / det };
    }

    // ================================================================
    // ---- THREE UNKNOWN ----
    // ================================================================
    public void threeUnknowns() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double[] residualFunctionThreeUnknowns() {
        return new double[] { energyDiff(), pinch() - approachTemperature, calculateUA() - UA };
    }

    private double[][] numericalJacobiThreeUnknowns(List<Integer> unknownIndices) {
        double[] baseTemps = new double[3];
        for (int i = 0; i < 3; i++) {
            baseTemps[i] = outletTemps.get(unknownIndices.get(i));
        }
        double[] baseResiduals = residualFunctionThreeUnknowns();
        double[][] J = new double[3][3];
        for (int i = 0; i < 3; i++) {
            int idx = unknownIndices.get(i);
            outletTemps.set(idx, baseTemps[i] + jacobiDelta);
            double[] perturbed = residualFunctionThreeUnknowns();
            for (int j = 0; j < 3; j++) {
                J[j][i] = (perturbed[j] - baseResiduals[j]) / jacobiDelta;
            }
            outletTemps.set(idx, baseTemps[i]);
        }
        return J;
    }

    private double[] linearSystemThreeUnknowns(double[][] A, double[] b) {
        double D = A[0][0] * (A[1][1] * A[2][2] - A[1][2] * A[2][1]) - A[0][1] * (A[1][0] * A[2][2] - A[1][2] * A[2][0]) + A[0][2] * (A[1][0] * A[2][1] - A[1][1] * A[2][0]);
        if (Math.abs(D) < 1e-12) {
            throw new ArithmeticException(SINGULAR_JACOBIAN_MSG);
        }
        double Dx = b[0] * (A[1][1] * A[2][2] - A[1][2] * A[2][1]) - A[0][1] * (b[1] * A[2][2] - A[1][2] * b[2]) + A[0][2] * (b[1] * A[2][1] - A[1][1] * b[2]);
        double Dy = A[0][0] * (b[1] * A[2][2] - A[1][2] * b[2]) - b[0] * (A[1][0] * A[2][2] - A[1][2] * A[2][0]) + A[0][2] * (A[1][0] * b[2] - b[1] * A[2][0]);
        double Dz = A[0][0] * (A[1][1] * b[2] - b[1] * A[2][1]) - A[0][1] * (A[1][0] * b[2] - b[1] * A[2][0]) + b[0] * (A[1][0] * A[2][1] - A[1][1] * A[2][0]);
        return new double[] { Dx / D, Dy / D, Dz / D };
    }

    // ================================================================
    // ---- KEY METHODS ----
    // ================================================================
    public double energyDiff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double pinch() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateUA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================
    // ---- METHODS ----
    // ================================================================
    private double enthalpyTPFlash(int index, double pressure, double temperature) {
        SystemInterface thermoSystem = fluidInlet.get(index);
        thermoSystem.setPressure(pressure, "bara");
        thermoSystem.setTemperature(temperature, "C");
        ThermodynamicOperations testOps = new ThermodynamicOperations(thermoSystem);
        testOps.TPflash();
        thermoSystem.initThermoProperties();
        return thermoSystem.getEnthalpy("kJ/kg");
    }

    public java.util.Map<String, java.util.List<java.util.Map<String, Object>>> compositeCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double initializeOutletGuess(int i) {
        String type = streamTypes.get(i);
        double inletTemp = inletTemps.get(i);
        if ("hot".equals(type)) {
            return inletTemp - approachTemperature;
        } else {
            return inletTemp + approachTemperature;
        }
    }

    private double intervalLoad(int i, double tempStart, double tempEnd) {
        double deltaT = Math.abs(tempEnd - tempStart);
        double fullDeltaT = Math.abs(inletTemps.get(i) - outletTemps.get(i));
        if (fullDeltaT < 1e-8) {
            return 0.0;
        }
        double interpolationFactor = deltaT / fullDeltaT;
        return Math.abs(streamLoads.get(i) * interpolationFactor);
    }

    private double calculateIntervalTemp(double loadStart, double targetLoad, double loadEnd, double tempStart, double tempEnd) {
        double factor = Math.abs(targetLoad - loadStart) / Math.abs(loadEnd - loadStart);
        return tempStart + (tempEnd - tempStart) * factor;
    }

    private double interpolateTemperature(List<Map<String, Object>> points, double load) {
        List<Map<String, Object>> below = new ArrayList<>();
        List<Map<String, Object>> above = new ArrayList<>();
        for (Map<String, Object> point : points) {
            double l = (Double) point.get("load");
            if (l < load) {
                below.add(point);
            }
            if (l > load) {
                above.add(point);
            }
        }
        if (below.isEmpty()) {
            return (Double) above.get(0).get("temperature");
        }
        if (above.isEmpty()) {
            return (Double) below.get(below.size() - 1).get("temperature");
        }
        double lo = (Double) below.get(below.size() - 1).get("load");
        double hi = (Double) above.get(0).get("load");
        double tLo = (Double) below.get(below.size() - 1).get("temperature");
        double tHi = (Double) above.get(0).get("temperature");
        return calculateIntervalTemp(lo, load, hi, tLo, tHi);
    }

    private void resetOfExtremesAndStalls(List<Integer> unknownIndices, boolean localMin, boolean UATest) {
        int attempt = 0;
        List<String> msgs = new ArrayList<>();
        while (attempt < extremeAttempts) {
            attempt++;
            msgs.clear();
            boolean directionOk = true;
            boolean energyOk = true;
            boolean heatFeasible = true;
            // 1. Check stream direction
            for (int i : unknownIndices) {
                double inT = inletTemps.get(i);
                double outT = outletTemps.get(i);
                String type = streamTypes.get(i);
                if (type.equals("hot") && outT >= inT) {
                    directionOk = false;
                    msgs.add("hot outlet ≥ inlet");
                } else if (type.equals("cold") && outT <= inT) {
                    directionOk = false;
                    msgs.add("cold outlet ≤ inlet");
                }
            }
            // 2. Energy balance check (only if direction is OK)
            if (directionOk) {
                try {
                    // may throw
                    energyDiff();
                    double imbalance = Math.abs(hotLoad / coldLoad);
                    energyOk = (1 - extremeEnergy) <= imbalance && imbalance <= (1 + extremeEnergy);
                    if (!energyOk) {
                        msgs.add(String.format("energy ratio = %.3f", imbalance));
                    }
                } catch (Exception e) {
                    energyOk = false;
                    msgs.add("energyDiff() raised " + e.getClass().getSimpleName());
                }
            } else {
                energyOk = false;
            }
            // 3. LMTD / pinch check (only if previous two are OK)
            if (directionOk && energyOk) {
                pinch();
                for (int i = 1; i < allLoad.size(); i++) {
                    double dT1 = hotTempAll.get(i - 1) - coldTempAll.get(i - 1);
                    double dT2 = hotTempAll.get(i) - coldTempAll.get(i);
                    if (dT1 <= tolerance || dT2 <= tolerance) {
                        heatFeasible = false;
                        msgs.add(String.format("segment %d: ΔT1=%.2f °C, ΔT2=%.2f °C (must be > 0)", i, dT1, dT2));
                    }
                }
            } else {
                heatFeasible = false;
            }
            // 4. UA check (only if everything else is OK)
            boolean uaOk = true;
            if (UATest && directionOk && energyOk && heatFeasible) {
                double uaVal = calculateUA();
                double uaTol = UA * extremeUA;
                uaOk = Math.abs(uaVal - UA) < uaTol;
                if (!uaOk) {
                    msgs.add(String.format("UA = %.2f (target %.2f ± %.2f)", uaVal, UA, uaTol));
                }
            } else {
                uaOk = false;
            }
            // 5. Final condition
            if (directionOk && energyOk && heatFeasible && (!UATest || uaOk) && !localMin) {
                logger.debug("✓ No reset on attempt " + attempt);
                logger.debug("With Streams " + outletTemps);
                // once triggered, don't persist
                localMin = false;
                return;
            } else {
                logger.debug("✗ reset on attempt " + attempt + ": " + String.join("; ", msgs));
                // Randomize outlet temps within physical bounds
                double hottestHot = Collections.max(inletTemps);
                double coldestCold = Collections.min(inletTemps);
                for (int idx : unknownIndices) {
                    double inlet = inletTemps.get(idx);
                    double lower;
                    double upper;
                    String type = streamTypes.get(idx);
                    if (type.equals("hot")) {
                        lower = coldestCold + approachTemperature;
                        upper = inlet;
                    } else {
                        lower = inlet;
                        upper = hottestHot - approachTemperature;
                    }
                    double guess = lower + Math.random() * (upper - lower);
                    outletTemps.set(idx, guess);
                }
                logger.debug("Outlet temps before solving: " + outletTemps);
                logger.debug("Unknown flags: " + unknownOutlets);
            }
        }
        // If all attempts fail
        throw new RuntimeException("resetOfExtremes: gave up after " + extremeAttempts + " attempts - last issues: " + String.join("; ", msgs));
    }

    private boolean stallDetection(List<Integer> unknownIndices) {
        if (prevOutletTemps != null) {
            double maxDelta = 0.0;
            for (int i = 0; i < unknownIndices.size(); i++) {
                int idx = unknownIndices.get(i);
                double delta = Math.abs(outletTemps.get(idx) - prevOutletTemps.get(i));
                if (delta > maxDelta) {
                    maxDelta = delta;
                }
            }
            if (maxDelta <= localRange) {
                stallCounter++;
            } else {
                stallCounter = 0;
            }
            if (stallCounter >= stallLimit) {
                logger.warn("Local Minimum Detected! Stall counter reached limit.");
                stallCounter = 0;
                return true;
            }
        }
        // Update previous outlet temperatures
        prevOutletTemps = new ArrayList<>();
        for (int idx : unknownIndices) {
            prevOutletTemps.add(outletTemps.get(idx));
        }
        return false;
    }

    // ================================================================
    // ---- OUTPUT METHODS ----
    // ================================================================
    public Map<String, List<Map<String, Object>>> getCompositeCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperatureApproach() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getOutStream(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================
    // ---- STREAM ACCESS METHODS ----
    // ================================================================
    @Override
    public StreamInterface getInStream(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInTemperature(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOutTemperature(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runConditionAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGuessOutTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setGuessOutTemperature(double temp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setGuessOutTemperature(double temp, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFlowArrangement(String arrangement) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getFlowArrangement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setThermalEffectiveness(double effectiveness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getThermalEffectiveness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHotColdDutyBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHotColdDutyBalance(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcThermalEffectiveness(double NTU, double Cr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setUseDeltaT(boolean use) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFeedStream(int index, StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDeltaT(double dT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDeltaT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getUAvalue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson(ReportConfig cfg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
