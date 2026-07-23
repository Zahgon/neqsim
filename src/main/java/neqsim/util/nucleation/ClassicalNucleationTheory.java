package neqsim.util.nucleation;

import java.util.LinkedHashMap;
import java.util.Map;
import com.google.gson.GsonBuilder;
import neqsim.thermo.system.SystemInterface;

/**
 * General-purpose Classical Nucleation Theory (CNT) model for predicting particle formation from supersaturated vapors.
 *
 * <p>
 * This class implements homogeneous nucleation theory to predict critical nucleus size, nucleation rate, particle
 * growth by condensation, and coagulation loss. It is applicable to any substance undergoing vapor-to-solid or
 * vapor-to-liquid phase transition including:
 * </p>
 * <ul>
 * <li>Elemental sulfur (S8) deposition in natural gas systems</li>
 * <li>Water ice nucleation in cryogenic processes</li>
 * <li>Wax crystallization from paraffinic oils</li>
 * <li>Hydrate particle formation</li>
 * <li>Metal oxide particle formation in combustion</li>
 * </ul>
 *
 * <p>
 * The model uses the following physics:
 * </p>
 * <ul>
 * <li><b>Kelvin equation</b>: critical nucleus radius from supersaturation</li>
 * <li><b>Becker-Doering CNT</b>: nucleation rate with Zeldovich factor</li>
 * <li><b>Hertz-Knudsen</b>: free-molecular condensation growth</li>
 * <li><b>Maxwell continuum</b>: diffusion-limited condensation growth</li>
 * <li><b>Fuchs interpolation</b>: transition regime bridging both growth limits</li>
 * <li><b>Smoluchowski coagulation</b>: Brownian coagulation reducing particle number</li>
 * </ul>
 *
 * <p>
 * Usage example for sulfur particle prediction:
 * </p>
 *
 * <pre>
 * {@code
 * ClassicalNucleationTheory cnt = ClassicalNucleationTheory.sulfurS8();
 * cnt.setTemperature(253.15); // -20 C
 * cnt.setSupersaturationRatio(100.0);
 * cnt.setGasViscosity(1.0e-5); // Pa.s
 * cnt.setGasDiffusivity(5.0e-6); // m2/s
 * cnt.setResidenceTime(2.0); // seconds
 * cnt.calculate();
 *
 * double diameter_um = cnt.getMeanParticleDiameter() * 1e6;
 * double rate = cnt.getNucleationRate(); // particles per m3 per second
 * }
 * </pre>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>Becker, R. and Doering, W. (1935). Ann. Phys. 416, 719-752.</li>
 * <li>Seinfeld, J.H. and Pandis, S.N. (2016). Atmospheric Chemistry and Physics, 3rd ed.</li>
 * <li>Friedlander, S.K. (2000). Smoke, Dust, and Haze, 2nd ed.</li>
 * <li>Fuchs, N.A. and Sutugin, A.G. (1971). Topics in Current Aerosol Research.</li>
 * </ul>
 *
 * @author esol
 * @version 1.0
 */
public class ClassicalNucleationTheory {

    // ============================================================================
    // Physical Constants
    // ============================================================================
    /**
     * Boltzmann constant in J/K.
     */
    public static final double K_BOLTZMANN = 1.38065e-23;

    /**
     * Avogadro's number in 1/mol.
     */
    public static final double N_AVOGADRO = 6.02214e23;

    /**
     * Universal gas constant in J/(mol*K).
     */
    public static final double R_GAS = 8.31446;

    // ============================================================================
    // Substance Properties
    // ============================================================================
    /**
     * Molecular weight of the condensing species in kg/mol.
     */
    private double molecularWeight;

    /**
     * Density of the condensed phase (solid or liquid) in kg/m3.
     */
    private double condensedPhaseDensity;

    /**
     * Surface tension (surface free energy) of the condensed phase in N/m (= J/m2).
     */
    private double surfaceTension;

    /**
     * Name of the substance for reporting.
     */
    private String substanceName = "Unknown";

    /**
     * Molecular volume per molecule in m3. Derived from MW and density.
     */
    private double molecularVolume;

    /**
     * Mass per molecule in kg. Derived from MW.
     */
    private double molecularMass;

