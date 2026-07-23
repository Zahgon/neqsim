package neqsim.process.equipment.pump;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.StreamInterface;

/**
 * Sucker-rod (beam) pump artificial-lift model.
 *
 * <p>
 * A sucker-rod pump is a positive-displacement plunger pump driven by a surface beam unit through a rod string. Its
 * delivered rate is set by the swept volume per stroke and the pumping speed, not by upstream pressure. This class
 * implements the standard volumetric-displacement sizing used in artificial-lift design.
 * </p>
 *
 * <p>
 * Theoretical displacement: q_th = A_plunger &middot; S &middot; N &middot; &eta;_v, where A_plunger is the plunger
 * cross-sectional area, S the effective stroke length, N the pumping speed (strokes per minute) and &eta;_v the
 * volumetric efficiency (slippage, gas interference and fillage). A simplified polished-rod load is also provided for
 * beam-unit sizing.
 * </p>
 *
 * <p>
 * In {@link #run(UUID)} the device acts as a pressure booster to the configured discharge pressure while exposing the
 * displacement and rod-load diagnostics.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see Pump
 */
public class SuckerRodPump extends Pump {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SuckerRodPump.class);

    // m (1.5 in)
    private double plungerDiameter = 0.0381;

    // m
    private double strokeLength = 1.5;

    // SPM
    private double strokesPerMinute = 8.0;

    // fraction
    private double volumetricEfficiency = 0.80;

    // kg/m (rod string in fluid)
    private double rodWeightPerLength = 16.0;

    // m
    private double pumpDepth = 1500.0;

    // kg/m3
    private double fluidDensity = 900.0;

    private double dischargePressureBara = 0.0;

    // Operating state
    // m3/s
    private double theoreticalDisplacement = 0.0;

    // m3/s
    private double actualDisplacement = 0.0;

    // N
    private double polishedRodLoad = 0.0;

    /**
     * Constructor for SuckerRodPump.
     *
     * @param name name of sucker-rod pump
     */
    public SuckerRodPump(String name) {
        super(name);
    }

    /**
     * Constructor for SuckerRodPump.
     *
     * @param name name of sucker-rod pump
     * @param inletStream inlet (pump intake) stream
     */
    public SuckerRodPump(String name, StreamInterface inletStream) {
        super(name, inletStream);
    }

    public void setPlungerDiameter(double plungerDiameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStrokeLength(double strokeLengthM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStrokesPerMinute(double spm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVolumetricEfficiency(double volumetricEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRodWeightPerLength(double rodWeightPerLengthKgPerM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPumpDepth(double pumpDepthM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFluidDensity(double fluidDensityKgPerM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDischargePressure(double dischargePressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPlungerArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTheoreticalDisplacement(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActualDisplacement(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPolishedRodLoad() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
