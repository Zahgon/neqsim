/*
 * PhaseElectrolyteCPAMM.java
 *
 * Electrolyte CPA phase implementation based on the Maribo-Mogensen PhD thesis:
 * "Development of an Electrolyte CPA Equation of State for Mixed Solvent Electrolytes" Technical
 * University of Denmark, 2014
 */
package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.component.ComponentSrkCPA;
import neqsim.thermo.component.ComponentSrkCPAMM;
import neqsim.thermo.mixingrule.ElectrolyteMixingRulesInterface;

/**
 * Electrolyte CPA (e-CPA) phase class implementing the Maribo-Mogensen model.
 *
 * <p>
 * The residual Helmholtz free energy is computed as:
 * </p>
 *
 * <pre>
 * A^res = A^SRK + A^Association + A^Debye-Hückel + A^Born
 * </pre>
 *
 * <p>
 * Key features of this model:
 * </p>
 * <ul>
 * <li>SRK cubic equation of state with CPA association term</li>
 * <li>Debye-Hückel theory for long-range electrostatic interactions (simpler than MSA)</li>
 * <li>Born solvation term with empirical Born radius correlations</li>
 * <li>Temperature-dependent ion-solvent interaction parameters</li>
 * </ul>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>Maribo-Mogensen, B. (2014). PhD Thesis, DTU Chemical Engineering.</li>
 * <li>Maribo-Mogensen et al., Ind. Eng. Chem. Res. 2012, 51, 5353-5363</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseElectrolyteCPAMM extends PhaseSrkCPA {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(PhaseElectrolyteCPAMM.class);

    // Physical constants
    /**
     * Vacuum permittivity [F/m] = [C²/(J·m)].
     */
    private static final double VACUUM_PERMITTIVITY = 8.854187817e-12;

    /**
     * Elementary charge [C].
     */
    private static final double ELECTRON_CHARGE = 1.60217662e-19;

    /**
     * Avogadro's number [1/mol].
     */
    private static final double AVOGADRO = ThermodynamicConstantsInterface.avagadroNumber;

    /**
     * Boltzmann constant [J/K].
     */
    private static final double BOLTZMANN = ThermodynamicConstantsInterface.R / AVOGADRO;

    // State variables for electrolyte terms
    /**
     * Solvent static permittivity (dielectric constant) [-].
     */
    protected double solventPermittivity = 80.0;

    /**
     * Temperature derivative of solvent permittivity [1/K].
     */
    protected double solventPermittivitydT = 0.0;

    /**
     * Second temperature derivative of solvent permittivity [1/K²].
     */
    protected double solventPermittivitydTdT = 0.0;

    /**
     * Mixture dielectric constant including ion contributions [-].
     */
    protected double mixturePermittivity = 80.0;

    /**
     * Debye screening length inverse (kappa) [1/m].
     */
    protected double kappa = 0.0;

    /**
     * Temperature derivative of kappa [1/(m·K)].
     */
    protected double kappadT = 0.0;

    /**
     * Born X factor: Σ(n_i * z_i² / R_Born,i) [mol/m].
     */
    protected double bornX = 0.0;

    /**
     * Ion-solvent short-range interaction parameter W [J/mol]. Calculated from wij mixing rule parameters which are
     * populated from ΔU_iw values.
     */
    protected double ionSolventW = 0.0;

    /**
     * Temperature derivative of W [J/(mol·K)].
     */
    protected double ionSolventWdT = 0.0;

    /**
     * Packing fraction η = (π N_A / 6V) Σ n_i σ_i³ [-].
     */
    protected double packingFraction = 0.0;

    /**
     * Volume derivative of packing fraction [1/m³].
     */
    protected double packingFractiondV = 0.0;

    /**
     * Mean closest-approach diameter for extended Debye-Hückel [m]. Computed as the charge-weighted average of ion LJ
     * diameters: d = Σ(n_i z_i² σ_i) / Σ(n_i z_i²).
     */
    protected double meanIonDiameter = 0.0;

    /**
     * DH screening factor τ(χ) = 3ψ(χ)/χ³ where χ = κd [-]. Reduces the primitive DH (DHLL) contribution to account for
     * finite ion size. τ = 1.0 recovers the DHLL; τ ≈ 0.6 at 1 molal NaCl.
     */
    protected double tauDH = 1.0;

    /**
     * Derivative of screening factor dτ/dχ [-]. Used for composition derivatives where κ changes significantly with added
     * ions.
     */
    protected double tauDHprime = 0.0;

    /**
     * Ion-solvent binary interaction parameters wij. These are populated from the ΔU_iw parameters from Maribo-Mogensen
     * thesis Table 6.11. Format: wij[i][j] where i is ion index and j is solvent index. Units: Kelvin (energy/R).
     */
    protected double[][] wij = null;

    /**
     * Temperature derivatives of ion-solvent wij parameters. wijT[i][j] = d(wij)/dT. Units: K/K (dimensionless).
     */
    protected double[][] wijT = null;

    // Control flags for electrolyte terms
    /**
     * Flag to enable/disable Debye-Hückel term.
     */
    protected boolean debyeHuckelOn = true;

    /**
     * Flag to enable/disable Born term.
     */
    protected boolean bornOn = true;

    /**
     * Flag to enable/disable short-range ion-solvent term. Uses the Furst electrolyte mixing rule correlation for wij
     * parameters, combined with the FSR2 Helmholtz framework. Enable this via setShortRangeOn(true).
     */
    protected boolean shortRangeOn = true;

    /**
     * Electrolyte mixing rule for computing W, Wi, WiT (Furst-style wij from Stokes diameter).
     */
    protected transient ElectrolyteMixingRulesInterface electrolyteMixingRule;

    /**
     * Short-range W parameter from electrolyte mixing rule [m³·mol].
     */
    protected double srW = 0.0;

    /**
     * Temperature derivative of W [m³·mol/K].
     */
    protected double srWT = 0.0;

    /**
     * Second temperature derivative of W [m³·mol/K²].
     */
    protected double srWTT = 0.0;

    /**
     * Constructor for PhaseElectrolyteCPAMM.
     */
    public PhaseElectrolyteCPAMM() {
        electrolyteMixingRule = mixSelect.getElectrolyteMixingRule(this);
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhaseElectrolyteCPAMM clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initElectrolyteProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcMeanIonDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double psiDH(double u) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double psiDHprime(double u) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double calcTauDH(double chi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double calcTauDHprime(double chi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTauDH() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTauDHprime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeanIonDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initMixingRuleWij() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWijT(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Dielectric Constant Mixing Rules ====================
    /**
     * Dielectric constant mixing rule options for mixed solvents.
     *
     * <p>
     * Based on Zuber et al. (2014), Fluid Phase Equilibria 376, 116-123 and Maribo-Mogensen (2014).
     * </p>
     */
    public enum DielectricMixingRule {

        /**
         * Molar average: ε_mix = Σ(x_i × ε_i). Simple linear mixing. Thermodynamically consistent with complete
         * derivatives.
         */
        MOLAR_AVERAGE,
        /**
         * Volume average: ε_mix = Σ(φ_i × ε_i). Better for water-glycol mixtures. φ_i is volume fraction based on molar
         * volumes.
         */
        VOLUME_AVERAGE,
        /**
         * Looyenga: ε_mix^(1/3) = Σ(φ_i × ε_i^(1/3)). Theoretical basis for polar molecule mixtures. Reference: Looyenga
         * (1965), Physica 31, 401-406.
         */
        LOOYENGA,
        /**
         * Oster: Specifically designed for water-alcohol mixtures. Reference: Oster (1946), J. Am. Chem. Soc. 68,
         * 2036-2041.
         */
        OSTER,
        /**
         * Lichtenecker-Rother: ε_mix = ε₁^φ₁ × ε₂^φ₂. Good for binary systems. Reference: Lichtenecker (1926), Phys. Z. 27,
         * 115.
         */
        LICHTENECKER
    }

    /**
     * Current dielectric mixing rule.
     */
    protected DielectricMixingRule dielectricMixingRule = DielectricMixingRule.MOLAR_AVERAGE;

    public void setDielectricMixingRule(DielectricMixingRule rule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DielectricMixingRule getDielectricMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSolventPermittivity(double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate solvent permittivity using molar average mixing rule.
     *
     * <pre>
     * ε_mix = Σ(x_i × ε_i) / Σ(x_i)
     * </pre>
     *
     * @param T temperature [K]
     * @return solvent permittivity [-]
     */
    private double calcSolventPermittivityMolarAvg(double T) {
        double sumEps = 0.0;
        double sumMoles = 1e-50;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                sumEps += componentArray[i].getNumberOfMolesInPhase() * componentArray[i].getDielectricConstant(T);
                sumMoles += componentArray[i].getNumberOfMolesInPhase();
            }
        }
        return sumEps / sumMoles;
    }

    /**
     * Calculate solvent permittivity using volume average mixing rule.
     *
     * <pre>
     * ε_mix = Σ(φ_i × ε_i)
     * where φ_i = (n_i × V_i) / Σ(n_j × V_j) is the volume fraction
     * </pre>
     *
     * <p>
     * This gives better accuracy for water-glycol mixtures (2.4% avg error vs 4.2% for molar average) based on Ma et al.
     * (2010) data.
     * </p>
     *
     * @param T temperature [K]
     * @return solvent permittivity [-]
     */
    private double calcSolventPermittivityVolumeAvg(double T) {
        double totalVolume = 1e-50;
        double weightedSum = 0.0;
        // First pass: calculate total molar volume
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                // Use critical volume as approximation for molar volume (Vc in L/mol)
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    // Default to water-like
                    molarVolume = 18.0;
                }
                totalVolume += moles * molarVolume;
            }
        }
        // Second pass: calculate volume-weighted average
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                double volumeFraction = (moles * molarVolume) / totalVolume;
                weightedSum += volumeFraction * componentArray[i].getDielectricConstant(T);
            }
        }
        return weightedSum;
    }

    /**
     * Calculate solvent permittivity using Looyenga mixing rule.
     *
     * <pre>
     * ε_mix^(1/3) = Σ(φ_i × ε_i^(1/3))
     * </pre>
     *
     * <p>
     * The Looyenga equation has theoretical basis for polar molecule mixtures and works well for water-organic systems.
     * </p>
     *
     * @param T temperature [K]
     * @return solvent permittivity [-]
     */
    private double calcSolventPermittivityLooyenga(double T) {
        double totalVolume = 1e-50;
        double cubicRootSum = 0.0;
        // First pass: calculate total volume
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                totalVolume += moles * molarVolume;
            }
        }
        // Second pass: calculate Looyenga sum
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                double volumeFraction = (moles * molarVolume) / totalVolume;
                double eps_i = componentArray[i].getDielectricConstant(T);
                cubicRootSum += volumeFraction * Math.pow(eps_i, 1.0 / 3.0);
            }
        }
        return Math.pow(cubicRootSum, 3.0);
    }

    /**
     * Calculate solvent permittivity using Oster mixing rule.
     *
     * <p>
     * The Oster equation is specifically designed for water-alcohol mixtures. It accounts for the non-ideal mixing
     * behavior of polar solvents.
     * </p>
     *
     * <pre>
     * ε_mix = ε₁×φ₁ + ε₂×φ₂ + k×φ₁×φ₂×(ε₁ - ε₂)
     * </pre>
     *
     * <p>
     * where k is an interaction parameter (typically -0.2 to -0.5 for water-alcohol).
     * </p>
     *
     * @param T temperature [K]
     * @return solvent permittivity [-]
     */
    private double calcSolventPermittivityOster(double T) {
        // For systems with more than 2 solvents, fall back to volume average
        int solventCount = 0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                solventCount++;
            }
        }
        if (solventCount != 2) {
            return calcSolventPermittivityVolumeAvg(T);
        }
        // Find the two solvents and their properties
        double[] eps = new double[2];
        double[] phi = new double[2];
        double totalVolume = 0.0;
        int idx = 0;
        // Calculate volumes
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0 && idx < 2) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                eps[idx] = componentArray[i].getDielectricConstant(T);
                phi[idx] = moles * molarVolume;
                totalVolume += phi[idx];
                idx++;
            }
        }
        // Normalize volume fractions
        phi[0] /= totalVolume;
        phi[1] /= totalVolume;
        // Oster interaction parameter (empirical, typically -0.3 for water-methanol)
        double k = -0.3;
        // Oster equation
        return eps[0] * phi[0] + eps[1] * phi[1] + k * phi[0] * phi[1] * (eps[0] - eps[1]);
    }

    /**
     * Calculate solvent permittivity using Lichtenecker-Rother mixing rule.
     *
     * <pre>
     * ln(ε_mix) = Σ(φ_i × ln(ε_i))
     * </pre>
     *
     * <p>
     * This is equivalent to: ε_mix = ε₁^φ₁ × ε₂^φ₂ × ...
     * </p>
     *
     * @param T temperature [K]
     * @return solvent permittivity [-]
     */
    private double calcSolventPermittivityLichtenecker(double T) {
        double totalVolume = 1e-50;
        double logSum = 0.0;
        // First pass: calculate total volume
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                totalVolume += moles * molarVolume;
            }
        }
        // Second pass: calculate log-weighted sum
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                double volumeFraction = (moles * molarVolume) / totalVolume;
                double eps_i = componentArray[i].getDielectricConstant(T);
                if (eps_i > 0) {
                    logSum += volumeFraction * Math.log(eps_i);
                }
            }
        }
        return Math.exp(logSum);
    }

    public double calcSolventPermittivitydT(double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Molar average temperature derivative.
     *
     * @param T temperature [K]
     * @return dε/dT [1/K]
     */
    private double calcSolventPermittivitydTMolarAvg(double T) {
        double sumEpsdT = 0.0;
        double sumMoles = 1e-50;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                sumEpsdT += componentArray[i].getNumberOfMolesInPhase() * componentArray[i].getDielectricConstantdT(T);
                sumMoles += componentArray[i].getNumberOfMolesInPhase();
            }
        }
        return sumEpsdT / sumMoles;
    }

    /**
     * Volume average temperature derivative.
     *
     * @param T temperature [K]
     * @return dε/dT [1/K]
     */
    private double calcSolventPermittivitydTVolumeAvg(double T) {
        double totalVolume = 1e-50;
        double weightedSumdT = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                totalVolume += moles * molarVolume;
            }
        }
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                double volumeFraction = (moles * molarVolume) / totalVolume;
                weightedSumdT += volumeFraction * componentArray[i].getDielectricConstantdT(T);
            }
        }
        return weightedSumdT;
    }

    /**
     * Looyenga temperature derivative.
     *
     * <pre>
     * d(ε^(1/3))/dT = Σ(φ_i × (1/3) × ε_i^(-2/3) × dε_i/dT)
     * dε/dT = 3 × ε^(2/3) × d(ε^(1/3))/dT
     * </pre>
     *
     * @param T temperature [K]
     * @return dε/dT [1/K]
     */
    private double calcSolventPermittivitydTLooyenga(double T) {
        double totalVolume = 1e-50;
        double cubicRootSum = 0.0;
        double cubicRootSumdT = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                totalVolume += moles * molarVolume;
            }
        }
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                double volumeFraction = (moles * molarVolume) / totalVolume;
                double eps_i = componentArray[i].getDielectricConstant(T);
                double eps_i_dT = componentArray[i].getDielectricConstantdT(T);
                cubicRootSum += volumeFraction * Math.pow(eps_i, 1.0 / 3.0);
                cubicRootSumdT += volumeFraction * (1.0 / 3.0) * Math.pow(eps_i, -2.0 / 3.0) * eps_i_dT;
            }
        }
        // ε_mix = (cubicRootSum)³, so dε/dT = 3 × (cubicRootSum)² × d(cubicRootSum)/dT
        return 3.0 * Math.pow(cubicRootSum, 2.0) * cubicRootSumdT;
    }

    /**
     * Lichtenecker temperature derivative.
     *
     * <pre>
     * d(ln ε)/dT = Σ(φ_i × (1/ε_i) × dε_i/dT)
     * dε/dT = ε × d(ln ε)/dT
     * </pre>
     *
     * @param T temperature [K]
     * @return dε/dT [1/K]
     */
    private double calcSolventPermittivitydTLichtenecker(double T) {
        double totalVolume = 1e-50;
        double logSum = 0.0;
        double logSumdT = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                totalVolume += moles * molarVolume;
            }
        }
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                double volumeFraction = (moles * molarVolume) / totalVolume;
                double eps_i = componentArray[i].getDielectricConstant(T);
                double eps_i_dT = componentArray[i].getDielectricConstantdT(T);
                if (eps_i > 0) {
                    logSum += volumeFraction * Math.log(eps_i);
                    logSumdT += volumeFraction * eps_i_dT / eps_i;
                }
            }
        }
        // ε = exp(logSum), so dε/dT = ε × d(logSum)/dT
        return Math.exp(logSum) * logSumdT;
    }

    /**
     * Oster temperature derivative.
     *
     * @param T temperature [K]
     * @return dε/dT [1/K]
     */
    private double calcSolventPermittivitydTOster(double T) {
        // For non-binary systems, fall back to volume average
        int solventCount = 0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                solventCount++;
            }
        }
        if (solventCount != 2) {
            return calcSolventPermittivitydTVolumeAvg(T);
        }
        double[] eps = new double[2];
        double[] epsdT = new double[2];
        double[] phi = new double[2];
        double totalVolume = 0.0;
        int idx = 0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0 && idx < 2) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                eps[idx] = componentArray[i].getDielectricConstant(T);
                epsdT[idx] = componentArray[i].getDielectricConstantdT(T);
                phi[idx] = moles * molarVolume;
                totalVolume += phi[idx];
                idx++;
            }
        }
        phi[0] /= totalVolume;
        phi[1] /= totalVolume;
        double k = -0.3;
        // dε/dT = dε₁/dT×φ₁ + dε₂/dT×φ₂ + k×φ₁×φ₂×(dε₁/dT - dε₂/dT)
        return epsdT[0] * phi[0] + epsdT[1] * phi[1] + k * phi[0] * phi[1] * (epsdT[0] - epsdT[1]);
    }

    public double calcSolventPermittivitydTdT(double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Composition Derivatives of Dielectric Constant ====================
    public double calcSolventPermittivitydn(int k, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Molar average composition derivative.
     *
     * <pre>
     * ε = Σ(n_i × ε_i) / Σ(n_i)
     * dε/dn_k = (ε_k - ε) / n_solvent
     * </pre>
     *
     * @param k component index
     * @param T temperature [K]
     * @return dε/dn_k [-]
     */
    private double calcSolventPermittivitydnMolarAvg(int k, double T) {
        double sumMoles = 1e-50;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                sumMoles += componentArray[i].getNumberOfMolesInPhase();
            }
        }
        double eps_k = componentArray[k].getDielectricConstant(T);
        return (eps_k - solventPermittivity) / sumMoles;
    }

    /**
     * Volume average composition derivative.
     *
     * <pre>
     * ε = Σ(φ_i × ε_i) where φ_i = (n_i × V_i) / Σ(n_j × V_j)
     * dε/dn_k = V_k × (ε_k - ε) / Σ(n_j × V_j)
     * </pre>
     *
     * @param k component index
     * @param T temperature [K]
     * @return dε/dn_k [-]
     */
    private double calcSolventPermittivitydnVolumeAvg(int k, double T) {
        double totalVolume = 1e-50;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                totalVolume += moles * molarVolume;
            }
        }
        double V_k = componentArray[k].getCriticalVolume();
        if (V_k <= 0) {
            V_k = 18.0;
        }
        double eps_k = componentArray[k].getDielectricConstant(T);
        return V_k * (eps_k - solventPermittivity) / totalVolume;
    }

    /**
     * Looyenga composition derivative.
     *
     * <pre>
     * ε^(1/3) = Σ(φ_i × ε_i^(1/3))
     * d(ε^(1/3))/dn_k = V_k × (ε_k^(1/3) - ε^(1/3)) / Σ(n_j × V_j)
     * dε/dn_k = 3 × ε^(2/3) × d(ε^(1/3))/dn_k
     * </pre>
     *
     * @param k component index
     * @param T temperature [K]
     * @return dε/dn_k [-]
     */
    private double calcSolventPermittivitydnLooyenga(int k, double T) {
        double totalVolume = 1e-50;
        double cubicRootSum = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                totalVolume += moles * molarVolume;
                // Will normalize later
                double volumeFraction = moles * molarVolume;
                double eps_i = componentArray[i].getDielectricConstant(T);
                // Placeholder
                cubicRootSum += volumeFraction * Math.pow(eps_i, 1.0 / 3.0) / totalVolume;
            }
        }
        // Recalculate properly
        cubicRootSum = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                double volumeFraction = (moles * molarVolume) / totalVolume;
                double eps_i = componentArray[i].getDielectricConstant(T);
                cubicRootSum += volumeFraction * Math.pow(eps_i, 1.0 / 3.0);
            }
        }
        double V_k = componentArray[k].getCriticalVolume();
        if (V_k <= 0) {
            V_k = 18.0;
        }
        double eps_k = componentArray[k].getDielectricConstant(T);
        // d(ε^(1/3))/dn_k
        double dCubicRootSumdn_k = V_k * (Math.pow(eps_k, 1.0 / 3.0) - cubicRootSum) / totalVolume;
        // dε/dn_k = 3 × (cubicRootSum)² × d(cubicRootSum)/dn_k
        return 3.0 * Math.pow(cubicRootSum, 2.0) * dCubicRootSumdn_k;
    }

    /**
     * Lichtenecker composition derivative.
     *
     * <pre>
     * ln(ε) = Σ(φ_i × ln(ε_i))
     * d(ln ε)/dn_k = V_k × (ln(ε_k) - ln(ε)) / Σ(n_j × V_j)
     * dε/dn_k = ε × d(ln ε)/dn_k
     * </pre>
     *
     * @param k component index
     * @param T temperature [K]
     * @return dε/dn_k [-]
     */
    private double calcSolventPermittivitydnLichtenecker(int k, double T) {
        double totalVolume = 1e-50;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                if (molarVolume <= 0) {
                    molarVolume = 18.0;
                }
                totalVolume += moles * molarVolume;
            }
        }
        double V_k = componentArray[k].getCriticalVolume();
        if (V_k <= 0) {
            V_k = 18.0;
        }
        double eps_k = componentArray[k].getDielectricConstant(T);
        if (eps_k <= 0 || solventPermittivity <= 0) {
            return 0.0;
        }
        // d(ln ε)/dn_k
        double dLogEpsdn_k = V_k * (Math.log(eps_k) - Math.log(solventPermittivity)) / totalVolume;
        // dε/dn_k = ε × d(ln ε)/dn_k
        return solventPermittivity * dLogEpsdn_k;
    }

    public double calcSolventPermittivitydndT(int k, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSolventPermittivitydndn(int k, int l, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcMixturePermittivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcIonicPackingFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcKappa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcKappadT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcBornX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcBornRadius(double sigma, int charge) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Packing Fraction ====================
    public double calcPackingFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcPackingFractiondV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPackingFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPackingFractiondV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Ion-Solvent Interaction Parameter W ====================
    public double calcIonSolventW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcIonSolventWdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Helmholtz Free Energy Terms ====================
    public double FDebyeHuckel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFDebyeHuckeldT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFDebyeHuckeldV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBorn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornDD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornDX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Short-Range Ion-Solvent Term (MM Formula) ====================
    public double FShortRange() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -- FSR2 partial derivatives with respect to W, V, eps --
    public double FSR2W() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2V() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2eps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -- Second order partial derivatives --
    public double FSR2VV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2epsV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2epseps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2VW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2epsW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -- Third order partial derivatives --
    public double FSR2VVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2epsepsV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2VVeps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2epsepseps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -- Total FSR2 derivatives with respect to T and V --
    public double dFShortRangedT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFShortRangedTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFShortRangedV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFShortRangedVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFShortRangedVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFShortRangedTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -- Electrolyte mixing rule accessor methods --
    public double calcWi(int compNumb, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcMMWi(int compNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcMMWiT(int compNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcWiT(int compNumb, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcWij(int i, int j, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ElectrolyteMixingRulesInterface getElectrolyteMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSrW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSrWT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFDebyeHuckeldVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFDebyeHuckeldVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFDebyeHuckeldTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFDebyeHuckeldTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Override methods for total Helmholtz energy ====================
    @Override
    public double getF() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Getters and Setters ====================
    public double getSolventPermittivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSolventPermittivitydT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMixturePermittivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getKappa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDebyeLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBornX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIonSolventW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Helper methods for component derivatives ====================
    public double FDebyeHuckelX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcIonicStrengthSum() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FDebyeHuckelN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornXT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDebyeHuckelOn(boolean on) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBornOn(boolean on) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShortRangeOn(boolean on) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShortRangeOn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDebyeHuckelOn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isBornOn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
