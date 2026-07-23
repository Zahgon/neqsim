package neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhasePrEos;

/**
 * Implementation of the friction-theory viscosity model of Quiñones-Cisneros and Firoozabadi for mixtures. A Chung
 * correlation provides the pure-component baseline while excess friction is obtained from repulsive and attractive EOS
 * pressures.
 *
 * <p>
 * References: Quiñones-Cisneros, R., and Firoozabadi, A. (2000). Friction theory for the viscosity of fluids. AIChE
 * Journal, 46(4), 16–23. Chung, T.-H., Ajlan, M., Lee, L. L., and Starling, K. E. (1988). Generalized multiparameter
 * correlation for nonpolar and polar fluid transport properties. Industrial &amp; Engineering Chemistry Research,
 * 27(4), 671–679. Wilke, C. R. (1950). A viscosity equation for gas mixtures. The Journal of Chemical Physics, 18(4),
 * 517–519.
 * </p>
 *
 * @author esol
 * @version Method was checked on 2.8.2001 - seems to be correct - Even Solbraa
 */
public class FrictionTheoryViscosityMethod extends Viscosity implements neqsim.thermo.ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(FrictionTheoryViscosityMethod.class);

    public double[] pureComponentViscosity;

    public double[] Fc;

    public double[] omegaVisc;

    protected double[] chungE = new double[10];

    static volatile double TBPcorrection = 1.0;

    private static final double CHUNG_A = 1.16145;

    private static final double CHUNG_B = 0.14874;

    private static final double CHUNG_C = 0.52487;

    private static final double CHUNG_D = 0.77320;

    private static final double CHUNG_E = 2.16178;

    private static final double CHUNG_F = 2.43787;

    // SRK constants
    // Base attractive, repulsive and cross constants
    protected double kapac_fconst = -0.165302;

    protected double kaprc_fconst = 6.99574e-3;

    protected double kaprrc_fconst = 1.26358e-3;

    // Temperature dependent polynomials for attractive and repulsive contributions
    protected double[][] kapa_fconst = { { -0.114804, 0.246622, -3.94638e-2 }, { 0.246622, -1.15648e-4, 4.18863e-5 }, { -3.94638e-2, 4.18863e-5, -5.91999e-9 } };

    protected double[][] kapr_fconst = { { -0.315903, 0.566713, -7.29995e-2 }, { 0.566713, -1.0086e-4, 5.17459e-5 }, { -7.29995e-2, 5.17459e-5, -5.68708e-9 } };

    // Second-order repulsive term constant
    protected double kaprr_fconst = 1.35994e-8;

    private static final double MICRO_POISE_TO_PA_S = 1.0e-7;

    private static final double MIN_VISCOSITY_PA_S = 1.0e-6;

    /**
     * Constructor for FrictionTheoryViscosityMethod.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public FrictionTheoryViscosityMethod(PhysicalProperties phase) {
        super(phase);
        pureComponentViscosity = new double[phase.getPhase().getNumberOfComponents()];
        Fc = new double[phase.getPhase().getNumberOfComponents()];
        omegaVisc = new double[phase.getPhase().getNumberOfComponents()];
        setEosDependentConstants();
    }

    /**
     * Select EOS specific friction-theory constants.
     */
    private void setEosDependentConstants() {
        if (phase.getPhase() instanceof PhasePrEos) {
            setPengRobinsonConstants();
        } else {
            setSrkConstants();
        }
    }

    private void setSrkConstants() {
        kapac_fconst = -0.165302;
        kaprc_fconst = 6.99574e-3;
        kaprrc_fconst = 1.26358e-3;
        kapa_fconst = new double[][] { { -0.114804, 0.246622, -3.94638e-2 }, { 0.246622, -1.15648e-4, 4.18863e-5 }, { -3.94638e-2, 4.18863e-5, -5.91999e-9 } };
        kapr_fconst = new double[][] { { -0.315903, 0.566713, -7.29995e-2 }, { 0.566713, -1.0086e-4, 5.17459e-5 }, { -7.29995e-2, 5.17459e-5, -5.68708e-9 } };
        kaprr_fconst = 1.35994e-8;
    }

    private void setPengRobinsonConstants() {
        kapac_fconst = -0.140464;
        kaprc_fconst = 1.19902e-2;
        kaprrc_fconst = 8.55115e-4;
        kapa_fconst = new double[][] { { -4.89197e-2, 0.270572, -4.48111e-2 }, { 0.270572, -1.10473e-4, 4.08972e-5 }, { -4.48111e-2, 4.08972e-5, -5.79765e-9 } };
        kapr_fconst = new double[][] { { -0.357875, 0.637572, -7.9024e-2 }, { 0.637572, -6.02128e-5, 3.72408e-5 }, { -7.9024e-2, 3.72408e-5, -5.65610e-9 } };
        kaprr_fconst = 1.37290e-8;
    }

    public void setFrictionTheoryConstants(double kapac, double kaprc, double kaprrc, double[][] kapa, double[][] kapr, double kaprr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate dilute-gas mixture viscosity in micropoise using Wilke's mixing rule.
     *
     * @param localPhase phase containing composition and molar masses
     * @return mixture dilute-gas viscosity in micropoise
     */
    private double calcDiluteGasMixtureViscosityMicroPoise(PhaseInterface localPhase) {
        double viscosity = 0.0;
        for (int i = 0; i < localPhase.getNumberOfComponents(); i++) {
            double denominator = 0.0;
            for (int j = 0; j < localPhase.getNumberOfComponents(); j++) {
                double phiij = Math.pow(1.0 + Math.sqrt(pureComponentViscosity[i] / pureComponentViscosity[j]) * Math.pow(localPhase.getComponent(j).getMolarMass() / localPhase.getComponent(i).getMolarMass(), 0.25), 2.0) / Math.sqrt(8.0 * (1.0 + localPhase.getComponent(i).getMolarMass() / localPhase.getComponent(j).getMolarMass()));
                denominator += localPhase.getComponent(j).getx() * phiij;
            }
            viscosity += localPhase.getComponent(i).getx() * pureComponentViscosity[i] / denominator;
        }
        return viscosity;
    }

    public double getRedKapr(double phi, double bigGamma) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRedKaprr(double phi, double bigGamma) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRedKapa(double phi, double bigGamma) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPureComponentViscosity(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initChungPureComponentViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void tuneModel(double val, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTBPviscosityCorrection(double correction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTBPviscosityCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
