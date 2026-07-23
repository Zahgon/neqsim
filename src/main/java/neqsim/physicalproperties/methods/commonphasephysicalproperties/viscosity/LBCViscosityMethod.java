package neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * LBCViscosityMethod class.
 *
 * @author esol
 * @version Method was checked on 2.8.2001 - seems to be correct - Even Solbraa
 */
public class LBCViscosityMethod extends Viscosity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(LBCViscosityMethod.class);

    private static final double FT3_PER_LBMOL_TO_CM3_PER_MOL = 62.42796;

    private static final double[] DEFAULT_DENSE_CONTRIBUTION_PARAMETERS = { 0.10230, 0.023364, 0.058533, -0.040758, 0.0093324 };

    double[] denseContributionParameters = DEFAULT_DENSE_CONTRIBUTION_PARAMETERS.clone();

    /**
     * Constructor for LBCViscosityMethod.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public LBCViscosityMethod(PhysicalProperties phase) {
        super(phase);
    }

    @Override
    public double calcViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double selectReferenceViscosity(double weightedGasViscosity, double mixtureMolarMassSqrt) {
        PhaseType phaseType = phase.getPhase().getType();
        if (phaseType == PhaseType.AQUEOUS) {
            return waterViscosityMicropoise();
        } else {
            return leeGonzalezEakinGasViscosityMicropoise(weightedGasViscosity, mixtureMolarMassSqrt);
        }
    }

    /**
     * The Lee-Gonzalez-Eakin dilute-gas correlation returns viscosity in micropoise when critical pressure is supplied in
     * bar. This weighted mixture estimate stays in micropoise to match the units expected by the LBC dense-fluid
     * correction.
     *
     * @param weightedGasViscosity weighted gas viscosity in micropoise
     * @param mixtureMolarMassSqrt square root of mixture molar mass
     * @return gas viscosity in micropoise
     */
    private double leeGonzalezEakinGasViscosityMicropoise(double weightedGasViscosity, double mixtureMolarMassSqrt) {
        if (mixtureMolarMassSqrt <= 0.0) {
            return 0.0;
        }
        // micropoise
        return weightedGasViscosity / mixtureMolarMassSqrt;
    }

    private double waterViscosityMicropoise() {
        double temperatureC = phase.getPhase().getTemperature() - 273.15;
        double baseViscosityPaS = 2.414e-5 * Math.pow(10.0, 247.8 / (temperatureC + 133.15));
        double pressureBar = phase.getPhase().getPressure();
        double pressureCorrection = Math.exp(0.002 * Math.max(pressureBar, 0.0));
        // Pa·s -> micropoise
        return baseViscosityPaS * pressureCorrection * 1.0e7;
    }

    @Override
    public double getPureComponentViscosity(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDenseContributionParameters(double[] parameters) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDenseContributionParameter(int index, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getDenseContributionParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Estimate the critical volume when it is missing from component data.
     *
     * <p>
     * The LBC method requires critical volume in cm^3/mol. For pseudo components this property is rarely tabulated, so we
     * fall back to the Racket compressibility if available, or the widely used Lee-Kesler style correlation (Zc = 0.29 -
     * 0.087·ω) described by Twu (1984) for petroleum fractions. The correlation keeps Zc within physically reasonable
     * bounds for heavy oils while allowing the viscosity model to operate without bespoke input data.
     * </p>
     *
     * @param component the component to evaluate
     * @return critical volume in cm3/mol
     */
    private double getOrEstimateCriticalVolume(ComponentInterface component) {
        double tbpCriticalVolume = estimateTbpCriticalVolume(component);
        if (tbpCriticalVolume > 0.0) {
            return tbpCriticalVolume;
        }
        double criticalVolume = component.getCriticalVolume();
        if (criticalVolume > 0) {
            return convertToCm3PerMol(criticalVolume);
        }
        double criticalCompressibility = component.getCriticalCompressibilityFactor();
        double acentricFactor = component.getAcentricFactor();
        // Literature correlation for heavy-oil fractions (Twu, 1984). Maintain bounds to avoid
        // unrealistic volumes for extreme pseudo components.
        if (criticalCompressibility <= 0.0) {
            criticalCompressibility = 0.29 - 0.087 * acentricFactor;
            criticalCompressibility = Math.max(0.15, Math.min(criticalCompressibility, 0.35));
        }
        double tc = component.getTC();
        double pc = component.getPC();
        criticalVolume = criticalCompressibility * ThermodynamicConstantsInterface.R * tc / (pc * 1.0e5);
        return convertToCm3PerMol(criticalVolume);
    }

    /**
     * Estimate critical volume for TBP fractions using the Whitson correlation (ft3/lbmol) converted to cm3/mol.
     *
     * @param component the component to estimate critical volume for
     * @return critical volume in cm3/mol, or -1.0 if not applicable
     */
    private double estimateTbpCriticalVolume(ComponentInterface component) {
        if (!component.isIsTBPfraction()) {
            return -1.0;
        }
        // g/cm3
        double liquidDensity = component.getNormalLiquidDensity();
        // g/mol
        double molarMassGPerMol = component.getMolarMass() * 1.0e3;
        if (liquidDensity <= 0.0 || molarMassGPerMol <= 0.0) {
            return -1.0;
        }
        double criticalVolumeFt3PerLbmol = 21.573 + 0.015122 * molarMassGPerMol - 27.656 * liquidDensity + 0.070615 * molarMassGPerMol * liquidDensity;
        double criticalVolumeCm3PerMol = criticalVolumeFt3PerLbmol * FT3_PER_LBMOL_TO_CM3_PER_MOL;
        if (criticalVolumeCm3PerMol <= 0.0) {
            return -1.0;
        }
        // cm3/mol
        double molarVolumeCm3 = molarMassGPerMol / liquidDensity;
        return Math.max(criticalVolumeCm3PerMol, molarVolumeCm3 * 1.1);
    }

    private double convertToCm3PerMol(double criticalVolume) {
        // Book correlation requires critical volume in cm3/mol. Component data may be stored in m3/mol,
        // cm3/mol, or occasionally m3/kmol. Use magnitude checks to avoid over-scaling pseudo-component
        // properties.
        if (criticalVolume <= 0.0) {
            return criticalVolume;
        }
        // Values in the 0.01-10 m3 range are typically reported on a kmol basis for TBP cuts.
        if (criticalVolume > 1.0e-2 && criticalVolume < 10.0) {
            // m3/kmol -> m3/mol -> cm3/mol
            return criticalVolume / 1.0e3 * 1.0e6;
        }
        // m3/mol input
        if (criticalVolume < 1.0e-2) {
            // convert from m3/mol to cm3/mol
            return criticalVolume * 1.0e6;
        }
        // Already in cm3/mol
        return criticalVolume;
    }

    @Override
    public LBCViscosityMethod clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
