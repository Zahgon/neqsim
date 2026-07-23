package neqsim.thermo.util.Vega;

import org.netlib.util.StringW;
import org.netlib.util.doubleW;
import org.netlib.util.intW;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

// Fundamental EOS for Helium based on Helmholz free energy, used by NIST
// https://nvlpubs.nist.gov/nistpubs/ir/2023/NIST.IR.8474.pdf
/**
 * Vega class.
 *
 * @author victorigi99
 */
public class Vega {

    double R;

    double M;

    double Tc;

    double Dc;

    double dPdDsave;

    double a1, a2;

    int N = 23;

    int I_pol = 6;

    int I_Exp = 6;

    int I_GBS = 11;

    double[] n_i = new double[N + 1];

    double[] t_i = new double[N + 1];

    double[] d_i = new double[N + 1];

    double[] l_i = new double[N + 1];

    double[] eta_i = new double[N + 1];

    double[] beta_i = new double[N + 1];

    double[] gamma_i = new double[N + 1];

    double[] epsilon_i = new double[N + 1];

    double epsilon = 1e-15;

    public void DensityVega(int iFlag, double T, double P, doubleW D, intW ierr, StringW herr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PressureVega(double T, double D, doubleW P, doubleW Z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void AlpharVega(int itau, int idelta, double T, double D, doubleW[][] ar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void Alpha0Vega(double T, double D, doubleW[] a0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void propertiesVega(double T, double D, doubleW P, doubleW Z, doubleW dPdD, doubleW d2PdD2, doubleW d2PdTD, doubleW dPdT, doubleW U, doubleW H, doubleW S, doubleW Cv, doubleW Cp, doubleW W, doubleW G, doubleW JT, doubleW Kappa, doubleW A) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void PseudoCriticalPointVega(doubleW Tcx, doubleW Dcx) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // The following routine must be called once before any other routine.
    public void SetupVega() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
