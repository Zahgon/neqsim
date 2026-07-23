package neqsim.process.equipment.compressor;

import java.util.ArrayList;
import java.util.Arrays;
import org.apache.commons.math3.analysis.interpolation.SplineInterpolator;
import org.apache.commons.math3.analysis.polynomials.PolynomialFunction;
import org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.Stream;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * CompressorChartAlternativeMapLookup class. This class is an implementation of the compressor chart class that uses
 * Fan laws and "double" interpolation to navigate the compressor map (as opposed to the standard class using reduced
 * variables according to Fan laws).
 *
 * <p>
 * The class provides methods to add compressor curves, set reference conditions, and calculate polytropic head and
 * efficiency based on flow and speed. It also includes methods to check surge and stone wall conditions.
 * </p>
 *
 * <p>
 * The main method demonstrates the usage of the class by creating a test fluid, setting up a compressor, and running a
 * process system.
 * </p>
 *
 * <p>
 * The class implements the CompressorChartInterface and is Serializable.
 * </p>
 *
 * <p>
 * Fields:
 * </p>
 * <ul>
 * <li>serialVersionUID: A unique identifier for serialization.</li>
 * <li>logger: Logger instance for logging.</li>
 * <li>chartValues: List of compressor curves.</li>
 * <li>chartSpeeds: List of chart speeds.</li>
 * <li>surgeCurve: Surge curve instance.</li>
 * <li>stoneWallCurve: Stone wall curve instance.</li>
 * <li>isSurge: Flag indicating if the compressor is in surge condition.</li>
 * <li>isStoneWall: Flag indicating if the compressor is in stone wall condition.</li>
 * <li>refMW: Reference molecular weight.</li>
 * <li>headUnit: Unit of the head (default is "meter").</li>
 * <li>useCompressorChart: Flag indicating if the compressor chart is used.</li>
 * <li>refTemperature: Reference temperature.</li>
 * <li>refPressure: Reference pressure.</li>
 * <li>referenceSpeed: Reference speed (default is 1000.0).</li>
 * <li>refZ: Reference compressibility factor.</li>
 * <li>useRealKappa: Flag indicating if real kappa is used.</li>
 * <li>chartConditions: Array of chart conditions.</li>
 * <li>reducedHeadFitter: Weighted observed points for reduced head fitting.</li>
 * <li>reducedFlowFitter: Weighted observed points for reduced flow fitting.</li>
 * <li>fanLawCorrectionFitter: Weighted observed points for fan law correction fitting.</li>
 * <li>reducedPolytropicEfficiencyFitter: Weighted observed points for reduced polytropic efficiency fitting.</li>
 * <li>reducedHeadFitterFunc: Polynomial function for reduced head fitting.</li>
 * <li>reducedPolytropicEfficiencyFunc: Polynomial function for reduced polytropic efficiency fitting.</li>
 * <li>fanLawCorrectionFunc: Polynomial function for fan law correction fitting.</li>
 * <li>gearRatio: Gear ratio (default is 1.0).</li>
 * </ul>
 *
 * <p>
 * Methods:
 * </p>
 * <ul>
 * <li>addCurve: Adds a compressor curve.</li>
 * <li>setCurves: Sets multiple compressor curves.</li>
 * <li>getClosestRefSpeeds: Gets the closest reference speeds to a given speed.</li>
 * <li>getPolytropicHead: Calculates the polytropic head based on flow and speed.</li>
 * <li>getPolytropicEfficiency: Calculates the polytropic efficiency based on flow and speed.</li>
 * <li>addSurgeCurve: Adds a surge curve.</li>
 * <li>getCurveAtRefSpeed: Gets the compressor curve at a given reference speed.</li>
 * <li>getGearRatio: Gets the gear ratio.</li>
 * <li>setGearRatio: Sets the gear ratio.</li>
 * <li>polytropicEfficiency: Calculates the polytropic efficiency (returns a constant value of 100.0).</li>
 * <li>getSpeed: Calculates the speed based on flow and head.</li>
 * <li>checkSurge1: Checks if the compressor is in surge condition (method 1).</li>
 * <li>checkSurge2: Checks if the compressor is in surge condition (method 2).</li>
 * <li>checkStoneWall: Checks if the compressor is in stone wall condition.</li>
 * <li>setReferenceConditions: Sets the reference conditions.</li>
 * <li>getSurgeCurve: Gets the surge curve.</li>
 * <li>setSurgeCurve: Sets the surge curve.</li>
 * <li>getStoneWallCurve: Gets the stone wall curve.</li>
 * <li>setStoneWallCurve: Sets the stone wall curve.</li>
 * <li>main: Main method demonstrating the usage of the class.</li>
 * <li>isUseCompressorChart: Checks if the compressor chart is used.</li>
 * <li>setUseCompressorChart: Sets the flag indicating if the compressor chart is used.</li>
 * <li>getHeadUnit: Gets the unit of the head.</li>
 * <li>setHeadUnit: Sets the unit of the head.</li>
 * <li>useRealKappa: Checks if real kappa is used.</li>
 * <li>setUseRealKappa: Sets the flag indicating if real kappa is used.</li>
 * <li>bisect_left: Helper method for binary search (overloaded).</li>
 * <li>plot: Placeholder method for plotting (not implemented).</li>
 * <li>getFlow: Placeholder method for getting flow (not implemented).</li>
 * </ul>
 *
 * <p>
 * Exceptions:
 * </p>
 * <ul>
 * <li>RuntimeException: Thrown for invalid input or unsupported head unit value.</li>
 * </ul>
 *
 * @see neqsim.process.equipment.compressor.CompressorChartInterface
 * @see java.io.Serializable
 * @see org.apache.commons.math3.analysis.interpolation.SplineInterpolator
 * @see org.apache.commons.math3.analysis.polynomials.PolynomialFunction
 * @see org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction
 * @see org.apache.commons.math3.fitting.WeightedObservedPoints
 * @see org.apache.logging.log4j.LogManager
 * @see org.apache.logging.log4j.Logger
 * @see neqsim.process.equipment.stream.Stream
 * @see neqsim.thermo.system.SystemInterface
 * @see neqsim.thermo.system.SystemSrkEos
 */
