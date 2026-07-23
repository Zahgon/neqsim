/*
 * ComponentSrkCPAMM.java
 *
 * Component class for the Maribo-Mogensen electrolyte CPA model.
 */
package neqsim.thermo.component;

import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseCPAInterface;
import neqsim.thermo.phase.PhaseElectrolyteCPAMM;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.util.constants.IonParametersMM;

/**
 * Component class for the Maribo-Mogensen electrolyte CPA (e-CPA) model.
 *
 * <p>
 * This class extends ComponentSrkCPA to add support for:
 * </p>
 * <ul>
 * <li>Temperature-dependent ion-solvent interaction parameters</li>
 * <li>Born radius calculations using empirical correlations</li>
 * <li>Ion-specific parameters from the Maribo-Mogensen thesis</li>
 * <li>Complete thermodynamic derivatives for electrolyte contributions</li>
 * </ul>
 *
 * <p>
 * The ion-solvent interaction energy follows:
 * </p>
 *
 * <pre>
 * ΔU_iw(T) = u⁰_iw + uᵀ_iw × (T - 298.15)
 * </pre>
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentSrkCPAMM extends ComponentSrkCPA {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    // Physical constants
    /**
     * Vacuum permittivity [F/m].
     */
    private static final double EPSILON_0 = 8.854187817e-12;

    /**
     * Elementary charge [C].
     */
    private static final double E_CHARGE = 1.602176634e-19;

    /**
     * Avogadro's number [1/mol].
     */
    private static final double N_A = ThermodynamicConstantsInterface.avagadroNumber;

    /**
     * Boltzmann constant [J/K].
     */
    private static final double K_B = ThermodynamicConstantsInterface.R / N_A;

    /**
     * Gas constant [J/(mol·K)].
     */
    private static final double R = ThermodynamicConstantsInterface.R;

    /**
     * Ion-solvent interaction parameter at reference temperature [K].
     */
    private double u0_iw = 0.0;

    /**
     * Temperature coefficient of ion-solvent interaction [K/K].
     */
    private double uT_iw = 0.0;

    /**
     * Born radius [Å].
     */
    private double bornRadius = 0.0;

    /**
     * Flag indicating if this component has MM ion parameters.
     */
    private boolean hasMMParameters = false;

    /**
     * Constructor for ComponentSrkCPAMM.
     *
     * @param name Name of component
     * @param moles Total number of moles of component
     * @param molesInPhase Number of moles in phase
     * @param compIndex Index number of component in phase object component array
     * @param phase Phase object
     */
    public ComponentSrkCPAMM(String name, double moles, double molesInPhase, int compIndex, PhaseInterface phase) {
        super(name, moles, molesInPhase, compIndex, phase);
        initMMParameters(name);
    }

    /**
     * Initialize Maribo-Mogensen parameters from the ion database.
     *
     * <p>
     * For ions, the following parameters are set:
     * </p>
     * <ul>
     * <li>Ion-solvent interaction energy ΔU_iw from MM thesis Table 6.11</li>
     * <li>Born radius from empirical correlations</li>
     * <li>Lennard-Jones diameter σ</li>
     * <li>SRK b parameter: b = (α × σ³ + β) following Furst correlation</li>
     * <li>SRK a parameter: set to ~0 for ions (no van der Waals attraction)</li>
     * </ul>
     *
     * @param name component name
     */
    private void initMMParameters(String name) {
        IonParametersMM.IonData ionData = IonParametersMM.getIonData(name);
        if (ionData != null) {
            this.u0_iw = ionData.u0_iw;
            this.uT_iw = ionData.uT_iw;
            this.bornRadius = ionData.getBornRadius();
            this.hasMMParameters = true;
            // Ions do not participate in hydrogen-bond association; disable CPA for ions.
            // The CPA association equilibrium should only involve self-associating molecules
            // (water, alcohols). Without this, adding ions reduces the water mole fraction,
            // which changes water's association equilibrium and creates an unphysical penalty
            // of ~-1.5 in ln(gamma_pm) at 1 molal.
            this.cpaon = 0;
            // Override Lennard-Jones diameter if we have better data
            if (ionData.sigma > 0) {
                this.setLennardJonesMolecularDiameter(ionData.sigma);
                // Calculate ion b parameter from ionic diameter (same approach as Furst)
                // b = α × σ³ + β, using FurstElectrolyteConstants for CPA
                double sigma = ionData.sigma;
                double ionB = (neqsim.thermo.util.constants.FurstElectrolyteConstants.furstParamsCPA[0] * Math.pow(sigma, 3.0) + neqsim.thermo.util.constants.FurstElectrolyteConstants.furstParamsCPA[1]) * 1e5;
                this.setb(ionB);
                // Ion a parameter is essentially zero (no van der Waals attraction)
                this.seta(1.0e-35);
            }
        } else if (getIonicCharge() != 0) {
            // For ions without specific parameters, use empirical Born radius
            double sigma = getLennardJonesMolecularDiameter();
            if (sigma > 0) {
                if (getIonicCharge() > 0) {
                    this.bornRadius = 0.5 * sigma + 0.1;
                } else {
                    this.bornRadius = 0.5 * sigma + 0.85;
                }
            }
        }
    }

    /**
     * Stored log fugacity coefficient to avoid exp/log round-trip precision loss. For electrolyte systems, dF/dN can be
     * O(-800) for divalent ions, making Math.exp() underflow to 0 and Math.log(0) return -Infinity. This field stores the
     * raw value directly.
     */
    private double storedLogFugCoeff = 0.0;

    @Override
    public double fugcoef(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLogFugacityCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ComponentSrkCPAMM clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIonSolventInteractionEnergy(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIonSolventInteractionEnergydT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBornRadius() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBornRadiusMeters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBornRadius(double radius) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getU0_iw() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setU0_iw(double u0_iw) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUT_iw() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUT_iw(double uT_iw) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasMMParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBornContribution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Electrolyte Contribution to Component Derivatives ====================
    /**
     * Check if phase is an electrolyte MM phase.
     *
     * @param phase the phase to check
     * @return the MM phase or null
     */
    private PhaseElectrolyteCPAMM getMMPhase(PhaseInterface phase) {
        if (phase instanceof PhaseElectrolyteCPAMM) {
            return (PhaseElectrolyteCPAMM) phase;
        }
        return null;
    }

    public double dFDebyeHuckeldN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFDebyeHuckeldNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFDebyeHuckeldNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFDebyeHuckeldNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Short-Range Ion-Solvent Methods (Furst FSR2 Framework)
    // ====================
    /**
     * Wi = dW/dn_i from the electrolyte mixing rule.
     */
    private double srWi = 0.0;

    /**
     * WiT = d²W/(dn_i dT) from the electrolyte mixing rule.
     */
    private double srWiT = 0.0;

    /**
     * epsi = d(eps)/dn_i = packing fraction composition derivative.
     */
    private double srEpsi = 0.0;

    /**
     * epsiV = d²(eps)/(dn_i dV).
     */
    private double srEpsiV = 0.0;

    /**
     * Initialize short-range parameters for this component from the electrolyte mixing rule.
     *
     * @param phase the MM phase
     * @param temperature temperature in K
     * @param pressure pressure in bar
     * @param numberOfComponents number of components
     */
    private void initSRParameters(PhaseElectrolyteCPAMM phase, double temperature, double pressure, int numberOfComponents) {
        if (!phase.isShortRangeOn()) {
            return;
        }
        srWi = phase.calcWi(getComponentNumber(), temperature, pressure, numberOfComponents);
        srWiT = phase.calcWiT(getComponentNumber(), temperature, pressure, numberOfComponents);
        // epsi = dEps/dn_i = N_A * pi/6 * sigma_i³ / V
        double V = phase.getMolarVolume() * 1e-5 * phase.getNumberOfMolesInPhase();
        if (V > 1e-30) {
            // m
            double sigma = getLennardJonesMolecularDiameter() * 1e-10;
            srEpsi = N_A * Math.PI / 6.0 * sigma * sigma * sigma / V;
            srEpsiV = -srEpsi / V;
        }
    }

    public double dFShortRangedN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFShortRangedNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFShortRangedNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFShortRangedNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Override dFdN Methods ====================
    @Override
    public double dFdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