    /**
     * Sticking (accommodation) coefficient for vapor molecules hitting the nucleus surface. Default 1.0 (every collision
     * sticks). Typical range 0.01 to 1.0.
     */
    private double stickingCoefficient = 1.0;

    // ============================================================================
    // Heterogeneous Nucleation Parameters
    // ============================================================================
    /**
     * Whether to use heterogeneous nucleation (with contact angle correction).
     */
    private boolean heterogeneous = false;

    /**
     * Contact angle in degrees between the condensed phase and the substrate surface. Only used when heterogeneous =
     * true. Range 0 to 180 degrees. 0 = complete wetting (no barrier), 180 = non-wetting (same as homogeneous).
     */
    private double contactAngleDegrees = 90.0;

    /**
     * Fletcher shape factor f(theta) that multiplies the homogeneous barrier. f(theta) = (2 - 3*cos(theta) +
     * cos^3(theta)) / 4. Range: 0 (complete wetting) to 1 (non-wetting).
     */
    private double contactAngleFactor = 0.5;

    // ============================================================================
    // Process Conditions (Inputs)
    // ============================================================================
    /**
     * Temperature in K.
     */
    private double temperature = 273.15;

    /**
     * Actual partial pressure of the condensing species in Pa.
     */
    private double actualPartialPressure = 0.0;

    /**
     * Saturation (equilibrium) vapor pressure of the condensed phase in Pa.
     */
    private double saturationPressure = 0.0;

    /**
     * Supersaturation ratio S = p_actual / p_sat. Can be set directly instead of setting both pressures.
     */
    private double supersaturationRatio = 1.0;

    /**
     * Diffusivity of the condensing vapor in the carrier gas in m2/s.
     */
    private double gasDiffusivity = 5.0e-6;

    /**
     * Dynamic viscosity of the carrier gas in Pa*s.
     */
    private double gasViscosity = 1.0e-5;

    /**
     * Mean free path of gas molecules in m. If not set, estimated from gas viscosity and conditions.
     */
    private double meanFreePath = 0.0;

    /**
     * Residence time in the supersaturated zone in seconds.
     */
    private double residenceTime = 1.0;

    /**
     * Total pressure of the gas in Pa. Used for mean free path estimation.
     */
    private double totalPressure = 1.0e6;

    /**
     * Molar mass of the carrier gas in kg/mol. Used for mean free path estimation.
     */
    private double carrierGasMolarMass = 0.016;

    // ============================================================================
    // Calculated Results
    // ============================================================================
    /**
     * Critical nucleus radius in m.
     */
    private double criticalRadius = 0.0;

    /**
     * Number of molecules in the critical nucleus.
     */
    private double criticalNucleusMolecules = 0.0;

    /**
     * Free energy barrier for nucleation in J.
     */
    private double freeEnergyBarrier = 0.0;

    /**
     * Dimensionless free energy barrier (DeltaG* / kT).
     */
    private double dimensionlessFreeEnergyBarrier = 0.0;

    /**
     * Zeldovich non-equilibrium factor (dimensionless).
     */
    private double zeldovichFactor = 0.0;

    /**
     * Homogeneous nucleation rate in particles/(m3*s).
     */
    private double nucleationRate = 0.0;

    /**
     * Condensation growth rate in m/s (at critical radius).
     */
    private double growthRate = 0.0;

    /**
     * Growth rate in free molecular regime in m/s.
     */
    private double growthRateFreeM = 0.0;

    /**
     * Growth rate in continuum (diffusion-limited) regime in m/s.
     */
    private double growthRateContinuum = 0.0;

    /**
     * Brownian coagulation kernel in m3/s (continuum regime).
     */
    private double coagulationKernel = 0.0;

    /**
     * Mean particle radius after residence time (incl. condensation + coagulation) in m.
     */
    private double meanParticleRadius = 0.0;

    /**
     * Mean particle diameter after residence time in m.
     */
    private double meanParticleDiameter = 0.0;

    /**
     * Particle number density after residence time in particles/m3.
     */
    private double particleNumberDensity = 0.0;

    /**
     * Knudsen number at the mean particle radius (dimensionless).
     */
    private double knudsenNumber = 0.0;

    /**
     * Estimated geometric standard deviation of the particle size distribution.
     */
    private double geometricStdDev = 1.5;

    /**
     * Mass concentration of particles in kg/m3.
     */
    private double particleMassConcentration = 0.0;

