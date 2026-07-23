package neqsim.standards.gasquality;

import java.io.Serializable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;

/**
 * Critical (choked / sonic) flow calculator for a gas flowing through an orifice or restriction. This is the basis for
 * estimating the maximum (rupture) discharge rate through a fixed restriction such as a hole, broken instrument tapping
 * or an orifice in a blowdown line, where the downstream pressure is low enough that the flow becomes sonic at the
 * throat.
 *
 * <p>
 * Choked flow occurs when the downstream-to-upstream pressure ratio falls to or below the critical pressure ratio:
 * </p>
 *
 * <p>
 * r<sub>c</sub> = (2 / (k + 1))<sup>k/(k-1)</sup>
 * </p>
 *
 * <p>
 * At and below this ratio the mass flow no longer increases with falling downstream pressure and is given by:
 * </p>
 *
 * <p>
 * W = C<sub>d</sub> &middot; A &middot; &radic;(k &middot; &rho;<sub>1</sub> &middot; P<sub>1</sub> &middot; (2 / (k +
 * 1))<sup>(k+1)/(k-1)</sup>)
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class CriticalFlowOrifice implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(CriticalFlowOrifice.class);

    /**
     * Throat (orifice/hole) area in m2.
     */
    private double throatArea = 1.0e-4;

    /**
     * Upstream stagnation pressure in Pa absolute.
     */
    private double upstreamPressure = 5.0e6;

    /**
     * Upstream density in kg/m3.
     */
    private double upstreamDensity = 50.0;

    /**
     * Isentropic exponent k = Cp/Cv.
     */
    private double isentropicExponent = 1.3;

    /**
     * Discharge coefficient.
     */
    private double dischargeCoefficient = 0.85;

    // ====================== Results ======================
    private double criticalPressureRatio = 0.0;

    private double criticalExpansionFactor = 0.0;

    private double criticalMassFlow = 0.0;

    private boolean choked = false;

    /**
     * Default constructor for CriticalFlowOrifice.
     */
    public CriticalFlowOrifice() {
    }

    public void setGeometry(double throatAreaM2, double cd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUpstreamConditions(double upstreamPressurePa, double upstreamDensityKgM3, double isentropicExp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double criticalPressureRatio(double k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean isChoked(double p1, double p2, double k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcCriticalFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCriticalPressureRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCriticalExpansionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCriticalMassFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFlowChoked() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
