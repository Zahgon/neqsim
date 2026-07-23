package neqsim.standards.gasquality;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Implementation of AGA Report No. 3 (API 14.3 / ISO 5167) - Orifice Metering of Natural Gas and Other Related
 * Hydrocarbon Fluids.
 *
 * <p>
 * AGA 3 (also published as API MPMS Chapter 14.3) specifies the measurement of natural gas flow rate using orifice
 * meters. It is the primary custody transfer metering standard in North America. The standard consists of four parts:
 * </p>
 * <ul>
 * <li>Part 1: General equations and uncertainty guidelines</li>
 * <li>Part 2: Specification and installation requirements</li>
 * <li>Part 3: Natural gas applications</li>
 * <li>Part 4: Background, development, implementation and calculation procedures</li>
 * </ul>
 *
 * <p>
 * Key calculations:
 * </p>
 * <ul>
 * <li>Mass flow rate from differential pressure and orifice geometry</li>
 * <li>Discharge coefficient per Reader-Harris/Gallagher (RG) equation</li>
 * <li>Expansion factor for compressible flow</li>
 * <li>Flow rate in standard cubic feet per day (SCFD) or Sm3/d</li>
 * <li>Gas density at flowing conditions from composition (uses AGA 8 or ISO 12213)</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class Standard_AGA3 extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(Standard_AGA3.class);

    /**
     * Orifice bore diameter in meters.
     */
    // 2 inch default
    private double orificeDiameter = 0.0508;

    /**
     * Pipe internal diameter in meters.
     */
    // 8 inch default
    private double pipeDiameter = 0.2032;

    /**
     * Differential pressure across orifice in Pa.
     */
    // 50 mbar
    private double differentialPressure = 5000.0;

    /**
     * Static pressure (upstream) in Pa absolute.
     */
    // ~70 bara
    private double staticPressure = 7000000.0;

    /**
     * Flowing gas temperature in K.
     */
    // 15C
    private double flowingTemperature = 288.15;

    /**
     * Tap type: "flange", "corner", "D-D/2".
     */
    private String tapType = "flange";

    /**
     * Beta ratio (d/D).
     */
    private double betaRatio = 0.0;

    /**
     * Discharge coefficient (Cd).
     */
    private double dischargeCoefficient = 0.0;

    /**
     * Expansion factor (Y).
     */
    private double expansionFactor = 0.0;

    /**
     * Velocity of approach factor (Ev).
     */
    private double velocityOfApproachFactor = 0.0;

    /**
     * Calculated mass flow rate in kg/s.
     */
    private double massFlowRate = 0.0;

    /**
     * Calculated volume flow rate at standard conditions in Sm3/h.
     */
    private double standardVolumeFlowRate = 0.0;

    /**
     * Gas density at flowing conditions in kg/m3.
     */
    private double flowingDensity = 0.0;

    /**
     * Gas density at standard conditions in kg/m3.
     */
    private double standardDensity = 0.0;

    /**
     * Isentropic exponent (kappa).
     */
    private double isentropicExponent = 1.3;

    /**
     * Reynolds number at orifice.
     */
    private double reynoldsNumber = 0.0;

    /**
     * Dynamic viscosity at flowing conditions in Pa*s.
     */
    private double viscosity = 0.0;

    /**
     * Constructor for Standard_AGA3.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public Standard_AGA3(SystemInterface thermoSystem) {
        super("Standard_AGA3", "Orifice Metering of Natural Gas (AGA 3 / API 14.3 / ISO 5167)", thermoSystem);
    }

    public void setOrificeDimensions(double orificeDiameterM, double pipeDiameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDifferentialPressure(double dpPa) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStaticPressure(double pressurePa) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowingTemperature(double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTapType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates discharge coefficient using Reader-Harris/Gallagher equation.
     *
     * @param beta beta ratio d/D
     * @param re Reynolds number based on orifice diameter
     * @return discharge coefficient Cd
     */
    private double calculateDischargeCoefficient(double beta, double re) {
        double beta4 = Math.pow(beta, 4);
        double beta8 = beta4 * beta4;
        // Infinite Reynolds number coefficient
        double cInf = 0.5961 + 0.0261 * beta * beta - 0.216 * beta8 + 0.000521 * Math.pow(1.0e6 * beta / re, 0.7);
        // Upstream tap term
        double l1 = 0.0;
        double l2prime = 0.0;
        if ("flange".equals(tapType)) {
            // 1 inch / D
            l1 = 25.4e-3 / pipeDiameter;
            l2prime = 25.4e-3 / pipeDiameter;
        } else if ("corner".equals(tapType)) {
            l1 = 0.0;
            l2prime = 0.0;
        } else {
            // D and D/2 taps
            l1 = 1.0;
            l2prime = 0.47;
        }
        double a1 = Math.pow(19000.0 * beta / re, 0.8);
        double m2 = 2.0 * l2prime / (1.0 - beta);
        double upstreamTerm = (0.0188 + 0.0063 * a1) * beta * beta * beta * Math.sqrt(beta) * (1.0 - 0.11 * a1) * l1 / (1.0 - beta);
        double downstreamTerm = -0.031 * (m2 - 0.8 * Math.pow(m2, 1.1)) * beta * beta * beta * beta * (1.0 + 0.8 * Math.exp(-10.0 * l1));
        return cInf + upstreamTerm + downstreamTerm;
    }

    /**
     * Calculates the expansion factor for compressible flow.
     *
     * @param beta beta ratio
     * @param dp differential pressure in Pa
     * @param p1 upstream static pressure in Pa
     * @param kappa isentropic exponent
     * @return expansion factor Y
     */
    private double calculateExpansionFactor(double beta, double dp, double p1, double kappa) {
        // ISO 5167 / AGA 3 expansion factor
        double tau = dp / p1;
        return 1.0 - (0.351 + 0.256 * Math.pow(beta, 4) + 0.93 * Math.pow(beta, 8)) * (1.0 - Math.pow(1.0 - tau, 1.0 / kappa));
    }

    @Override
    public double getValue(String returnParameter, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getUnit(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isOnSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
