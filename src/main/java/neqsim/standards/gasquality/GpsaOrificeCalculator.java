package neqsim.standards.gasquality;

import java.io.Serializable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;

/**
 * General differential-pressure (orifice plate) metering calculator covering liquid/NGL and steam services that are not
 * handled by {@link Standard_AGA3} (which is specific to natural gas custody transfer). The calculations follow the
 * GPSA Engineering Data Book orifice metering procedure and the ISO 5167 / API 14.3 concentric orifice equation:
 *
 * <p>
 * W = C<sub>d</sub> &middot; E<sub>v</sub> &middot; Y &middot; (&pi;/4) d&sup2; &middot; &radic;(2 &middot; &Delta;P
 * &middot; &rho;<sub>1</sub>)
 * </p>
 *
 * <p>
 * where E<sub>v</sub> = 1/&radic;(1 - &beta;<sup>4</sup>) is the velocity-of-approach factor, Y is the expansion factor
 * (Y = 1 for incompressible liquid, and the compressible expansion factor for steam/vapour), and &rho;<sub>1</sub> is
 * the upstream density.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class GpsaOrificeCalculator implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(GpsaOrificeCalculator.class);

    /**
     * Metered fluid service category.
     */
    public enum FluidService {

        /**
         * Incompressible liquid or NGL (Y = 1).
         */
        LIQUID,
        /**
         * Compressible steam or vapour (Y from isentropic exponent).
         */
        STEAM
    }

    /**
     * Orifice bore diameter in meters.
     */
    private double orificeDiameter = 0.0508;

    /**
     * Pipe internal diameter in meters.
     */
    private double pipeDiameter = 0.1023;

    /**
     * Differential pressure across the orifice in Pa.
     */
    private double differentialPressure = 25000.0;

    /**
     * Upstream static pressure in Pa absolute.
     */
    private double upstreamPressure = 1.0e6;

    /**
     * Upstream fluid density in kg/m3.
     */
    private double upstreamDensity = 800.0;

    /**
     * Discharge coefficient.
     */
    private double dischargeCoefficient = 0.61;

    /**
     * Isentropic exponent (only used for steam/vapour expansion factor).
     */
    private double isentropicExponent = 1.3;

    /**
     * Fluid service.
     */
    private FluidService fluidService = FluidService.LIQUID;

    // ====================== Results ======================
    private double betaRatio = 0.0;

    private double velocityOfApproachFactor = 0.0;

    private double expansionFactor = 1.0;

    private double massFlowRate = 0.0;

    private double volumetricFlowRate = 0.0;

    /**
     * Default constructor for GpsaOrificeCalculator.
     */
    public GpsaOrificeCalculator() {
    }

    public void setGeometry(double orificeDiameterM, double pipeDiameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowConditions(double differentialPressurePa, double upstreamPressurePa, double upstreamDensityKgM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFluidService(FluidService service, double isentropicExp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDischargeCoefficient(double cd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Computes the expansion factor Y. For liquids Y = 1; for steam/vapour the ISO 5167 compressible-flow expansion
     * factor is used.
     *
     * @return expansion factor (dimensionless)
     */
    private double computeExpansionFactor() {
        if (fluidService == FluidService.LIQUID) {
            return 1.0;
        }
        double pressureRatio = (upstreamPressure - differentialPressure) / upstreamPressure;
        if (pressureRatio < 0.0) {
            pressureRatio = 0.0;
        }
        double beta4 = Math.pow(betaRatio, 4);
        double term = (isentropicExponent / (isentropicExponent - 1.0)) * Math.pow(pressureRatio, 2.0 / isentropicExponent) * (1.0 - Math.pow(pressureRatio, (isentropicExponent - 1.0) / isentropicExponent)) / (1.0 - pressureRatio);
        double y = Math.sqrt(term * (1.0 - beta4) / (1.0 - beta4 * Math.pow(pressureRatio, 2.0 / isentropicExponent)));
        if (Double.isNaN(y) || y <= 0.0) {
            y = 1.0;
        }
        return y;
    }

    public void calcFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double sizeOrificeForFlow(double targetMassFlowKgS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMassFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVolumetricFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBetaRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpansionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOrificeDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
