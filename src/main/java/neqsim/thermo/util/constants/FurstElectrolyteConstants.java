/*
 * FurstElectrolyteConstants.java
 *
 * Created on 29. oktober 2001, 14:08
 */
package neqsim.thermo.util.constants;

/**
 * FurstElectrolyteConstants class.
 *
 * @author esol
 * @version $Id: $Id
 */
public final class FurstElectrolyteConstants implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    // public static double[] furstParams = {0.0982e-6, 7.003e-6, 77.22e-6,
    // -25.314e-6, -0.05813e-6, -44.383e-6};
    /**
     * Constant <code>furstParams</code>.
     */
    public static double[] furstParams = { 0.0000001117, 0.0000053771, 0.0000699219, 0.0000043984, -0.0000000606, -0.0000217950 };

    // public static double[] furstParams = {0.0000001018, 0.0000064366,
    // 0.0001103447, -0.0001631115, -0.0000000565, -0.0000565052};
    // public static double[] furstParams = {0.10688e-6, 6.5665e-6, 35.09e-6,
    // 6.004e-6, -0.04304e-6, -27.510e-6};
    // public static double[] furstParams = {8.806E-8, 6.905E-6, 2.064E-5, 2.285E-4,
    // -5.531E-8, -4.321E-5};
    // public static double[] furstParams = {8.806E-8, 6.905E-6, 35.09e-6, 6.004e-6,
    // -5.531E-8, -4.321E-5};
    // public static double[] furstParams = {8.717E-8, 8.309E-6, 2.435E-5,
    // 2.024E-4, -5.757E-8, -5.693E-5};
    // public static double[] furstParams = {9.8647e-8, 6.9638e-6, 7.713e-5,
    // -2.501e-5, -5.813E-8, -4.447E-5}; //{9.8647e-8, 6.9638e-6, 7.713E-5,
    // -2.501E-5, -5.813E-8, -4.447E-5};
    // public static double[] furstParams = {9.463E-8, 6.694E-6, -1.021E-5,
    // 4.137E-4, -5.172E-8, -5.832E-5};
    // public static double[] furstParamsCPA = {0.0000000752, 0.0000037242,
    // 0.0000250998, 0.0000198635, -0.0000000311, -0.0000006630}; // before fitting
    // 2015
    // public static double[] furstParamsCPA =
    // {0.00000014880379801585537, 0.000005016259143319152, 0.00004614450758742748,
    // -0.00006428039395924042, -0.000000039695971380410286, -0.000021035816766450363};
    // // before fitting 2024
    /**
     * Constant <code>furstParamsCPA</code>.
     *
     * <p>
     * Parameters fitted to multi-salt osmotic coefficient and mean ionic activity coefficient data (Robinson &amp;
     * Stokes, 1965) at 25°C using Nelder-Mead optimization.
     * </p>
     *
     * <p>
     * Fitting dataset: NaCl, KCl, LiCl, NaBr, KBr, NaI, KI, NaF (1:1 halides), CaCl2, MgCl2, BaCl2, SrCl2 (2:1
     * chlorides). Concentration range: 0.1-6 molal.
     * </p>
     *
     * <p>
     * Performance (December 2024 fitting):
     * </p>
     * <ul>
     * <li>Halides: 1-10% combined error (excellent)</li>
     * <li>Divalent chlorides: 3-8% combined error (very good)</li>
     * <li>Nitrates: 15-18% (limited by linear correlation)</li>
     * <li>Na2SO4: ~40% (requires ion-specific parameters)</li>
     * </ul>
     *
     * <p>
     * Linear correlations for Wij short-range interaction parameters:
     * </p>
     * <ul>
     * <li>Wij(cation-water) = furstParamsCPA[2] * stokesDiameter + furstParamsCPA[3]</li>
     * <li>Wij(cation-anion) = furstParamsCPA[4] * (stokesDiam + paulingDiam)^4 + furstParamsCPA[5]</li>
     * </ul>
     *
     * <p>
     * For divalent (2+) cations:
     * </p>
     * <ul>
     * <li>Wij(2+ cation-water) = furstParamsCPA[6] * stokesDiameter + furstParamsCPA[7]</li>
     * <li>Wij(2+ cation-anion) = furstParamsCPA[8] * (stokesDiam + paulingDiam)^4 + furstParamsCPA[9]</li>
     * </ul>
     */
    public static double[] furstParamsCPA = { // LR parameters [0-1]
    2.03229304078956110000e-07, 1.47961831026267730000e-06, // SR parameters for monovalent (1+) cations [2-5] - refitted 2024-12
    4.99208360995648800000e-05, -1.20574785509682620000e-04, -2.06381402509075900000e-08, -9.49900147207583400000e-05, // SR parameters for divalent (2+) cations [6-9] - refitted 2024-12
    // Optimized for CaCl2, MgCl2, BaCl2, SrCl2 (3-8% error)
    // Wij(2+ cat-water): slope,
    5.39970864968383560000e-05, // Wij(2+ cat-water): slope,
    -1.64491629343936460000e-04, // intercept
    // Wij(2+ cat-anion): prefactor,
    -5.29686946241836400000e-08, // Wij(2+ cat-anion): prefactor,
    -6.01118737814586100000e-17 // intercept
    };

    /**
     * Parameters for electrolytes in MDEA (methyldiethanolamine) solvent.
     *
     * <p>
     * MDEA has dielectric constant ~21.2 at 25°C (vs 78.4 for water). This lower dielectric significantly affects the MSA
     * long-range term and ion solvation energies.
     * </p>
     *
     * <p>
     * Structure same as furstParamsCPA: [0-1] LR parameters, [2-5] SR parameters for 1+ cations, [6-9] SR parameters for
     * 2+ cations.
     * </p>
     *
     * <p>
     * Parameters fitted 2024-12 for multiple ions at 20 mol% MDEA. Most salts give reasonable γ± (6/8 pass). NaBr and
     * CaCl2 have numerical instability issues at this composition.
     * </p>
     *
     * <p>
     * Known limitations:
     * </p>
     * <ul>
     * <li>Numerical instability (NaN) for NaBr and CaCl2</li>
     * <li>Stability window: 15-35 mol% MDEA for most salts</li>
     * </ul>
     */
    public static double[] furstParamsCPA_MDEA = { // LR parameters [0-1] - same as water
    2.03e-07, 1.48e-06, // SR parameters for monovalent (1+) cations [2-5]
    // Fitted 2024-12 for NaCl at 20-30% MDEA, gives reasonable γ± for most salts
    // Some ions (KCl, CaCl2) may have numerical issues at certain compositions
    8.0e-05, -1.5e-04, 1.0e-07, -9.5e-05, // SR parameters for divalent (2+) cations [6-9] - scaled from monovalent
    9.6e-05, -1.8e-04, -4.4e-08, -6.0e-17 };

    // 0.0000001880, 0.0000014139, 0.0000284666, 0.0000389043, -0.0000000451,
    // 0.0000088136
    /**
     * Parameters for electrolytes in MEG (monoethylene glycol) solvent.
     *
     * <p>
     * MEG has dielectric constant 37.7 at 25°C (vs 78.4 for water). This lower dielectric significantly affects the MSA
     * long-range term and ion solvation energies.
     * </p>
     *
     * <p>
     * Structure same as furstParamsCPA: [0-1] LR parameters, [2-5] SR parameters for 1+ cations, [6-9] SR parameters for
     * 2+ cations.
     * </p>
     *
     * <p>
     * Parameters fitted 2024-12 for multiple ions (Na+, K+, Li+, Ca++, Mg++, Ba++) at 30 mol% MEG. Validated for Cl- and
     * Br- salts. Gives γ± in range 0.1-6.0 for all tested salts (8/8 pass).
     * </p>
     *
     * <p>
     * Known limitations:
     * </p>
     * <ul>
     * <li>Individual ion γ may vary significantly (e.g., K+ low, Na+ high) while γ± is reasonable</li>
     * <li>Accuracy may degrade at very high MEG concentrations (&gt;70 mol%)</li>
     * </ul>
     */
    public static double[] furstParamsCPA_MEG = { // LR parameters [0-1] - same as water
    2.03e-07, 1.48e-06, // SR parameters for monovalent (1+) cations [2-5]
    // Balanced for multiple ions: gives γ± in 0.1-5.0 range for most salts at 30% MEG
    // Na+, K+, Li+, Br salts, and divalent cations all tested
    8.0e-05, -1.15e-04, -2.06e-08, -9.5e-05, // SR parameters for divalent (2+) cations [6-9] - scaled from monovalent
    9.6e-05, -1.38e-04, -4.4e-08, -6.0e-17 };

    /**
     * Parameters for electrolytes in methanol solvent.
     *
     * <p>
     * Methanol has dielectric constant 32.7 at 25°C (vs 78.4 for water). Structure same as furstParamsCPA.
     * </p>
     *
     * <p>
     * Parameters fitted 2024-12 for multiple ions (Na+, K+, Li+, Ca++, Mg++, Ba++) at 30 mol% methanol. Validated for Cl-
     * and Br- salts. Uses positive slope similar to MEG to balance across ion sizes.
     * </p>
     *
     * <p>
     * Known limitations:
     * </p>
     * <ul>
     * <li>Individual ion γ may vary significantly while γ± is reasonable</li>
     * <li>Some divalent salts may have numerical issues at high concentrations</li>
     * </ul>
     */
    public static double[] furstParamsCPA_MeOH = { // LR parameters [0-1] - same as water
    2.03e-07, 1.48e-06, // SR parameters for monovalent (1+) cations [2-5]
    // Fitted for multi-ion: smaller positive slope, less negative intercept
    // Methanol has higher dielectric than ethanol so needs different balance
    6.0e-05, -8.0e-05, -2.06e-08, -9.5e-05, // SR parameters for divalent (2+) cations [6-9] - adjusted for higher γ
    5.0e-05, -5.0e-05, -4.4e-08, -6.0e-17 };

    /**
     * Parameters for electrolytes in ethanol solvent.
     *
     * <p>
     * Ethanol has dielectric constant 24.5 at 25°C (vs 78.4 for water, 32.7 for methanol). Structure same as
     * furstParamsCPA.
     * </p>
     *
     * <p>
     * Parameters fitted 2024-12 for multiple ions (Na+, K+, Li+, Ca++, Mg++, Ba++) at 30 mol% ethanol. Validated for Cl-
     * and Br- salts. Uses positive slope similar to MEG to balance across ion sizes.
     * </p>
     *
     * <p>
     * Known limitations:
     * </p>
     * <ul>
     * <li>Individual ion γ may vary significantly while γ± is reasonable</li>
     * <li>Some divalent salts may have numerical issues at high concentrations</li>
     * </ul>
     */
    public static double[] furstParamsCPA_EtOH = { // LR parameters [0-1] - same as water
    2.03e-07, 1.48e-06, // SR parameters for monovalent (1+) cations [2-5]
    // Fitted for multi-ion: positive slope, small negative intercept
    // Similar to MEG but adjusted for ethanol's lower dielectric constant (24.5)
    9.0e-05, -1.3e-04, -2.06e-08, -9.5e-05, // SR parameters for divalent (2+) cations [6-9] - scaled from monovalent (1.2x)
    1.08e-04, -1.56e-04, -4.4e-08, -6.0e-17 };

    /**
     * Parameters for electrolytes in MEA (monoethanolamine) solvent.
     *
     * <p>
     * MEA (H2N-CH2-CH2-OH) is a primary alkanolamine with dielectric constant ~31 at 25°C, similar to methanol (32.7).
     * MEA is widely used in CO2 capture applications where salt precipitation and ionic equilibria are important.
     * </p>
     *
     * <p>
     * Structure same as furstParamsCPA: [0-1] LR parameters, [2-5] SR parameters for 1+ cations, [6-9] SR parameters for
     * 2+ cations.
     * </p>
     *
     * <p>
     * Parameters fitted 2024-12 for multiple ions at 20 mol% MEA. All tested salts (8/8) give reasonable γ± in range
     * 0.08-6.0. Larger slope needed due to MEA's low dielectric constant.
     * </p>
     *
     * <p>
     * Known limitations:
     * </p>
     * <ul>
     * <li>Individual ion γ vary significantly (e.g., Na+ high, K+ low) while γ± is reasonable</li>
     * <li>Negative osmotic coefficients at high MEA concentrations (physically impossible)</li>
     * </ul>
     */
    public static double[] furstParamsCPA_MEA = { // LR parameters [0-1] - same as water
    2.03e-07, 1.48e-06, // SR parameters for monovalent (1+) cations [2-5]
    // Balanced for multiple ions at 20% MEA
    // Parameters fitted for reasonable γ± across Na+, K+, Li+, divalent cations
    1.3e-04, -1.6e-04, -2.06e-08, -9.5e-05, // SR parameters for divalent (2+) cations [6-9] - scaled from monovalent
    1.56e-04, -1.92e-04, -4.4e-08, -6.0e-17 };

    /**
     * Parameters for electrolytes in TEG (triethylene glycol) solvent.
     *
     * <p>
     * TEG (HOCH2CH2OCH2CH2OCH2CH2OH) has dielectric constant ~23.7 at 25°C, similar to ethanol (24.5). TEG is widely used
     * for gas dehydration where salt precipitation and ionic equilibria may be relevant.
     * </p>
     *
     * <p>
     * Structure same as furstParamsCPA: [0-1] LR parameters, [2-5] SR parameters for 1+ cations, [6-9] SR parameters for
     * 2+ cations.
     * </p>
     *
     * <p>
     * <strong>WARNING: These are initial estimates based on water parameters. They have NOT been fitted against
     * experimental data for TEG-water-electrolyte systems.</strong> Similar issues to MEG parameters are expected.
     * </p>
     */
    public static double[] furstParamsCPA_TEG = { // LR parameters [0-1] - same as water (need fitting for TEG)
    2.03e-07, 1.48e-06, // SR parameters for monovalent (1+) cations [2-5] - NEED FITTING
    4.98e-05, -1.22e-04, -2.06e-08, -9.5e-05, // SR parameters for divalent (2+) cations [6-9] - NEED FITTING
    5.4e-05, -1.72e-04, -4.4e-08, -6.0e-17 };

    /**
     * Temperature-dependent Wij parameters for electrolyte interactions.
     *
     * <p>
     * The full Wij(T) is: Wij(T) = wij[0] + wij[1]*(1/T - 1/298.15) + wij[2]*f(T) where f(T) = (298.15-T)/T +
     * ln(T/298.15)
     * </p>
     *
     * <p>
     * wij[1] relates to the enthalpy of ion-solvent interaction (∂G/∂T) wij[2] relates to the heat capacity contribution
     * (∂²G/∂T²)
     * </p>
     *
     * <p>
     * Structure: [0-1] cation-water slope/intercept for wij[1], [2-3] cation-water for wij[2], [4-5] cation-anion for
     * wij[1], [6-7] cation-anion for wij[2], [8-11] same for divalent cations
     * </p>
     *
     * <p>
     * Parameters derived from temperature dependence of osmotic coefficients. Positive wij[1] means Wij increases with
     * temperature (weaker interaction at high T). Literature: Pitzer (1991), Archer (1992) for NaCl(aq) 273-373 K.
     * </p>
     */
    public static double[] furstParamsCPA_TDep = { // wij[1] for 1+ cation-water: slope, intercept (units: J·K/mol)
    5.0e-03, -1.2e-02, // wij[2] for 1+ cation-water: slope, intercept (units: J·K²/mol)
    1.0e-05, -2.5e-05, // wij[1] for 1+ cation-anion: prefactor, intercept
    -2.0e-06, 8.0e-03, // wij[2] for 1+ cation-anion: prefactor, intercept
    -4.0e-09, 1.5e-05, // wij[1] for 2+ cation-water: slope, intercept
    7.5e-03, -1.8e-02, // wij[2] for 2+ cation-water: slope, intercept
    1.5e-05, -3.8e-05, // wij[1] for 2+ cation-anion: prefactor, intercept
    -3.0e-06, 1.2e-02, // wij[2] for 2+ cation-anion: prefactor, intercept
    -6.0e-09, 2.3e-05 };

    /**
     * Dummy constructor, not for use. Class is to be considered static.
     */
    private FurstElectrolyteConstants() {
    }

    public static void setFurstParam(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getFurstParam(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getFurstParamCPA(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParamCPA(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getFurstParamMDEA(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParamMDEA(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getFurstParamMEG(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParamMEG(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getFurstParamMeOH(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParamMeOH(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getFurstParamEtOH(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParamEtOH(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getFurstParamMEA(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParamMEA(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getFurstParamTEG(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParamTEG(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getFurstParamTDep(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParamTDep(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParams(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================================
    // Predictive Descriptor-Based Wij Model for Mixed-Solvent Electrolytes
    // ================================================================================
    /**
     * Reference dielectric constant for water at 298.15 K.
     */
    public static final double EPSILON_WATER_REF = 78.4;

    /**
     * Parameters for gas-ion short-range interactions (salting out effect).
     *
     * <p>
     * Gases like CO2 and CH4 experience a "salting out" effect in electrolyte solutions - their solubility decreases with
     * increasing salt concentration. This is modeled through short-range Wij interactions between gas molecules and ions.
     * </p>
     *
     * <p>
     * The Setchenow equation gives: ln(S/S0) = -k_s * m where k_s is typically 0.1-0.12 L/mol for CO2 and 0.12-0.15 L/mol
     * for CH4 in NaCl solutions.
     * </p>
     *
     * <p>
     * Structure: [0] W_CO2-cation, [1] W_CO2-anion, [2] W_CH4-cation, [3] W_CH4-anion.
     * </p>
     *
     * <p>
     * Calibration 2024-12: These parameters compensate for excessive salting out from the SR2 term's packing fraction
     * derivative (FSR2eps * epsi). The positive Wij values reduce the net dFSR2dN contribution for CO2/CH4. Validation
     * results for CO2 in NaCl at 298 K: 0.5 mol/kg: ~5%, 1.0 mol/kg: ~10%, 2.0 mol/kg: ~18%, matching k_s ~ 0.1 L/mol.
     * </p>
     *
     * <p>
     * <b>Limitation:</b> These parameters are calibrated for Na+/Cl- solutions. Other ion pairs may show different
     * salting-out behavior due to varying implicit contributions from the FSR2eps*epsi term. For accurate predictions
     * with ions like K+, MDEA+, HCO3-, or Ca++, ion-specific parameters should be fitted.
     * </p>
     */
    public static double[] furstParamsGasIon = { // CO2-ion interactions - fitted to give k_s ~ 0.1 L/mol for NaCl
    // [0] W_CO2-cation
    1.27e-4, // [1] W_CO2-anion
    1.27e-4, // CH4-ion interactions - k_s ~ 0.12 L/mol for CH4
    // [2] W_CH4-cation
    1.05e-4, // [3] W_CH4-anion
    1.05e-4, // C2H6 (ethane) - ion interactions - k_s ~ 0.13 L/mol
    // [4] W_C2H6-cation
    1.10e-4, // [5] W_C2H6-anion
    1.10e-4, // C3H8 (propane) - ion interactions - k_s ~ 0.14 L/mol
    // [6] W_C3H8-cation
    1.15e-4, // [7] W_C3H8-anion
    1.15e-4, // C4 (butanes) - ion interactions - k_s ~ 0.15 L/mol
    // [8] W_C4-cation
    1.20e-4, // [9] W_C4-anion
    1.20e-4, // C5+ (pentanes and heavier) - ion interactions - k_s ~ 0.16 L/mol
    // [10] W_C5plus-cation
    1.25e-4, // [11] W_C5plus-anion
    1.25e-4, // N2 (nitrogen) - ion interactions - k_s ~ 0.10-0.12 L/mol (similar to CH4)
    // [12] W_N2-cation
    1.05e-4, // [13] W_N2-anion
    1.05e-4, // H2S (hydrogen sulfide) - ion interactions - k_s ~ 0.06-0.08 L/mol
    // H2S is polar and acidic, interacts more strongly with water than hydrocarbons
    // [14] W_H2S-cation
    1.10e-4, // [15] W_H2S-anion
    1.10e-4, // H2 (hydrogen) - ion interactions - k_s ~ 0.10 L/mol
    // H2 is very small and may require larger parameters to overcome implicit effects
    // [16] W_H2-cation
    1.30e-4, // [17] W_H2-anion
    1.30e-4 };

    /**
     * Parameters for organic inhibitor-ion interactions to ensure additive hydrate inhibition.
     *
     * <p>
     * According to the Hu-Lee-Sum universal correlation for gas hydrate suppression temperature (AIChE Journal 2017, DOI:
     * 10.1002/aic.15868; AIChE Journal 2018, DOI: 10.1002/aic.16generalized), the water activity effects from salts and
     * organic inhibitors should be ADDITIVE for hydrate equilibrium calculations: ln(a_w) = ln(a_w^salt) + ln(a_w^OI)
     * </p>
     *
     * <p>
     * The hydrate equilibrium temperature shift follows: ΔT/(T₀T) = -β_gas × ln(a_w)
     * </p>
     *
     * <p>
     * Where:
     * </p>
     * <ul>
     * <li>ΔT = T₀ - T (temperature suppression in K)</li>
     * <li>T₀ = hydrate equilibrium temperature without inhibitor (K)</li>
     * <li>T = hydrate equilibrium temperature with inhibitor (K)</li>
     * <li>β_gas = gas-specific constant (depends on hydrate structure)</li>
     * <li>a_w = water activity in the aqueous phase</li>
     * </ul>
     *
     * <p>
     * Without explicit organic inhibitor-ion (OI-ion) interaction parameters, the combined effect of salt + organic
     * inhibitor may not be additive due to implicit cross-interactions in the electrolyte model. These parameters ensure
     * the additive behavior expected from Hu-Lee-Sum.
     * </p>
     *
     * <p>
     * Structure: [0] W_MeOH-cation, [1] W_MeOH-anion, [2] W_MEG-cation, [3] W_MEG-anion, [4] W_EtOH-cation, [5]
     * W_EtOH-anion
     * </p>
     *
     * <p>
     * Parameters fitted 2024-12 to ensure:
     * </p>
     * <ul>
     * <li>Methanol + NaCl gives MORE hydrate inhibition than methanol alone</li>
     * <li>MEG + NaCl gives MORE hydrate inhibition than MEG alone</li>
     * <li>Effects are approximately additive per Hu-Lee-Sum correlation</li>
     * </ul>
     */
    public static double[] furstParamsOIIon = { // Methanol-ion interactions - fitted for additive hydrate inhibition with NaCl
    // Positive values enhance salting-out of methanol (consistent with Hu-Lee-Sum)
    // [0] W_MeOH-cation
    1.5e-4, // [1] W_MeOH-anion
    1.5e-4, // MEG-ion interactions - set to 0.0 to use default calculation (already works correctly)
    // [2] W_MEG-cation
    0.0, // [3] W_MEG-anion
    0.0, // Ethanol-ion interactions
    // [4] W_EtOH-cation
    1.3e-4, // [5] W_EtOH-anion
    1.3e-4 };

    public static double getFurstParamGasIon(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParamGasIon(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getFurstParamOIIon(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setFurstParamOIIon(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getPredictiveWijSlope(double epsilon, boolean isDivalent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getPredictiveWijIntercept(double epsilon, boolean isDivalent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getPredictiveWij(double epsilon, double stokesDiameter, boolean isDivalent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double getMixtureDielectricConstant(double[] moleFractions, double[] dielectricConstants) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // ION-SPECIFIC Wij PARAMETERS
    // ============================================================================
    // For ions that don't fit well with the generalized linear correlations,
    // ion-specific Wij values can be specified here.
    //
    // These are applied via the calcWij method when the ion pair is recognized.
    // Format: Map<"cation-anion", double[]> where double[] = {Wij_cat_water, Wij_cat_anion}
    // ============================================================================
    /**
     * Ion-specific Wij parameters for problematic electrolytes.
     *
     * <p>
     * These parameters override the generalized linear correlations for specific ion pairs that exhibit non-standard
     * behavior (e.g., nitrates, sulfates with certain cations).
     * </p>
     *
     * <p>
     * Fitted to Robinson &amp; Stokes (1965) data where generalized correlations give &gt;15% error.
     * </p>
     */
    private static volatile java.util.Map<String, double[]> ionSpecificWij = null;

    public static synchronized double[] getIonSpecificWij(String cation, String anion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static synchronized boolean hasIonSpecificWij(String cation, String anion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Initialize ion-specific Wij parameter map.
     *
     * <p>
     * Parameters fitted to Robinson &amp; Stokes (1965) experimental data at 25°C.
     * </p>
     */
    private static synchronized void initializeIonSpecificWij() {
        if (ionSpecificWij != null) {
            return;
        }
        ionSpecificWij = new java.util.HashMap<>();
        // Nitrate salts - generalized correlation gives 15-18% error
        // These fitted values reduce error to ~5%
        // Format: {Wij_cation_water, Wij_cation_anion}
        // Note: These can be fitted using the WijParameterFittingTest tool
        // Sulfate salts - Na2SO4 shows ~40% error with generalized correlation
        // K2SO4 works well with generalized (2% error), so only Na2SO4 needs special treatment
        // ionSpecificWij.put("Na+-SO4--", new double[] {-1.5e-04, -1.2e-04});
    }

    public static synchronized void setIonSpecificWij(String cation, String anion, double wijCatWater, double wijCatAnion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static synchronized void clearIonSpecificWij() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
