package neqsim.process.equipment.compressor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * CompressorChartKhader2015 is a class that implements the compressor chart calculations based on the Kader 2015
 * method. It extends the CompressorChartAlternativeMapLookupExtrapolate class and provides methods to set compressor
 * curves based on speed, flow, head, and efficiency values. See: https://github.com/EvenSol/NeqSim-Colab/discussions/12
 *
 * @author esol
 */
public class CompressorChartKhader2015 extends CompressorChartAlternativeMapLookupExtrapolate {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(CompressorChartKhader2015.class);

    SystemInterface fluid = null;

    SystemInterface ref_fluid = null;

    StreamInterface stream = null;

    private double impellerOuterDiameter = 0.3;

    transient java.util.List<RealCurve> realCurves = new java.util.ArrayList<>();

    /**
     * Constructs a CompressorChartKhader2015 object with the specified fluid and impeller diameter.
     *
     * @param fluid the working fluid for the compressor
     * @param impellerdiam the outer diameter of the impeller
     */
    public CompressorChartKhader2015(SystemInterface fluid, double impellerdiam) {
        this.fluid = fluid;
        this.impellerOuterDiameter = impellerdiam;
    }

    /**
     * Constructs a CompressorChartKhader2015 object with the specified fluid and impeller diameter.
     *
     * @param fluid the working fluid for the compressor
     * @param referenceFluid the referenceFluid for the compressorcurve
     * @param impellerdiam the outer diameter of the impeller
     */
    public CompressorChartKhader2015(SystemInterface fluid, SystemInterface referenceFluid, double impellerdiam) {
        this.fluid = fluid;
        this.ref_fluid = referenceFluid;
        this.impellerOuterDiameter = impellerdiam;
    }

    /**
     * Constructs a CompressorChartKhader2015 object with the specified stream and impeller diameter.
     *
     * @param stream the stream for the compressor
     * @param impellerdiam the outer diameter of the impeller
     */
    public CompressorChartKhader2015(StreamInterface stream, double impellerdiam) {
        this.stream = stream;
        this.impellerOuterDiameter = impellerdiam;
    }

    @Override
    public void setCurves(double[] chartConditions, double[] speed, double[][] flow, double[][] head, double[][] flowPolyEff, double[][] polyEff) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<CorrectedCurve> getCorrectedCurves(double[] chartConditions, double[] speed, double[][] flow, double[][] head, double[][] flowPolyEff, double[][] polyEff) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void generateRealCurvesForFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void prettyPrintRealCurvesForFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates and initializes a default fluid for compressor chart calculations.
     *
     * @param chartConditions array with temperature, pressure, (optionally density, molecular weight)
     * @return the sound speed of the fluid
     */
    private SystemInterface createDefaultFluid(double[] chartConditions) {
        // Set moles so that the molecular weight matches chartConditions[3] (if
        // provided), by varying
        // propane
        double methaneFrac = 0.90;
        double ethaneFrac = 0.05;
        double propaneFrac = 0.05;
        double targetMolWeight = (chartConditions.length > 3) ? chartConditions[3] : -1.0;
        // Molar masses [g/mol]
        double mwMethane = 16.043;
        double mwEthane = 30.07;
        double mwPropane = 44.097;
        double x1 = methaneFrac;
        double x2 = ethaneFrac;
        double x3 = 1.0 - x1 - x2;
        // Scale all to match targetMolWeight
        if (targetMolWeight > 0.0) {
            // Scale all fractions proportionally while preserving ratios between methane/ethane
            // Let x1 = a * methaneFrac, x2 = a * ethaneFrac, x3 = 1 - x1 - x2
            double a = (targetMolWeight - mwPropane) / (methaneFrac * (mwMethane - mwPropane) + ethaneFrac * (mwEthane - mwPropane));
            x1 = a * methaneFrac;
            x2 = a * ethaneFrac;
            x3 = 1.0 - x1 - x2;
            // If x3 < 0, something is off
            if (x3 < 0.0 || x3 > 1.0) {
                logger.warn("Target molecular weight not achievable with given component ratios.");
                x3 = Math.max(0.0, Math.min(1.0, x3));
                double total = x1 + x2 + x3;
                x1 /= total;
                x2 /= total;
                x3 /= total;
            }
            methaneFrac = x1;
            ethaneFrac = x2;
            propaneFrac = x3;
        }
        SystemInterface localfluid = null;
        try {
            localfluid = fluid.getClass().getConstructor().newInstance();
        } catch (Exception e) {
            logger.error("Error creating fluid instance: ", e);
            throw new RuntimeException("Failed to create fluid instance", e);
        }
        localfluid.addComponent("methane", methaneFrac);
        localfluid.addComponent("ethane", ethaneFrac);
        localfluid.addComponent("propane", propaneFrac);
        localfluid.setMixingRule("classic");
        localfluid.init(0);
        localfluid.setTemperature(chartConditions[0], "C");
        localfluid.setPressure(chartConditions[1], "bara");
        ThermodynamicOperations ops = new ThermodynamicOperations(localfluid);
        ops.TPflash();
        localfluid.initThermoProperties();
        // System.out.println(
        // "Sound speed of refernece fluid: " + localfluid.getPhase(0).getSoundSpeed() + " m/s");
        // localfluid.prettyPrint();
        return localfluid;
    }

