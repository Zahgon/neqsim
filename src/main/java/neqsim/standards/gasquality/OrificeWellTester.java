package neqsim.standards.gasquality;

import java.io.Serializable;
import com.google.gson.GsonBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Gas-well flow rate calculator using the GPSA critical-flow prover (orifice well tester) method. The critical-flow
 * prover discharges gas to atmosphere through an orifice plate sized so that the flow is sonic (the downstream pressure
 * is less than the critical ratio of the upstream pressure), which fixes the flow as a function of the upstream static
 * pressure only.
 *
 * <p>
 * The GPSA Engineering Data Book gives the rate as:
 * </p>
 *
 * <p>
 * Q<sub>g</sub> = C &middot; P<sub>f</sub> &middot; F<sub>tf</sub> &middot; F<sub>g</sub> &middot; F<sub>pv</sub>
 * </p>
 *
 * <ul>
 * <li>C &ndash; orifice coefficient from the prover plate tables (input, depends on plate bore and tap type)</li>
 * <li>P<sub>f</sub> &ndash; upstream static (flowing) pressure, psia</li>
 * <li>F<sub>tf</sub> = &radic;(520 / T<sub>f</sub>) &ndash; flowing-temperature factor (T<sub>f</sub> in &deg;R)</li>
 * <li>F<sub>g</sub> = &radic;(1 / G) &ndash; specific-gravity factor (G = gas gravity, air = 1)</li>
 * <li>F<sub>pv</sub> &ndash; supercompressibility factor (1/&radic;Z)</li>
 * </ul>
 *
 * <p>
 * The result Q<sub>g</sub> is in Mscf/day at the standard base of the supplied coefficient table.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class OrificeWellTester implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(OrificeWellTester.class);

    /**
     * Orifice coefficient C from the prover plate table (Mscf/day per psia).
     */
    private double orificeCoefficient = 0.0;

    /**
     * Upstream static (flowing) pressure in psia.
     */
    private double staticPressurePsia = 100.0;

    /**
     * Flowing temperature in degrees Rankine.
     */
    private double flowingTemperatureRankine = 520.0;

    /**
     * Gas specific gravity (air = 1).
     */
    private double specificGravity = 0.65;

    /**
     * Gas compressibility factor Z at flowing conditions.
     */
    private double compressibilityFactor = 1.0;

    // ====================== Results ======================
    private double temperatureFactor = 0.0;

    private double gravityFactor = 0.0;

    private double supercompressibilityFactor = 0.0;

    private double gasRate = 0.0;

    /**
     * Default constructor for OrificeWellTester.
     */
    public OrificeWellTester() {
    }

    public void setOrificeCoefficient(double coefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowingConditions(double pressurePsia, double temperatureRankine) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasProperties(double gravity, double zFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperatureFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGravityFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSupercompressibilityFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
