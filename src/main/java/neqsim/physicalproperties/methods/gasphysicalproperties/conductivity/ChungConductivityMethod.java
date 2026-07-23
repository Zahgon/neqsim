package neqsim.physicalproperties.methods.gasphysicalproperties.conductivity;

import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * ChungConductivityMethod class for dilute-gas thermal conductivity using the Chung et al. correlation (1984, 1988).
 *
 * <p>
 * The method computes its own Chung dilute-gas viscosity internally so that it is independent of whatever viscosity
 * model is active on the phase. This avoids the unit-mismatch bug where the PFCT viscosity model returns values in Pa·s
 * while the original code assumed Chung μP units.
 * </p>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>Chung, T.H., Lee, L.L., Starling, K.E. (1984). Ind. Eng. Chem. Fundam. 23, 8-13.</li>
 * <li>Chung, T.H., Ajlan, M., Lee, L.L., Starling, K.E. (1988). Ind. Eng. Chem. Res. 27, 671-679.</li>
 * <li>Poling, B.E., Prausnitz, J.M., O'Connell, J.P. (2001). The Properties of Gases and Liquids, 5th ed, Chap.
 * 10.</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ChungConductivityMethod extends Conductivity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double conductivity = 0;

    public double[] pureComponentConductivity;

    // Neufeld collision integral constants (eq. 9-4.3 TPoLG)
    private static final double NF_A = 1.16145;

    private static final double NF_B = 0.14874;

    private static final double NF_C = 0.52487;

    private static final double NF_D = 0.77320;

    private static final double NF_E = 2.16178;

    private static final double NF_F = 2.43787;

    /**
     * Constructor for ChungConductivityMethod.
     *
     * @param gasPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public ChungConductivityMethod(PhysicalProperties gasPhase) {
        super(gasPhase);
        pureComponentConductivity = new double[gasPhase.getPhase().getNumberOfComponents()];
    }

    @Override
    public double calcConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Computes the Chung dilute-gas viscosity for component i using eq. 9-4.7 of TPoLG 5th ed.
     *
     * <p>
     * η₀ = 40.785 · Fc · √(M·T) / (Vc^(2/3) · Ω) [μP]
     * </p>
     *
     * @param i component index
     * @return dilute-gas viscosity in μP (micropoise)
     */
    private double calcChungDiluteGasViscosity(int i) {
        double T = gasPhase.getPhase().getTemperature();
        double Tc = gasPhase.getPhase().getComponent(i).getTC();
        // cm3/mol
        double Vc = gasPhase.getPhase().getComponent(i).getCriticalVolume();
        double omega = gasPhase.getPhase().getComponent(i).getAcentricFactor();
        double mu_r = 131.3 * gasPhase.getPhase().getComponent(i).getDebyeDipoleMoment() / Math.sqrt(Vc * Tc);
        double kappa = gasPhase.getPhase().getComponent(i).getViscosityCorrectionFactor();
        // g/mol
        double Mw = gasPhase.getPhase().getComponent(i).getMolarMass() * 1000.0;
        // Fc factor (eq. 9-4.10 TPoLG)
        double Fc = 1.0 - 0.2756 * omega + 0.059035 * Math.pow(mu_r, 4) + kappa;
        // Reduced temperature for collision integral (eq. 9-4.8)
        double Tstar = 1.2593 * T / Tc;
        // Neufeld collision integral (eq. 9-4.3)
        double omegaV = NF_A * Math.pow(Tstar, -NF_B) + NF_C * Math.exp(-NF_D * Tstar) + NF_E * Math.exp(-NF_F * Tstar);
        // Chung dilute gas viscosity (eq. 9-4.7) in μP
        double eta0 = 40.785 * Fc * Math.sqrt(Mw * T) / (Math.pow(Vc, 2.0 / 3.0) * omegaV);
        return eta0;
    }

    public void calcPureComponentConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