public class CompressorChartAlternativeMapLookup extends CompressorChart {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(CompressorChart.class);

    boolean isSurge = false;

    boolean isStoneWall = false;

    double refMW;

    private String headUnit = "meter";

    private boolean useCompressorChart = false;

    double refTemperature;

    double refPressure;

    double referenceSpeed = 1000.0;

    double refZ;

    private boolean useRealKappa = false;

    double[] chartConditions = null;

    PolynomialFunction reducedHeadFitterFunc = null;

    PolynomialFunction reducedPolytropicEfficiencyFunc = null;

    PolynomialFunction fanLawCorrectionFunc = null;

    double gearRatio = 1.0;

    /**
     * Constructor for CompressorChartAlternativeMapLookup.
     */
    public CompressorChartAlternativeMapLookup() {
    }

    @Override
    public void addCurve(double speed, double[] flow, double[] head, double[] polytropicEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addCurve(double speed, double[] flow, double[] head, double[] flowPolytropicEfficiency, double[] polytropicEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCurves(double[] chartConditions, double[] speed, double[][] flow, double[][] head, double[][] polyEff) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCurves(double[] chartConditions, double[] speed, double[][] flow, double[][] head, double[][] flowPolyEff, double[][] polyEff) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ArrayList<Double> getClosestRefSpeeds(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPolytropicHead(double flow, double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPolytropicEfficiency(double flow, double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addSurgeCurve(double[] flow, double[] head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CompressorCurve getCurveAtRefSpeed(double refSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGearRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGearRatio(double GR) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double polytropicEfficiency(double flow, double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getSpeed(double flow, double head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSpeedValue(double flow, double head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean checkSurge1(double flow, double head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean checkSurge2(double flow, double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean checkStoneWall(double flow, double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setReferenceConditions(double refMW, double refTemperature, double refPressure, double refZ) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SafeSplineSurgeCurve getSurgeCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSurgeCurve(SafeSplineSurgeCurve surgeCurve) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StoneWallCurve getStoneWallCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setStoneWallCurve(StoneWallCurve stoneWallCurve) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isUseCompressorChart() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setUseCompressorChart(boolean useCompressorChart) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getHeadUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHeadUnit(String headUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean useRealKappa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setUseRealKappa(boolean useRealKappa) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static int bisect_left(Double[] A, double x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static int bisect_left(Double[] A, double x, int lo, int hi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void plot() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFlow(double head, double speed, double guessFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMinSpeedCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMaxSpeedCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void prettyPrintChartValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ArrayList<CompressorCurve> getChartValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getSpeeds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getFlows() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getHeads() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getPolytropicEfficiencies() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getChartConditions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
