package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhasePitzer;
import neqsim.thermo.phase.PhaseType;

/**
 * Component class for the Pitzer model.
 *
 * @author Even Solbraa
 */
public class ComponentGePitzer extends ComponentGE {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for ComponentGePitzer.
     *
     * @param name Name of component
     * @param moles total number of moles
     * @param molesInPhase moles in phase
     * @param compIndex component index
     */
    public ComponentGePitzer(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    @Override
    public double fugcoef(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double[][] HValpha, double[][] HVgij, double[][] intparam, String[][] mixRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compute the water (solvent) activity coefficient from the Pitzer osmotic coefficient.
     *
     * <p>
     * Uses the Harvie and Weare (1980) mixed-electrolyte framework for the osmotic coefficient:
     * </p>
     *
     * <pre>
     * phi - 1 = (2 / sum_m) * [-Aphi * I^(3/2) / (1 + b*sqrt(I))
     *            + sum_c sum_a m_c * m_a * (Bphi_ca + Z * C_ca)]
     * </pre>
     *
     * <p>
     * Water activity: ln(a_w) = -phi * M_w * sum_m / 1000
     * </p>
     *
     * <p>
     * Activity coefficient (Raoult convention): gamma_w = a_w / x_w
     * </p>
     *
     * @param phase the Pitzer phase
     * @param numberOfComponents number of components
     * @param TK temperature in Kelvin
     * @return water activity coefficient (mole fraction basis, Raoult convention)
     */
    private double getWaterGamma(PhaseInterface phase, int numberOfComponents, double TK) {
        PhasePitzer pitz = (PhasePitzer) phase;
        double I = pitz.getIonicStrength();
        double sqrtI = Math.sqrt(I);
        // debyeHuckelAphi() returns Agamma = 3*Aphi; convert to Aphi
        double Aphi = debyeHuckelAphi(TK) / 3.0;
        double b = 1.2;
        // Sum of all ion molalities
        double sumMolalities = 0.0;
        for (int k = 0; k < numberOfComponents; k++) {
            if (phase.getComponent(k).getIonicCharge() != 0) {
                sumMolalities += phase.getComponent(k).getMolality(phase);
            }
        }
        if (sumMolalities < 1e-10) {
            gamma = 1.0;
            lngamma = 0.0;
            return gamma;
        }
        // Debye-Hückel contribution: f^phi = -Aphi * I^(3/2) / (1 + b*sqrt(I))
        double fPhi = -Aphi * Math.pow(I, 1.5) / (1.0 + b * sqrtI);
        // Z = sum |z_i| * m_i (over all ions)
        double Z = 0.0;
        for (int k = 0; k < numberOfComponents; k++) {
            Z += Math.abs(phase.getComponent(k).getIonicCharge()) * phase.getComponent(k).getMolality(phase);
        }
        // Binary cation-anion interaction sum
        double binarySum = 0.0;
        for (int ic = 0; ic < numberOfComponents; ic++) {
            double zc = phase.getComponent(ic).getIonicCharge();
            if (zc <= 0) {
                continue;
            }
            double mc = phase.getComponent(ic).getMolality(phase);
            for (int ia = 0; ia < numberOfComponents; ia++) {
                double za = phase.getComponent(ia).getIonicCharge();
                if (za >= 0) {
                    continue;
                }
                double ma = phase.getComponent(ia).getMolality(phase);
                double beta0 = pitz.getBeta0ij(ic, ia, TK);
                double beta1 = pitz.getBeta1ij(ic, ia, TK);
                double Cphi = pitz.getCphiij(ic, ia, TK);
                // Determine alpha values based on electrolyte type
                boolean is22 = (Math.abs(zc) >= 1.5 && Math.abs(za) >= 1.5);
                double alpha1 = is22 ? 1.4 : 2.0;
                // B^phi_ca = beta0 + beta1 * exp(-alpha1 * sqrt(I))
                double BphiCA = beta0 + beta1 * Math.exp(-alpha1 * sqrtI);
                // Add beta2 contribution for 2-2 electrolytes
                if (is22) {
                    double beta2val = pitz.getBeta2ij(ic, ia);
                    if (Math.abs(beta2val) > 1e-20) {
                        double alpha2 = 12.0;
                        BphiCA += beta2val * Math.exp(-alpha2 * sqrtI);
                    }
                }
                // C_ca = Cphi / (2 * sqrt(|zc * za|))
                double absZcZa = Math.abs(zc * za);
                double CCA = (absZcZa > 0) ? Cphi / (2.0 * Math.sqrt(absZcZa)) : 0.0;
                binarySum += mc * ma * (BphiCA + Z * CCA);
            }
        }
        // Theta and psi contributions to osmotic coefficient
        double thetaPsiSum = 0.0;
        // Cation-cation theta + psi
        for (int ic1 = 0; ic1 < numberOfComponents; ic1++) {
            double zc1 = phase.getComponent(ic1).getIonicCharge();
            if (zc1 <= 0) {
                continue;
            }
            double mc1 = phase.getComponent(ic1).getMolality(phase);
            for (int ic2 = ic1 + 1; ic2 < numberOfComponents; ic2++) {
                double zc2 = phase.getComponent(ic2).getIonicCharge();
                if (zc2 <= 0) {
                    continue;
                }
                double mc2 = phase.getComponent(ic2).getMolality(phase);
                double thetaCC = pitz.getThetaij(ic1, ic2);
                thetaPsiSum += mc1 * mc2 * thetaCC;
                // Psi cation-cation-anion
                for (int ia = 0; ia < numberOfComponents; ia++) {
                    double za = phase.getComponent(ia).getIonicCharge();
                    if (za >= 0) {
                        continue;
                    }
                    double ma = phase.getComponent(ia).getMolality(phase);
                    thetaPsiSum += mc1 * mc2 * ma * pitz.getPsiijk(ic1, ic2, ia);
                }
            }
        }
        // Anion-anion theta + psi
        for (int ia1 = 0; ia1 < numberOfComponents; ia1++) {
            double za1 = phase.getComponent(ia1).getIonicCharge();
            if (za1 >= 0) {
                continue;
            }
            double ma1 = phase.getComponent(ia1).getMolality(phase);
            for (int ia2 = ia1 + 1; ia2 < numberOfComponents; ia2++) {
                double za2 = phase.getComponent(ia2).getIonicCharge();
                if (za2 >= 0) {
                    continue;
                }
                double ma2 = phase.getComponent(ia2).getMolality(phase);
                double thetaAA = pitz.getThetaij(ia1, ia2);
                thetaPsiSum += ma1 * ma2 * thetaAA;
                // Psi anion-anion-cation
                for (int ic = 0; ic < numberOfComponents; ic++) {
                    double zc = phase.getComponent(ic).getIonicCharge();
                    if (zc <= 0) {
                        continue;
                    }
                    double mc = phase.getComponent(ic).getMolality(phase);
                    thetaPsiSum += ma1 * ma2 * mc * pitz.getPsiijk(ia1, ia2, ic);
                }
            }
        }
        // Osmotic coefficient: phi - 1 = (2/sumM) * (fPhi + binarySum + thetaPsiSum)
        double phi = 1.0 + (2.0 / sumMolalities) * (fPhi + binarySum + thetaPsiSum);
        // Water activity: ln(a_w) = -phi * M_w * sumM / 1000
        // molar mass of water in g/mol
        double Mw = 18.015;
        double lnaw = -phi * Mw * sumMolalities / 1000.0;
        double aw = Math.exp(lnaw);
        // Convert to mole fraction activity coefficient: gamma_w = a_w / x_w
        double xw = getx();
        if (xw < 1e-10) {
            gamma = 1.0;
            lngamma = 0.0;
        } else {
            gamma = aw / xw;
            lngamma = Math.log(gamma);
        }
        return gamma;
    }

    @Override
    public double getMolality(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates the Pitzer Debye-Hückel Aphi parameter as a function of temperature.
     *
     * <p>
     * Uses the Bradley-Pitzer (1979) correlation for the osmotic coefficient Debye-Hückel parameter. The Aphi value is in
     * ln-based units (Aphi = Agamma/3). Water density uses the IAPWS simplified equation valid at pressures typical for
     * oilfield brine (liquid state).
     * </p>
     *
     * @param TK temperature in Kelvin
     * @return Aphi in ln-based units (dimensionless)
     */
    private double debyeHuckelAphi(double TK) {
        // Water density (kg/m³) — Kell (1975) polynomial valid 0-150 °C at ~1 atm
        // with pressure boost for liquid water above 100°C
        double TC = TK - 273.15;
        double rho = 999.83 + 5.0948e-2 * TC - 7.5722e-3 * TC * TC + 3.8907e-5 * TC * TC * TC - 1.2e-7 * TC * TC * TC * TC;
        // Above 100°C, the Kell formula under-predicts liquid density under pressure.
        // Apply approximate correction: in pressurized systems, liquid density stays higher
        // than atmospheric-boiling values. Use linear interpolation toward IAPWS values.
        if (TC > 100.0) {
            // IAPWS approximate saturated-liquid density at elevated T (100-300°C):
            // rho_sat ~ 958 - 1.08*(T-100) - 0.0028*(T-100)^2
            double dT = TC - 100.0;
            rho = 958.0 - 1.08 * dT - 0.0028 * dT * dT;
        }
        if (rho < 700.0) {
            rho = 700.0;
        }
        double rhoGcm3 = rho / 1000.0;
        // Dielectric constant of water from Archer & Wang (1990)
        double eps = 87.740 - 0.40008 * TC + 9.398e-4 * TC * TC - 1.410e-6 * TC * TC * TC;
        if (eps < 20.0) {
            eps = 20.0;
        }
        // Aphi = (1/3) * (2*pi*NA*rho/1000)^0.5 * (e^2/(4*pi*eps0*eps*kT))^1.5
        // Simplified: Aphi = 1.4006e6 * sqrt(rho_g/cm3) / (eps*T)^1.5
        // This gives Aphi in ln-based units (= Agamma/3 for osmotic coefficient)
        double epsT = eps * TK;
        double Aphi = 1.4006e6 * Math.sqrt(rhoGcm3) / Math.pow(epsT, 1.5);
        // Convert to Agamma for activity coefficient: Agamma = 3*Aphi
        return 3.0 * Aphi;
    }
}
