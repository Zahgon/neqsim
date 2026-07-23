package neqsim.pvtsimulation.util;

import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Gas pseudopressure (real gas potential) calculator.
 *
 * <p>
 * Calculates the real gas pseudopressure integral used in gas well deliverability analysis:
 *
 * $$ m(P) = 2 \int_{P_{ref}}^{P} \frac{P'}{\mu(P') \cdot Z(P')} \, dP' $$
 *
 * where $\mu$ is the gas viscosity and $Z$ is the gas compressibility factor.
 *
 * <p>
 * <b>Default units:</b> All public methods use Kelvin and bara. The EOS-based path produces results in bara^2/cP. The
 * correlation-based path also uses bara/K and produces bara^2/cP.
 *
 * <p>
 * Two calculation modes are supported:
 * <ul>
 * <li><b>EOS-based</b>: Uses a NeqSim thermodynamic system to compute Z and viscosity at each pressure step via
 * rigorous equation of state. Most accurate for known compositions.</li>
 * <li><b>Correlation-based</b>: Uses empirical correlations for Z-factor and viscosity. Suitable when only gas specific
 * gravity is known.</li>
 * </ul>
 *
 * <p>
 * <b>Usage Example (EOS-based):</b>
 *
 * <pre>
 * SystemInterface gas = new SystemSrkEos(373.15, 200.0);
 * gas.addComponent("methane", 0.90);
 * gas.addComponent("ethane", 0.05);
 * gas.addComponent("propane", 0.03);
 * gas.addComponent("CO2", 0.02);
 * gas.setMixingRule("classic");
 *
 * GasPseudoPressure calc = new GasPseudoPressure(gas);
 * double mP = calc.calculate(200.0, 1.01325); // m(200 bara) - m(1.01325 bara)
 * </pre>
 *
 * <p>
 * <b>Usage Example (Correlation-based):</b>
 *
 * <pre>
 * // 200 bara, ref 1.01325 bara, 366.48 K (200 F), gammaG=0.65, MW=16.04
 * double mP = GasPseudoPressure.calculateFromCorrelation(200.0, 1.01325, 366.48, 0.65, 16.04);
 * </pre>
 *
 * @author ESOL
 * @version 2.0
 * @see BlackOilCorrelations
 */
public class GasPseudoPressure {

    /**
     * Thermodynamic system used for EOS-based calculations.
     */
    private SystemInterface fluid;

    /**
     * Number of integration steps (higher = more accurate).
     */
    private int numberOfSteps = 100;

    /**
     * Conversion: Kelvin to Rankine.
     */
    private static final double K_TO_R = 9.0 / 5.0;

    /**
     * Conversion: bara to psia.
     */
    private static final double BARA_TO_PSIA = 14.5038;

    /**
     * Construct a GasPseudoPressure calculator with a NeqSim thermodynamic system.
     *
     * @param fluid NeqSim thermodynamic system (must be a gas-phase system with components defined)
     */
    public GasPseudoPressure(SystemInterface fluid) {
        this.fluid = fluid.clone();
    }

    public double calculate(double pressure, double referencePressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculate(double pressure, double referencePressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double pseudoPressureAt(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] pseudoPressureProfile(double pressureMin, double pressureMax, int nPoints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calculateFromCorrelation(double pressureBara, double referencePressureBara, double temperatureK, double gammaG, double molecularWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double deltaPseudoPressure(double p1Bara, double p2Bara, double temperatureK, double gammaG, double molecularWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== INTERNAL INTEGRATION METHODS ====================
    /**
     * Integrate pseudopressure using EOS-based Z and viscosity (Simpson's rule).
     *
     * @param pLow Lower pressure (bara)
     * @param pHigh Upper pressure (bara)
     * @return Pseudopressure integral (bara^2/cP)
     */
    private double integrateEOS(double pLow, double pHigh) {
        if (Math.abs(pHigh - pLow) < 1e-10) {
            return 0.0;
        }
        int n = numberOfSteps;
        if (n % 2 != 0) {
            n++;
        }
        double h = (pHigh - pLow) / n;
        double sum = evaluateIntegrandEOS(pLow) + evaluateIntegrandEOS(pHigh);
        for (int i = 1; i < n; i++) {
            double p = pLow + i * h;
            double f = evaluateIntegrandEOS(p);
            if (i % 2 == 0) {
                sum += 2.0 * f;
            } else {
                sum += 4.0 * f;
            }
        }
        return (h / 3.0) * sum;
    }

    /**
     * Evaluate the pseudopressure integrand 2P/(mu*Z) at a given pressure using EOS.
     *
     * @param pBara Pressure in bara
     * @return Integrand value: 2 * P / (mu * Z) in bara/cP
     */
    private double evaluateIntegrandEOS(double pBara) {
        try {
            SystemInterface tempFluid = fluid.clone();
            tempFluid.setPressure(pBara, "bara");
            ThermodynamicOperations ops = new ThermodynamicOperations(tempFluid);
            ops.TPflash();
            tempFluid.initProperties();
            double z = tempFluid.getPhase(0).getZ();
            double muPaS = tempFluid.getPhase(0).getViscosity();
            double muCP = muPaS * 1000.0;
            if (z <= 0.0 || muCP <= 0.0) {
                return 0.0;
            }
            return 2.0 * pBara / (muCP * z);
        } catch (Exception e) {
            return 0.0;
        }
    }

    /**
     * Integrate pseudopressure using correlation-based Z and viscosity.
     *
     * @param pLow Lower pressure (bara)
     * @param pHigh Upper pressure (bara)
     * @param temperatureK Temperature (Kelvin)
     * @param gammaG Gas specific gravity
     * @param mw Gas molecular weight
     * @param nSteps Number of integration steps
     * @return Pseudopressure integral (bara^2/cP)
     */
    private static double integrateCorrelation(double pLow, double pHigh, double temperatureK, double gammaG, double mw, int nSteps) {
        if (Math.abs(pHigh - pLow) < 1e-10) {
            return 0.0;
        }
        int n = nSteps;
        if (n % 2 != 0) {
            n++;
        }
        double h = (pHigh - pLow) / n;
        double sum = evaluateIntegrandCorrelation(pLow, temperatureK, gammaG, mw) + evaluateIntegrandCorrelation(pHigh, temperatureK, gammaG, mw);
        for (int i = 1; i < n; i++) {
            double p = pLow + i * h;
            double f = evaluateIntegrandCorrelation(p, temperatureK, gammaG, mw);
            if (i % 2 == 0) {
                sum += 2.0 * f;
            } else {
                sum += 4.0 * f;
            }
        }
        return (h / 3.0) * sum;
    }

    /**
     * Evaluate the pseudopressure integrand using correlations.
     *
     * <p>
     * Internally converts K to Rankine and bara to psia for correlation coefficients, then returns the integrand in
     * bara/cP so the integral result is in bara^2/cP.
     *
     * @param pBara Pressure (bara)
     * @param temperatureK Temperature (Kelvin)
     * @param gammaG Gas specific gravity
     * @param mw Gas molecular weight
     * @return Integrand value: 2P/(mu*Z) in bara/cP
     */
    private static double evaluateIntegrandCorrelation(double pBara, double temperatureK, double gammaG, double mw) {
        double tRankine = temperatureK * K_TO_R;
        double pPsia = pBara * BARA_TO_PSIA;
        // Pseudocritical properties from gas SG (Standing correlations in Rankine/psia)
        double tPC = 168.0 + 325.0 * gammaG - 12.5 * gammaG * gammaG;
        double pPC = 677.0 + 15.0 * gammaG - 37.5 * gammaG * gammaG;
        // Reduced properties (dimensionless)
        double tPR = tRankine / tPC;
        double pPR = pPsia / pPC;
        // Z-factor using Hall-Yarborough method
        double z = hallYarboroughZ(tPR, pPR);
        // Gas density for viscosity (lb/ft3)
        double rhoG = pPsia * mw / (z * 10.7316 * tRankine);
        // Gas viscosity using Lee-Gonzalez-Eakin (expects Rankine, lb/ft3)
        double mu = BlackOilCorrelations.gasViscosityLeeGonzalezEakin(tRankine, rhoG, mw);
        if (z <= 0.0 || mu <= 0.0) {
            return 0.0;
        }
        // Return integrand in bara/cP (use pBara, not pPsia)
        return 2.0 * pBara / (mu * z);
    }

    static double hallYarboroughZ(double tPR, double pPR) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== UTILITY ====================
    /**
     * Convert pressure to bara.
     *
     * @param pressure Pressure value
     * @param unit Pressure unit string
     * @return Pressure in bara
     */
    private static double convertToBara(double pressure, String unit) {
        if (unit == null || "bara".equalsIgnoreCase(unit)) {
            return pressure;
        }
        if ("psia".equalsIgnoreCase(unit)) {
            return pressure / BARA_TO_PSIA;
        }
        if ("Pa".equalsIgnoreCase(unit)) {
            return pressure / 1e5;
        }
        if ("MPa".equalsIgnoreCase(unit)) {
            return pressure * 10.0;
        }
        if ("atm".equalsIgnoreCase(unit)) {
            return pressure * 1.01325;
        }
        throw new IllegalArgumentException("Unknown pressure unit: " + unit);
    }

    public int getNumberOfSteps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfSteps(int numberOfSteps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
