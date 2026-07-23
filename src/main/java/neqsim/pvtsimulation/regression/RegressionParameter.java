package neqsim.pvtsimulation.regression;

import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.system.SystemInterface;

/**
 * Enumeration of regression parameters for PVT model tuning.
 *
 * <p>
 * Each parameter type includes default bounds and methods to apply the parameter to a fluid system.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public enum RegressionParameter {

    /**
     * Binary interaction parameter between methane and C7+ fraction.
     */
    BIP_METHANE_C7PLUS(0.0, 0.10, 0.03) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Binary interaction parameter between C2-C6 and C7+ fraction.
     */
    BIP_C2C6_C7PLUS(0.0, 0.05, 0.01) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Binary interaction parameter between CO2 and hydrocarbons.
     */
    BIP_CO2_HC(0.08, 0.18, 0.12) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Binary interaction parameter between N2 and hydrocarbons.
     */
    BIP_N2_HC(0.02, 0.12, 0.05) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Volume shift multiplier for C7+ pseudo-components.
     */
    VOLUME_SHIFT_C7PLUS(0.8, 1.2, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Critical temperature multiplier for C7+ pseudo-components.
     */
    TC_MULTIPLIER_C7PLUS(0.95, 1.05, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Critical pressure multiplier for C7+ pseudo-components.
     */
    PC_MULTIPLIER_C7PLUS(0.95, 1.05, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Acentric factor multiplier for C7+ pseudo-components.
     */
    OMEGA_MULTIPLIER_C7PLUS(0.90, 1.10, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Plus fraction molecular weight adjustment.
     */
    PLUS_MOLAR_MASS_MULTIPLIER(0.90, 1.10, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Gamma distribution shape parameter (alpha) for Whitson characterization.
     */
    GAMMA_ALPHA(0.5, 4.0, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Minimum molecular weight (eta) for gamma distribution.
     */
    GAMMA_ETA(75.0, 95.0, 84.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Lohrenz-Bray-Clark viscosity correlation parameter A for heavy fraction. This multiplier adjusts the viscosity
     * contribution of C7+ components.
     */
    VISCOSITY_LBC_MULTIPLIER(0.8, 1.5, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Pedersen corresponding states viscosity correlation parameter. Adjusts the alpha parameter in the Pedersen
     * viscosity model.
     */
    VISCOSITY_PEDERSEN_ALPHA(0.5, 2.0, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * First CSP viscosity correction factor. Multiplies the critical-temperature scaling exponent in the PFCT/Pedersen
     * corresponding-states viscosity model.
     */
    VISCOSITY_CSP_1(0.2, 2.0, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Second CSP viscosity correction factor. Multiplies the critical-pressure scaling exponent in the PFCT/Pedersen
     * corresponding-states viscosity model.
     */
    VISCOSITY_CSP_2(0.2, 2.0, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Third CSP viscosity correction factor. Multiplies the molar-mass scaling exponent in the PFCT/Pedersen
     * corresponding-states viscosity model.
     */
    VISCOSITY_CSP_3(0.2, 2.0, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ,
    /**
     * Fourth CSP viscosity correction factor. Multiplies the alpha-density correction exponent in the PFCT/Pedersen
     * corresponding-states viscosity model.
     */
    VISCOSITY_CSP_4(0.2, 2.0, 1.0) {

        @Override
        public void applyToFluid(SystemInterface fluid, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
    ;

    private final double lowerBound;

    private final double upperBound;

    private final double initialGuess;

    RegressionParameter(double lowerBound, double upperBound, double initialGuess) {
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.initialGuess = initialGuess;
    }

    public double[] getDefaultBounds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Apply this parameter value to a fluid system.
     *
     * @param fluid the fluid to modify
     * @param value the parameter value to apply
     */
    public abstract void applyToFluid(SystemInterface fluid, double value);

    /**
     * Applies one CSP viscosity correction factor to every initialized phase.
     *
     * @param fluid thermodynamic system to modify
     * @param index correction factor index, from 0 to 3
     * @param value correction factor value
     */
    private static void applyCspViscosityCorrectionFactor(SystemInterface fluid, int index, double value) {
        for (int phaseIndex = 0; phaseIndex < fluid.getMaxNumberOfPhases(); phaseIndex++) {
            PhysicalProperties physicalProperties = fluid.getPhase(phaseIndex).getPhysicalProperties();
            if (!physicalProperties.isPFCTViscosityModel()) {
                physicalProperties.setViscosityModel("PFCT");
            }
            physicalProperties.setCspViscosityCorrectionFactor(index, value);
        }
    }
}
