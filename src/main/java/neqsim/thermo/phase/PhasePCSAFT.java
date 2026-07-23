package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.component.ComponentPCSAFT;

/**
 * PhasePCSAFT class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhasePCSAFT extends PhaseSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhasePCSAFT.class);

    double nSAFT = 1.0;

    double dnSAFTdV = 1.0;

    double dnSAFTdVdV = 1.0;

    double dNSAFTdT = 0.0;

    double dNSAFTdTdV = 0.0;

    double dNSAFTdTdT = 0.0;

    double dF1dispVolTermdT = 0.0;

    double dF1dispSumTermdT = 0.0;

    double dF1dispI1dT = 0.0;

    double dF2dispSumTermdT = 0.0;

    double dF2dispI2dT = 0.0;

    double dF2dispZHCdT = 0.0;

    double dF1dispSumTermdTdT = 0.0;

    double dF1dispI1dTdV = 0.0;

    double dF1dispI1dTdT = 0.0;

    double dF2dispSumTermdTdT = 0.0;

    double dF2dispI2dTdV = 0.0;

    double dF2dispI2dTdT = 0.0;

    double dF2dispZHCdTdV = 0.0;

    double dF2dispZHCdTdT = 0.0;

    double dmeanSAFT = 0.0;

    double dSAFT = 1.0;

    double mSAFT = 1.0;

    double mdSAFT = 1.0;

    double nmSAFT = 1.0;

    double mmin1SAFT = 1.0;

    double ghsSAFT = 1.0;

    double aHSSAFT = 1.0;

    double volumeSAFT = 1.0;

    double daHCSAFTdN = 1.0;

    double daHSSAFTdN = 1.0;

    double dgHSSAFTdN = 1.0;

    double daHSSAFTdNdN = 1.0;

    double dgHSSAFTdNdN = 1.0;

    int useHS = 1;

    int useDISP1 = 1;

    int useDISP2 = 1;

    protected double[][] aConstSAFT = { { 0.9105631445, 0.6361281449, 2.6861347891, -26.547362491, 97.759208784, -159.59154087, 91.297774084 }, { -0.3084016918, 0.1860531159, -2.5030047259, 21.419793629, -65.255885330, 83.318680481, -33.746922930 }, { -0.0906148351, 0.4527842806, 0.5962700728, -1.7241829131, -4.1302112531, 13.776631870, -8.6728470368 } };

    protected double[][] bConstSAFT = { { 0.7240946941, 2.2382791861, -4.0025849485, -21.003576815, 26.855641363, 206.55133841, -355.60235612 }, { -0.5755498075, 0.6995095521, 3.8925673390, -17.215471648, 192.67226447, -161.82646165, -165.20769346 }, { 0.0976883116, -0.2557574982, -9.1558561530, 20.642075974, -38.804430052, 93.626774077, -29.666905585 } };

    protected double F1dispVolTerm = 1.0;

    protected double F1dispSumTerm = 1.0;

    protected double F1dispI1 = 1.0;

    protected double F2dispI2 = 1.0;

    protected double F2dispZHC = 1.0;

    protected double F2dispZHCdN = 1.0;

    protected double F2dispZHCdm = 1.0;

    protected double F2dispZHCdV = 1.0;

    protected double F2dispI2dVdV = 0.0;

    protected double F2dispZHCdVdV = 0.0;

    protected double F1dispI1dNdN = 1.0;

    protected double F1dispVolTermdV = 1.0;

    protected double F1dispVolTermdVdV = 1.0;

    protected double F1dispI1dN = 1.0;

    protected double F1dispI1dm = 1.0;

    protected double F1dispI1dV = 1.0;

    protected double F2dispI2dV = 1.0;

    protected double F2dispI2dN = 1.0;

    protected double F2dispI2dm = 1.0;

    protected double F2dispSumTerm = 0.0;

    protected double F2dispZHCdNdN = 1.0;

    protected double F2dispI2dNdN = 1.0;

    protected double F1dispI1dVdV = 0.0;

    /**
     * Constructor for PhasePCSAFT.
     */
    public PhasePCSAFT() {
    }

    @Override
    public PhasePCSAFT clone() {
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

    public void volInit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispZHC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispZHCdm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispZHCdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispZHCdNdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcmSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF1dispSumTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF1dispSumTermdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispSumTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF2dispSumTermdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF1dispI1dN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF2dispZHCdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF2dispZHCdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF2dispZHCdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF1dispI1dNdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF1dispI1dm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispI2dN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispI2dNdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispI2dm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF1dispI1() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF1dispI1dT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF1dispSumTermdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF1dispI1dTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF1dispI1dTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispI2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF2dispI2dT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF2dispSumTermdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF2dispI2dTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdF2dispI2dTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getaSAFT(int i, double m, double[][] ab) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getaSAFTdm(int i, double m, double[][] ab) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcmdSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcmmin1SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdmeanSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdDSAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getd2DSAFTdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNSAFT(double nSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDSAFT(double dSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGhsSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGhsSAFT(double ghsSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double F_HC_SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double F_DISP1_SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP1_SAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP1_SAFTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP1_SAFTdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP1_SAFTdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP1_SAFTdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double F_DISP2_SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP2_SAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP2_SAFTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP2_SAFTdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP2_SAFTdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP2_SAFTdTdT() {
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
    public double dFdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getmdSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setmdSAFT(double mdSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getmSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setmSAFT(double mSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAHSSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAHSSAFT(double aHSSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMmin1SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMmin1SAFT(double mmin1SAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVolumeSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVolumeSAFT(double volumeSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDgHSSAFTdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDgHSSAFTdN(double dgHSSAFTdN) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDnSAFTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDnSAFTdV(double dnSAFTdV) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF1dispVolTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setF1dispVolTerm(double F1dispVolTerm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF1dispSumTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF1dispI1() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF2dispI2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setF2dispI2(double F2dispI2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF2dispZHC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setF2dispZHC(double F2dispZHC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF2dispZHCdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF2dispZHCdm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double molarVolume22(double pressure, double temperature, double A, double B, int phaseNum) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDmeanSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDmeanSAFT(double dmeanSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNmSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNmSAFT(double nmSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF2dispSumTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setF2dispSumTerm(double F2dispSumTerm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setF2dispZHCdm(double F2dispZHCdm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