    /**
     * Whether the calculation has been performed.
     */
    private boolean calculated = false;

    // ============================================================================
    // Constructors
    // ============================================================================
    /**
     * Creates a ClassicalNucleationTheory model for a given substance.
     *
     * @param molecularWeight_kg_mol molecular weight of the condensing species in kg/mol
     * @param condensedDensity_kg_m3 density of the condensed (solid or liquid) phase in kg/m3
     * @param surfaceTension_N_m surface tension of the condensed phase in N/m
     */
    public ClassicalNucleationTheory(double molecularWeight_kg_mol, double condensedDensity_kg_m3, double surfaceTension_N_m) {
        this.molecularWeight = molecularWeight_kg_mol;
        this.condensedPhaseDensity = condensedDensity_kg_m3;
        this.surfaceTension = surfaceTension_N_m;
        this.molecularVolume = molecularWeight / (condensedDensity_kg_m3 * N_AVOGADRO);
        this.molecularMass = molecularWeight / N_AVOGADRO;
    }

    // ============================================================================
    // Factory Methods for Common Substances
    // ============================================================================
    public static ClassicalNucleationTheory sulfurS8() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ClassicalNucleationTheory waterIce() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ClassicalNucleationTheory paraffinWax() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ClassicalNucleationTheory naphthalene() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // EOS-Coupled Factory Method
    // ============================================================================
    public static ClassicalNucleationTheory fromThermoSystem(SystemInterface system, String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Estimates condensed phase density from critical properties using a simplified Rackett equation.
     *
     * @param mw molecular weight in kg/mol
     * @param tc critical temperature in K
     * @param pc critical pressure in Pa
     * @param temperature actual temperature in K
     * @return estimated liquid density in kg/m3
     */
    private static double estimateCondensedDensity(double mw, double tc, double pc, double temperature) {
        // Simplified: rho_L ~ pc * mw / (R * tc) * (1 + 0.85*(1 - T/Tc))
        double rhoC = pc * mw / (R_GAS * tc);
        double tr = Math.min(temperature / tc, 0.99);
        return rhoC * (1.0 + 0.85 * (1.0 - tr));
    }

    /**
     * Estimates surface tension from critical properties using the Eotvos correlation.
     *
     * @param tc critical temperature in K
     * @param pc critical pressure in Pa
     * @param temperature actual temperature in K
     * @return estimated surface tension in N/m
     */
    private static double estimateSurfaceTension(double tc, double pc, double temperature) {
        // Eotvos: sigma = k_E * (Tc - T - 6) / V_m^(2/3)
        // Simplified Brock-Bird: sigma = 0.1207 * (1 + T_br/T_c * ln(P_c/1.01325e5) / (1 -
        // T_br/T_c))^(2/3) * (1 - T/Tc)^(11/9)
        // Use simplified Macleod-Sugden approximation
        double tr = Math.min(temperature / tc, 0.99);
        // Simplified correlation
        double sigma = 0.072 * Math.pow(1.0 - tr, 1.222);
        // Minimum bound
        return Math.max(sigma, 1.0e-4);
    }

    // ============================================================================
    // Setters for Process Conditions
    // ============================================================================
    public void setTemperature(double temperatureKelvin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPartialPressure(double pressurePa) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSaturationPressure(double pressurePa) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSupersaturationRatio(double ratio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasDiffusivity(double diffusivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasViscosity(double viscosity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeanFreePath(double lambda) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setResidenceTime(double timeSeconds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTotalPressure(double pressurePa) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCarrierGasMolarMass(double molarMass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStickingCoefficient(double alpha) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSurfaceTension(double sigma) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSubstanceName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeterogeneous(boolean isHeterogeneous) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isHeterogeneous() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setContactAngle(double angleDegrees) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getContactAngle() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getContactAngleFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double heterogeneousContactAngleFactor(double angleDegrees) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Main Calculation
    // ============================================================================
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Internal Calculation Methods
    // ============================================================================
    /**
     * Estimates the mean free path of gas molecules from kinetic theory.
     *
     * @return mean free path in m
     */
    private double estimateMeanFreePath() {
        // lambda = kT / (sqrt(2) * pi * d_gas^2 * P)
        // For methane-like gas, effective diameter ~ 3.8 Angstrom = 3.8e-10 m
        double dGas = 3.8e-10;
        double lambda = K_BOLTZMANN * temperature / (Math.sqrt(2.0) * Math.PI * dGas * dGas * totalPressure);
        return lambda;
    }

    /**
     * Calculates condensation growth rates in free-molecular and continuum regimes, with Fuchs interpolation for the
     * transition regime.
     */
    private void calculateGrowthRates() {
        double kT = K_BOLTZMANN * temperature;
        double excessPressure;
        if (actualPartialPressure > 0 && saturationPressure > 0) {
            excessPressure = actualPartialPressure - saturationPressure;
        } else {
            excessPressure = saturationPressure * (supersaturationRatio - 1.0);
            if (excessPressure <= 0) {
                excessPressure = 1e-5;
            }
        }
        // Free molecular regime: dr/dt = alpha * v_m * deltaP / sqrt(2*pi*m*kT)
        growthRateFreeM = stickingCoefficient * molecularVolume * excessPressure / Math.sqrt(2.0 * Math.PI * molecularMass * kT);
        // Continuum (diffusion-limited) regime: dr/dt = D * M * deltaP / (rho_p * R * T * r)
        // At r = criticalRadius
        if (criticalRadius > 0.0) {
            growthRateContinuum = gasDiffusivity * molecularWeight * excessPressure / (condensedPhaseDensity * R_GAS * temperature * criticalRadius);
        } else {
            growthRateContinuum = growthRateFreeM;
        }
        // Fuchs interpolation for transition regime
        // Effective growth rate using Fuchs-Sutugin correction:
        // dr/dt = dr/dt_continuum * f(Kn)
        // where f(Kn) = (1 + Kn) / (1 + (4/(3*alpha)) * Kn + Kn^2 * (4/(3*alpha)))
        if (criticalRadius > 0.0) {
            double knAtCritical = meanFreePath / criticalRadius;
            double fuchsCorrection = fuchsSutuginCorrection(knAtCritical);
            growthRate = growthRateContinuum * fuchsCorrection;
        } else {
            growthRate = growthRateFreeM;
        }
        // Ensure growth rate is positive and physically bounded
        growthRate = Math.max(0.0, growthRate);
        if (growthRate > 1.0) {
            growthRate = 1.0;
        }
    }

    /**
     * Calculates the Fuchs-Sutugin transition regime correction factor.
     *
     * <p>
     * The correction smoothly interpolates between free-molecular (Kn much greater than 1) and continuum (Kn much less
     * than 1) regimes.
     * </p>
     *
     * @param kn Knudsen number (mean free path / particle radius)
     * @return correction factor (approaches 1 in continuum, &gt; 1 in free molecular)
     */
    private double fuchsSutuginCorrection(double kn) {
        // Fuchs-Sutugin: correction = (1 + Kn) / (1 + (4/(3*alpha))*Kn + (4/(3*alpha))*Kn^2)
        double c = 4.0 / (3.0 * stickingCoefficient);
        return (1.0 + kn) / (1.0 + c * kn + c * kn * kn);
    }

    /**
     * Calculates the Brownian coagulation kernel (Smoluchowski).
     */
    private void calculateCoagulationKernel() {
        if (gasViscosity > 0.0) {
            // Continuum regime: K = 8 * kT / (3 * mu)
            coagulationKernel = 8.0 * K_BOLTZMANN * temperature / (3.0 * gasViscosity);
        }
    }

    /**
     * Calculates particle size evolution over the residence time, including condensation growth and coagulation.
     */
    private void calculateParticleEvolution() {
        // Initial number of particles formed per m3
        // N0 = J * dt_nucleation (where nucleation occurs primarily in early residence time)
        // Simplified: assume nucleation occurs for first 10% of residence time,
        // then growth and coagulation dominate
        double nucleationTime = residenceTime * 0.1;
        double growthTime = residenceTime * 0.9;
        double n0 = nucleationRate * nucleationTime;
        if (n0 < 1.0) {
            n0 = 1.0;
        }
        // Cap at physically realistic maximum
        if (n0 > 1e25) {
            n0 = 1e25;
        }
        // Condensation growth: particle radius increases
        // In free-molecular regime (small particles): r(t) = r* + G_fm * t
        // In continuum regime: r(t)^2 = r*^2 + 2 * G_cont * r * t
        // Use appropriate regime based on Knudsen number
        double r0 = criticalRadius;
        if (r0 < 1e-10) {
            r0 = 1e-10;
        }
        double rGrown;
        double kn0 = meanFreePath / r0;
        if (kn0 > 10.0) {
            // Free molecular: linear growth
            rGrown = r0 + growthRate * growthTime;
        } else if (kn0 < 0.1) {
            // Continuum: parabolic growth r^2 = r0^2 + 2*G*r0*t
            rGrown = Math.sqrt(r0 * r0 + 2.0 * growthRate * r0 * growthTime);
        } else {
            // Transition regime: approximate with linear growth using Fuchs rate
            rGrown = r0 + growthRate * growthTime;
        }
        // Coagulation: N(t) = N0 / (1 + K*N0*t/2)
        // Mean volume increases: V_mean(t) = V_mean_0 * N0/N(t)
        double nt = n0;
        if (coagulationKernel > 0.0 && n0 > 1.0) {
            nt = n0 / (1.0 + coagulationKernel * n0 * growthTime / 2.0);
            if (nt < 1.0) {
                nt = 1.0;
            }
            // Volume conservation: total volume = N0*v0 = Nt*vt
            // vt/v0 = N0/Nt => r_coag = r * (N0/Nt)^(1/3)
            double volumeRatio = n0 / nt;
            rGrown = rGrown * Math.pow(volumeRatio, 1.0 / 3.0);
        }
        meanParticleRadius = rGrown;
        meanParticleDiameter = 2.0 * rGrown;
        particleNumberDensity = nt;
        knudsenNumber = meanFreePath / meanParticleRadius;
        // Geometric standard deviation estimate
        // Self-preserving distribution for coagulation: sigma_g ~ 1.32-1.5
        // For nucleation + growth dominated: sigma_g ~ 1.2-1.4
        if (n0 > 1e10 && coagulationKernel > 0) {
            geometricStdDev = 1.45;
        } else {
            geometricStdDev = 1.30;
        }
        // Mass concentration = N * (4/3)*pi*r^3 * rho_p
        double singleParticleVolume = (4.0 * Math.PI / 3.0) * Math.pow(meanParticleRadius, 3);
        particleMassConcentration = nt * singleParticleVolume * condensedPhaseDensity;
    }

    /**
     * Resets all calculated results to zero.
     */
    private void resetResults() {
        criticalRadius = 0.0;
        criticalNucleusMolecules = 0.0;
        freeEnergyBarrier = 0.0;
        dimensionlessFreeEnergyBarrier = 0.0;
        zeldovichFactor = 0.0;
        nucleationRate = 0.0;
        growthRate = 0.0;
        growthRateFreeM = 0.0;
        growthRateContinuum = 0.0;
        coagulationKernel = 0.0;
        meanParticleRadius = 0.0;
        meanParticleDiameter = 0.0;
        particleNumberDensity = 0.0;
        knudsenNumber = 0.0;
        particleMassConcentration = 0.0;
    }

    // ============================================================================
    // Convenience Methods
    // ============================================================================
    public double calculateParticleDiameter(double supersaturation, double residenceTimeSec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeanParticleDiameter(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getParticleSizePercentiles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFractionSmallerThan(double diameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFilterCaptureEfficiency(double filterRatingM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Approximation of the error function using Abramowitz and Stegun formula 7.1.26.
     *
     * @param x input value
     * @return erf(x)
     */
    private static double erf(double x) {
        double sign = x < 0 ? -1.0 : 1.0;
        x = Math.abs(x);
        double t = 1.0 / (1.0 + 0.3275911 * x);
        double poly = t * (0.254829592 + t * (-0.284496736 + t * (1.421413741 + t * (-1.453152027 + t * 1.061405429))));
        return sign * (1.0 - poly * Math.exp(-x * x));
    }

    // ============================================================================
    // Getters for Results
    // ============================================================================
    public double getCondensedPhaseDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCriticalRadius() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCriticalNucleusMolecules() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFreeEnergyBarrier() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDimensionlessFreeEnergyBarrier() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getZeldovichFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNucleationRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGrowthRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoagulationKernel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeanParticleRadius() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeanParticleDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getParticleNumberDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKnudsenNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGeometricStdDev() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSupersaturationRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getParticleMassConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCalculated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Reporting
    // ============================================================================
    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
