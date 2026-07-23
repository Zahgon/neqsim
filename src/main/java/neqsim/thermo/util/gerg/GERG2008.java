package neqsim.thermo.util.gerg;

import org.netlib.util.StringW;
import org.netlib.util.doubleW;
import org.netlib.util.intW;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * GERG2008 class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class GERG2008 {

    // Variables containing the common parameters in the GERG-2008 equations
    double RGERG;

    int NcGERG = 21;

    int MaxFlds = 22;

    int MaxMdl = 14;

    int MaxTrmM = 12;

    int MaxTrmP = 24;

    double epsilon = 1e-15;

    int[][] intcoik = new int[MaxFlds + 1][MaxTrmP + 1];

    int[][] coik = new int[MaxFlds + 1][MaxTrmP + 1];

    int[][] doik = new int[MaxFlds + 1][MaxTrmP + 1];

    int[][] dijk = new int[MaxMdl + 1][MaxTrmM + 1];

    double Drold;

    double Trold;

    double Told;

    double Trold2;

    double[] xold = new double[MaxFlds + 1];

    int[][] mNumb = new int[MaxFlds + 1][MaxFlds + 1];

    int[] kpol = new int[MaxFlds + 1];

    int[] kexp = new int[MaxFlds + 1];

    int[] kpolij = new int[MaxMdl + 1];

    int[] kexpij = new int[MaxMdl + 1];

    double[] Dc = new double[MaxFlds + 1];

    double[] Tc = new double[MaxFlds + 1];

    double[] MMiGERG = new double[MaxFlds + 1];

    double[] Vc3 = new double[MaxFlds + 1];

    double[] Tc2 = new double[MaxFlds + 1];

    double[][] noik = new double[MaxFlds + 1][MaxTrmP + 1];

    double[][] toik = new double[MaxFlds + 1][MaxTrmP + 1];

    double[][] cijk = new double[MaxMdl + 1][MaxTrmM + 1];

    double[][] eijk = new double[MaxMdl + 1][MaxTrmM + 1];

    double[][] gijk = new double[MaxMdl + 1][MaxTrmM + 1];

    double[][] nijk = new double[MaxMdl + 1][MaxTrmM + 1];

    double[][] tijk = new double[MaxMdl + 1][MaxTrmM + 1];

    double[][] btij = new double[MaxFlds + 1][MaxFlds + 1];

    double[][] bvij = new double[MaxFlds + 1][MaxFlds + 1];

    double[][] gtij = new double[MaxFlds + 1][MaxFlds + 1];

    double[][] gvij = new double[MaxFlds + 1][MaxFlds + 1];

    double[][] fij = new double[MaxFlds + 1][MaxFlds + 1];

    double[][] th0i = new double[MaxFlds + 1][7 + 1];

    double[][] n0i = new double[MaxFlds + 1][7 + 1];

    double[][] taup = new double[MaxFlds + 1][MaxTrmP + 1];

    double[][] taupijk = new double[MaxFlds + 1][MaxTrmM + 1];

    double dPdDsave;

    public void MolarMassGERG(double[] x, doubleW Mm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PressureGERG(double T, double D, double[] x, doubleW P, doubleW Z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void DensityGERG(int iFlag, double T, double P, double[] x, doubleW D, intW ierr, StringW herr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PropertiesGERG(double T, double D, double[] x, doubleW P, doubleW Z, doubleW dPdD, doubleW d2PdD2, doubleW d2PdTD, doubleW dPdT, doubleW U, doubleW H, doubleW S, doubleW Cv, doubleW Cp, doubleW W, doubleW G, doubleW JT, doubleW Kappa, doubleW A) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @param x ...
     * @param Tr ...
     * @param Dr ...
     */
    // The following routines are low-level routines that should not be called outside of this code.
    void ReducingParametersGERG(double[] x, doubleW Tr, doubleW Dr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void Alpha0GERG(double T, double D, double[] x, doubleW[] a0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void AlpharGERG(int itau, int idelta, double T, double D, double[] x, doubleW[][] ar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void tTermsGERG(double lntau, double[] x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void PseudoCriticalPointGERG(double[] x, doubleW Tcx, doubleW Dcx) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // The following routine must be called once before any other routine.
    public void SetupGERG() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
