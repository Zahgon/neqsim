package neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity;

import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;

/**
 * PFCTViscosityMethodHeavyOil class.
 *
 * @author esol
 * @version Method was checked on 2.8.2001 - seems to be correct - Even Solbraa
 */
public class PFCTViscosityMethodHeavyOil extends Viscosity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    // SystemInterface referenceSystem = new SystemBWRSEos(273.15,
    // ThermodynamicConstantsInterface.referencePressure);
    SystemInterface referenceSystem = new SystemSrkEos(273.0, ThermodynamicConstantsInterface.referencePressure);

    // todo: is this parameter required?
    int phaseTypeNumb = 1;

    double[] GVcoef = { -2.090975e5, 2.647269e5, -1.472818e5, 4.716740e4, -9.491872e3, 1.219979e3, -9.627993e1, 4.274152, -8.141531e-2 };

    double visRefA = 1.696985927;

    double visRefB = -0.133372346;

    double visRefC = 1.4;

    double visRefF = 168.0;

    double visRefE = 1.0;

    double visRefG = 0.0;

    double[] viscRefJ = { -1.035060586e1, 1.7571599671e1, -3.0193918656e3, 1.8873011594e2, 4.2903609488e-2, 1.4529023444e2, 6.1276818706e3 };

    double[] viscRefK = { -9.74602, 18.0834, -4126.66, 44.6055, 0.976544, 81.8134, 15649.9 };

    /**
     * Number of CSP viscosity correction factors.
     */
    private static final int CSP_VISCOSITY_CORRECTION_FACTOR_COUNT = 4;

    /**
     * CSP viscosity correction factors for temperature, pressure, molar mass and alpha terms.
     */
    private double[] cspViscosityCorrectionFactors = { 1.0, 1.0, 1.0, 1.0 };

    /**
     * Constructor for PFCTViscosityMethodHeavyOil.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public PFCTViscosityMethodHeavyOil(PhysicalProperties phase) {
        super(phase);
        if (referenceSystem.getNumberOfMoles() < 1e-10) {
            referenceSystem.addComponent("methane", 10.0);
            referenceSystem.init(0);
        }
    }

    @Override
    public double calcViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates the CSP viscosity from the reference component and four correction factors.
     *
     * @param referenceViscosity methane reference viscosity in Pa s
     * @param mixtureCriticalTemperature mixture critical temperature in K
     * @param referenceCriticalTemperature reference critical temperature in K
     * @param mixtureCriticalPressure mixture critical pressure in bara
     * @param referenceCriticalPressure reference critical pressure in bara
     * @param mixtureMolarMass mixture molar mass in g/mol
     * @param referenceMolarMass reference molar mass in g/mol
     * @param mixtureAlpha mixture alpha correction
     * @param referenceAlpha reference alpha correction
     * @return calculated CSP viscosity in Pa s
     */
    private double calculateCorrespondingStatesViscosity(double referenceViscosity, double mixtureCriticalTemperature, double referenceCriticalTemperature, double mixtureCriticalPressure, double referenceCriticalPressure, double mixtureMolarMass, double referenceMolarMass, double mixtureAlpha, double referenceAlpha) {
        return referenceViscosity * Math.pow(mixtureCriticalTemperature / referenceCriticalTemperature, -1.0 / 6.0 * cspViscosityCorrectionFactors[0]) * Math.pow(mixtureCriticalPressure / referenceCriticalPressure, 2.0 / 3.0 * cspViscosityCorrectionFactors[1]) * Math.pow(mixtureMolarMass / referenceMolarMass, 0.5 * cspViscosityCorrectionFactors[2]) * Math.pow(mixtureAlpha / referenceAlpha, cspViscosityCorrectionFactors[3]);
    }

    public void setCspViscosityCorrectionFactors(double[] correctionFactors) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCspViscosityCorrectionFactor(int index, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getCspViscosityCorrectionFactors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Validates an array of CSP viscosity correction factors.
     *
     * @param correctionFactors correction factors to validate
     * @throws IllegalArgumentException if the array does not contain four finite values
     */
    private void validateCspViscosityCorrectionFactors(double[] correctionFactors) {
        if (correctionFactors == null || correctionFactors.length != CSP_VISCOSITY_CORRECTION_FACTOR_COUNT) {
            throw new IllegalArgumentException("CSP viscosity requires exactly four correction factors");
        }
        for (int i = 0; i < correctionFactors.length; i++) {
            validateCspViscosityCorrectionFactor(i, correctionFactors[i]);
        }
    }

    /**
     * Validates one CSP viscosity correction factor.
     *
     * @param index correction factor index, from 0 to 3
     * @param value correction factor value
     * @throws IllegalArgumentException if the index is outside 0 to 3 or the value is not finite
     */
    private void validateCspViscosityCorrectionFactor(int index, double value) {
        if (index < 0 || index >= CSP_VISCOSITY_CORRECTION_FACTOR_COUNT) {
            throw new IllegalArgumentException("CSP viscosity correction factor index must be 0 to 3");
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("CSP viscosity correction factor must be finite");
        }
    }

    public double getRefComponentViscosity(double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PFCTViscosityMethodHeavyOil clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
