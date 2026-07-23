package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.component.ComponentPCSAFT;

/**
 * PhasePCSAFTRahmat class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhasePCSAFTRahmat extends PhasePCSAFT {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhasePCSAFTRahmat.class);

    /**
     * Cached molar volume from last converged solution for faster initial guess.
     */
    private transient double cachedMolarVolume = -1.0;

    double dnSAFTdVdVdV = 1.0;

    double daHSSAFTdNdNdN = 1.0;

    double dgHSSAFTdNdNdN = 1.0;

    // by Rahmat
    protected double F2dispI2dVdV;

    protected double F2dispI2dVdVdV = 0.0;

    protected double F2dispZHCdVdV = 1.0;

    protected double F2dispZHCdVdVdV = 1.0;

    protected double F1dispI1dNdNdN = 1.0;

    protected double F2dispZHCdNdNdN = 1.0;

    protected double F2dispI2dNdNdN = 1.0;

    protected double F1dispI1dVdV = 1.0;

    protected double F1dispI1dVdVdV = 1.0;

    protected double F1dispVolTermdVdVdV = 1.0;

    /**
     * Constructor for PhasePCSAFTRahmat.
     */
    public PhasePCSAFTRahmat() {
    }

    @Override
    public PhasePCSAFTRahmat clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void volInit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF2dispZHC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF2dispZHCdm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF2dispZHCdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF2dispZHCdNdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispZHCdNdNdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // added by rahmat
    @Override
    public double calcdF2dispZHCdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcmSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF1dispSumTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // added by rahmat
    @Override
    public double calcdF1dispSumTermdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcdF2dispSumTermdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF2dispSumTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF1dispI1dN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF1dispI1dNdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // added by Rahmat
    public double calcF1dispI1dNdNdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF1dispI1dm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF2dispI2dN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF2dispI2dNdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispI2dNdNdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF2dispI2dm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF1dispI1() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // added by rahmat
    @Override
    public double calcdF1dispI1dT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcdF2dispI2dT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcF2dispI2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getaSAFT(int i, double m, double[][] ab) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getaSAFTdm(int i, double m, double[][] ab) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcmdSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcmmin1SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcdmeanSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // need to check (modified by rahmat)
    @Override
    public double calcdSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double F_HC_SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dF_HC_SAFTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // edited by Rahmat
    @Override
    public double dFdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dF_HC_SAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dF_HC_SAFTdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // additonal dF_HC_SAFTdVdVdV (by Rahmat)
    @Override
    public double dF_HC_SAFTdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double F_DISP1_SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dF_DISP1_SAFTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dF_DISP1_SAFTdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // added by Rahmat
    public double dF_DISP1_SAFTdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // added by Rahmat
    @Override
    public double dF_DISP1_SAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dF_DISP2_SAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double F_DISP2_SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dF_DISP2_SAFTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dF_DISP2_SAFTdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP2_SAFTdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getF() {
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

    // added by rahmat
    @Override
    public double getdDSAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
