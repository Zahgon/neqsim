package neqsim.process.equipment.powergeneration.gasturbine;

import java.io.Serializable;
import neqsim.thermo.system.SystemInterface;

/**
 * Compute combustion emissions for a gas turbine running on a hydrocarbon fuel stream.
 *
 * <p>
 * CO2 is computed from a full carbon balance on the fuel composition (every component's carbon atoms become CO2 at
 * complete combustion). NOx is estimated from a vendor ppm @ 15 % O2 figure converted to a mass flow on the actual
 * exhaust. Methane slip is an optional flat percentage of the fuel methane content.
 * </p>
 *
 * <p>
 * The class makes no assumption about the air-side stoichiometry; it just needs the fuel composition and an exhaust
 * mass flow.
 * </p>
 *
 * @author neqsim
 * @version $Id: $Id
 */
public class GasTurbineEmissions implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Molar mass of CO2 [kg/kmol].
     */
    public static final double MW_CO2 = 44.01;

    /**
     * Molar mass of NOx, expressed as NO2 [kg/kmol].
     */
    public static final double MW_NO2 = 46.0055;

    /**
     * Molar mass of methane [kg/kmol].
     */
    public static final double MW_CH4 = 16.043;

    private double methaneSlipFraction = 0.0;

    public void setMethaneSlipFraction(double slipFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMethaneSlipFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double computeCO2KgPerS(SystemInterface fuel, double fuelMolarFlowMolPerS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double computeMethaneSlipKgPerS(SystemInterface fuel, double fuelMolarFlowMolPerS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double computeNOxKgPerS(double noxPpm, double exhaustMassFlowKgPerS, double exhaustMolarMassKgPerKmol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double countCarbon(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