    @Override
    public double getPolytropicHead(double flow, double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPolytropicEfficiency(double flow, double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getImpellerOuterDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setImpellerOuterDiameter(double impellerOuterDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface getReferenceFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceFluid(SystemInterface ref_fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ...existing code...
    /**
     * Simple POJO to hold corrected (dimensionless) compressor curve data for a given speed.
     */
    public static class CorrectedCurve {

        public final double machineMachNumber;

        public final double[] correctedFlowFactor;

        public final double[] correctedHeadFactor;

        public final double[] correctedFlowFactorEfficiency;

        public final double[] polytropicEfficiency;

        /**
         * Constructs a CorrectedCurve object with the specified dimensionless compressor map data.
         *
         * @param machineMachNumber the machine Mach number
         * @param correctedFlowFactor array of corrected flow factors
         * @param correctedHeadFactor array of corrected head factors
         * @param correctedFlowFactorEfficiency array of corrected flow factors for efficiency
         * @param polytropicEfficiency array of polytropic efficiencies
         */
        public CorrectedCurve(double machineMachNumber, double[] correctedFlowFactor, double[] correctedHeadFactor, double[] correctedFlowFactorEfficiency, double[] polytropicEfficiency) {
            this.machineMachNumber = machineMachNumber;
            this.correctedFlowFactor = correctedFlowFactor;
            this.correctedHeadFactor = correctedHeadFactor;
            this.correctedFlowFactorEfficiency = correctedFlowFactorEfficiency;
            this.polytropicEfficiency = polytropicEfficiency;
        }
    }

    /**
     * Simple POJO to hold real (physical units) compressor curve data for a given speed.
     */
    public static class RealCurve {

        public final double speed;

        public final double[] flow;

        public final double[] head;

        public final double[] flowPolyEff;

        public final double[] polytropicEfficiency;

        /**
         * Constructs a RealCurve object with the specified physical units compressor map data.
         *
         * @param speed the rotational speed
         * @param flow array of flow values
         * @param head array of head values
         * @param flowPolyEff array of flow values for efficiency
         * @param polytropicEfficiency array of polytropic efficiencies
         */
        public RealCurve(double speed, double[] flow, double[] head, double[] flowPolyEff, double[] polytropicEfficiency) {
            this.speed = speed;
            this.flow = flow;
            this.head = head;
            this.flowPolyEff = flowPolyEff;
            this.polytropicEfficiency = polytropicEfficiency;
        }
    }

    @Override
    public void generateSurgeCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void generateStoneWallCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<RealCurve> getRealCurves() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSurgeFlowAtSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSurgeHeadAtSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getStoneWallFlowAtSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getStoneWallHeadAtSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
