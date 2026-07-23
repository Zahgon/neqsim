package neqsim.thermo.util.gerg;

import org.netlib.util.StringW;
import org.netlib.util.doubleW;
import org.netlib.util.intW;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * DETAIL class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class DETAIL {

    // The compositions in the x() array use the following order and must be sent as
    // mole fractions:
    // 0 - PLACEHOLDER
    // 1 - Methane
    // 2 - Nitrogen
    // 3 - Carbon dioxide
    // 4 - Ethane
    // 5 - Propane
    // 6 - Isobutane
    // 7 - n-Butane
    // 8 - Isopentane
    // 9 - n-Pentane
    // 10 - n-Hexane
    // 11 - n-Heptane
    // 12 - n-Octane
    // 13 - n-Nonane
    // 14 - n-Decane
    // 15 - Hydrogen
    // 16 - Oxygen
    // 17 - Carbon monoxide
    // 18 - Water
    // 19 - Hydrogen sulfide
    // 20 - Helium
    // 21 - Argon
    //
    // For example, a mixture (in moles) of 94% methane, 5% CO2, and 1% helium would
    // be (in mole fractions):
    // x(1)=0.94, x(3)=0.05, x(20)=0.01
    // Variables containing the common parameters in the DETAIL equations
    double RDetail;

    int NcDetail = 21, MaxFlds = 21, NTerms = 58;

    double epsilon = 1e-15;

    int[] fn = new int[NTerms + 1];

    int[] gn = new int[NTerms + 1];

    int[] qn = new int[NTerms + 1];

    double[] an = new double[NTerms + 1];

    double[] un = new double[NTerms + 1];

    int[] bn = new int[NTerms + 1];

    int[] kn = new int[NTerms + 1];

    double[][][] Bsnij2 = new double[MaxFlds + 1][MaxFlds + 1][18 + 1];

    double[] Bs = new double[18 + 1];

    double[] Csn = new double[NTerms + 1];

    double[] Fi = new double[MaxFlds + 1];

    double[] Gi = new double[MaxFlds + 1];

    double[] Qi = new double[MaxFlds + 1];

    double[] Ki25 = new double[MaxFlds + 1];

    double[] Ei25 = new double[MaxFlds + 1];

    double[][] Kij5 = new double[MaxFlds + 1][MaxFlds + 1];

    double[][] Uij5 = new double[MaxFlds + 1][MaxFlds + 1];

    double[][] Gij5 = new double[MaxFlds + 1][MaxFlds + 1];

    double[] Tun = new double[NTerms + 1];

    double Told;

    double[][] n0i = new double[MaxFlds + 1][7 + 1];

    double[][] th0i = new double[MaxFlds + 1][7 + 1];

    double[] MMiDetail = new double[MaxFlds + 1];

    double[] xold = new double[MaxFlds + 1];

    double K3;

    double dPdDsave;

    public double sq(double x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void MolarMassDetail(double[] x, doubleW Mm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PressureDetail(double T, double D, double[] x, doubleW P, doubleW Z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void DensityDetail(double T, double P, double[] x, doubleW D, intW ierr, StringW herr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PropertiesDetail(double T, double D, double[] x, doubleW P, doubleW Z, doubleW dPdD, doubleW d2PdD2, doubleW d2PdTD, doubleW dPdT, doubleW U, doubleW H, doubleW S, doubleW Cv, doubleW Cp, doubleW W, doubleW G, doubleW JT, doubleW Kappa) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * // Calculate terms dependent only on composition
     *
     * @param x Composition (mole fraction)
     */
    // The following routines are low-level routines that should not be called outside of this code.
    void xTermsDetail(double[] x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void Alpha0Detail(double T, double D, double[] x, doubleW[] a0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void AlpharDetail(int itau, int idel, double T, double D, doubleW[][] ar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // The following routine must be called once before any other routine.
    public void SetupDetail() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
