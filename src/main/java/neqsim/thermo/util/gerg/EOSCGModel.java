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
public class EOSCGModel {

    // Variables containing the common parameters in the EOS-CG equations
    double REOSCG;

    int NcEOSCG = 28;

    int MaxFlds = 28;

    int MaxMdl = 10;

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

    int[] kgauss = new int[MaxFlds + 1];

    int[] kpolij = new int[MaxMdl + 1];

    int[] kexpij = new int[MaxMdl + 1];

    double[] Dc = new double[MaxFlds + 1];

    double[] Tc = new double[MaxFlds + 1];

    double[] MMiEOSCG = new double[MaxFlds + 1];

    double[] Vc3 = new double[MaxFlds + 1];

    double[] Tc2 = new double[MaxFlds + 1];

    double[][] noik = new double[MaxFlds + 1][MaxTrmP + 1];

    double[][] toik = new double[MaxFlds + 1][MaxTrmP + 1];

    double[][] eta_pure = new double[MaxFlds + 1][MaxTrmP + 1];

    double[][] beta_pure = new double[MaxFlds + 1][MaxTrmP + 1];

    double[][] gamma_pure = new double[MaxFlds + 1][MaxTrmP + 1];

    double[][] epsilon_pure = new double[MaxFlds + 1][MaxTrmP + 1];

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

    public void MolarMassEOSCG(double[] x, doubleW Mm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PressureEOSCG(double T, double D, double[] x, doubleW P, doubleW Z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void DensityEOSCG(int iFlag, double T, double P, double[] x, doubleW D, intW ierr, StringW herr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PropertiesEOSCG(double T, double D, double[] x, doubleW P, doubleW Z, doubleW dPdD, doubleW d2PdD2, doubleW d2PdTD, doubleW dPdT, doubleW U, doubleW H, doubleW S, doubleW Cv, doubleW Cp, doubleW W, doubleW G, doubleW JT, doubleW Kappa, doubleW A) {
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

    void Alpha0EOSCG(double T, double D, double[] x, doubleW[] a0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void AlpharEOSCG(int itau, int idelta, double T, double D, double[] x, doubleW[][] ar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void tTermsGERG(double lntau, double[] x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void PseudoCriticalPointEOSCG(double[] x, doubleW Tcx, doubleW Dcx) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // The following routine must be called once before any other routine.
    public void SetupEOSCG() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void applyEOSCG2021ReducingParameters() {
        // EOS-CG-2021 Table 4: beta_T, gamma_T, beta_v, gamma_v, and F_ij.
        // CO2 + H2O
        setReducingParameter(3, 18, 1.030538, 0.828472, 1.021392, 0.895156, 1.000000);
        // DEA + Ar
        setReducingParameter(27, 21, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // N2 + CO2
        setReducingParameter(2, 3, 1.005895, 1.107654, 0.977795, 1.047578, 1.000000);
        // HCl + Ar
        setReducingParameter(25, 21, 1.000000, 1.074563, 1.000000, 1.001236, 0.000000);
        // CO2 + O2
        setReducingParameter(3, 16, 1.000000, 1.031986, 1.000000, 1.084460, 0.000000);
        // Cl2 + Ar
        setReducingParameter(24, 21, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // CO2 + Ar
        setReducingParameter(3, 21, 0.998705, 1.039675, 1.003766, 1.013833, 1.000000);
        // Ar + NH3
        setReducingParameter(21, 23, 1.146326, 0.998353, 0.756526, 1.041113, 1.000000);
        // CO2 + CO
        setReducingParameter(3, 17, 0.989782, 1.162130, 1.033802, 1.000162, 1.000000);
        // MDEA + Ar
        setReducingParameter(28, 21, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // CO2 + H2
        setReducingParameter(3, 15, 0.979000, 1.961000, 1.198000, 0.842000, 1.000000);
        // CO + H2
        setReducingParameter(17, 15, 1.078000, 1.105000, 1.037000, 1.040000, 1.000000);
        // CH4 + CO2
        setReducingParameter(1, 3, 1.022624, 0.975665, 0.999518, 1.002807, 1.000000);
        // CH4 + CO
        setReducingParameter(1, 17, 0.987412, 0.987473, 0.997341, 1.006103, 0.000000);
        // CO2 + H2S
        setReducingParameter(3, 19, 1.016035, 0.926019, 0.906631, 1.024086, 0.000000);
        // CO + H2S
        setReducingParameter(17, 19, 1.025537, 1.022750, 0.795660, 1.101731, 0.000000);
        // CO2 + SO2
        setReducingParameter(3, 22, 1.020063, 1.007975, 0.889865, 1.005778, 0.000000);
        // SO2 + CO
        setReducingParameter(22, 17, 1.000000, 1.177903, 1.000000, 1.007241, 0.000000);
        // MEA + CO2
        setReducingParameter(26, 3, 1.000000, 1.070000, 1.000000, 1.000000, 0.000000);
        // MEA + CO
        setReducingParameter(26, 17, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // DEA + CO2
        setReducingParameter(27, 3, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // DEA + CO
        setReducingParameter(27, 17, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // HCl + CO2
        setReducingParameter(25, 3, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // HCl + CO
        setReducingParameter(25, 17, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // Cl2 + CO2
        setReducingParameter(24, 3, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // Cl2 + CO
        setReducingParameter(24, 17, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // NH3 + CO2
        setReducingParameter(23, 3, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // CO + NH3
        setReducingParameter(17, 23, 1.057512, 0.952705, 0.739937, 1.707000, 0.000000);
        // MDEA + CO2
        setReducingParameter(28, 3, 1.081000, 1.386000, 1.000000, 1.000000, 0.000000);
        // MDEA + CO
        setReducingParameter(28, 17, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // N2 + H2O
        setReducingParameter(2, 18, 1.048054, 0.805147, 0.926245, 0.733443, 1.000000);
        // CH4 + H2
        setReducingParameter(1, 15, 1.010000, 1.440000, 1.086000, 0.804000, 1.000000);
        // O2 + H2O
        setReducingParameter(16, 18, 1.253060, 0.807842, 1.028197, 0.873460, 0.601700);
        // H2 + H2S
        setReducingParameter(15, 19, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // H2O + Ar
        setReducingParameter(18, 21, 0.679104, 0.921000, 0.940398, 1.050952, 0.000000);
        // SO2 + H2
        setReducingParameter(22, 15, 1.000000, 1.940852, 1.000000, 1.035171, 0.000000);
        // CO + H2O
        setReducingParameter(17, 18, 0.956090, 0.823984, 0.940426, 0.766756, 0.989700);
        // MEA + H2
        setReducingParameter(26, 15, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // H2 + H2O
        setReducingParameter(15, 18, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // DEA + H2
        setReducingParameter(27, 15, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // CH4 + H2O
        setReducingParameter(1, 18, 1.263000, 0.748000, 1.176000, 1.038000, 1.000000);
        // HCl + H2
        setReducingParameter(25, 15, 1.000000, 1.724556, 1.000000, 1.005948, 0.000000);
        // H2S + H2O
        setReducingParameter(19, 18, 0.960526, 0.924026, 0.945818, 1.189702, 1.000000);
        // Cl2 + H2
        setReducingParameter(24, 15, 1.000000, 1.914078, 1.000000, 1.035410, 0.000000);
        // SO2 + H2O
        setReducingParameter(22, 18, 1.019562, 0.916311, 1.094032, 0.962547, 0.000000);
        // H2 + NH3
        setReducingParameter(15, 23, 0.988240, 1.126600, 1.010300, 0.729800, 1.000000);
        // MEA + H2O
        setReducingParameter(26, 18, 1.004000, 0.957300, 1.007600, 1.089160, 1.000000);
        // MDEA + H2
        setReducingParameter(28, 15, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // DEA + H2O
        setReducingParameter(27, 18, 0.993200, 0.973400, 1.006000, 1.123000, 1.000000);
        // CH4 + H2S
        setReducingParameter(1, 19, 1.011090, 0.961156, 1.012599, 1.040161, 0.000000);
        // HCl + H2O
        setReducingParameter(25, 18, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // SO2 + CH4
        setReducingParameter(22, 1, 0.999432, 1.115714, 1.315534, 1.119543, 0.000000);
        // Cl2 + H2O
        setReducingParameter(24, 18, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MEA + CH4
        setReducingParameter(26, 1, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // NH3 + H2O
        setReducingParameter(23, 18, 0.933585, 1.015826, 1.044759, 1.189754, 1.000000);
        // DEA + CH4
        setReducingParameter(27, 1, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MDEA + H2O
        setReducingParameter(28, 18, 0.970000, 1.010000, 0.980000, 1.268700, 1.000000);
        // HCl + CH4
        setReducingParameter(25, 1, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // N2 + O2
        setReducingParameter(2, 16, 0.997191, 0.995157, 0.999522, 0.997082, 0.000000);
        // Cl2 + CH4
        setReducingParameter(24, 1, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // N2 + Ar
        setReducingParameter(2, 21, 0.999442, 0.989311, 1.006697, 1.001549, 0.000000);
        // CH4 + NH3
        setReducingParameter(1, 23, 1.022371, 0.940156, 1.006058, 1.069834, 0.000000);
        // N2 + CO
        setReducingParameter(2, 17, 1.002409, 0.994100, 1.000000, 1.001317, 0.000000);
        // MDEA + CH4
        setReducingParameter(28, 1, 1.000000, 1.625000, 1.074000, 1.000000, 0.000000);
        // N2 + H2
        setReducingParameter(2, 15, 1.027000, 1.240000, 0.993000, 0.773000, 1.000000);
        // SO2 + H2S
        setReducingParameter(22, 19, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // CH4 + N2
        setReducingParameter(1, 2, 0.998099, 0.979273, 0.998721, 1.013950, 1.000000);
        // MEA + H2S
        setReducingParameter(26, 19, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // N2 + H2S
        setReducingParameter(2, 19, 1.004692, 0.960174, 0.910394, 1.256844, 0.000000);
        // DEA + H2S
        setReducingParameter(27, 19, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // SO2 + N2
        setReducingParameter(22, 2, 1.045874, 1.194659, 0.903625, 1.215581, 0.000000);
        // HCl + H2S
        setReducingParameter(25, 19, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MEA + N2
        setReducingParameter(26, 2, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // Cl2 + H2S
        setReducingParameter(24, 19, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // DEA + N2
        setReducingParameter(27, 2, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // NH3 + H2S
        setReducingParameter(23, 19, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // HCl + N2
        setReducingParameter(25, 2, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MDEA + H2S
        setReducingParameter(28, 19, 1.000000, 1.059430, 1.000000, 1.140800, 0.000000);
        // Cl2 + N2
        setReducingParameter(24, 2, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MEA + SO2
        setReducingParameter(26, 22, 1.021293, 1.200045, 1.000000, 1.000000, 0.000000);
        // N2 + NH3
        setReducingParameter(2, 23, 1.057512, 0.952705, 0.739937, 1.447261, 0.000000);
        // DEA + SO2
        setReducingParameter(27, 22, 1.021293, 1.200045, 1.000000, 1.000000, 0.000000);
        // MDEA + N2
        setReducingParameter(28, 2, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // SO2 + HCl
        setReducingParameter(22, 25, 1.002605, 1.048380, 1.000000, 1.000000, 0.000000);
        // O2 + Ar
        setReducingParameter(16, 21, 0.999039, 0.988822, 1.006502, 1.001341, 0.000000);
        // Cl2 + SO2
        setReducingParameter(24, 22, 1.015678, 0.927820, 1.024354, 1.016621, 0.000000);
        // O2 + CO
        setReducingParameter(16, 17, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // NH3 + SO2
        setReducingParameter(23, 22, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // H2 + O2
        setReducingParameter(15, 16, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MDEA + SO2
        setReducingParameter(28, 22, 1.000000, 1.037046, 1.000000, 1.097897, 0.000000);
        // CH4 + O2
        setReducingParameter(1, 16, 1.000000, 0.950000, 1.000000, 1.000000, 0.000000);
        // DEA + MEA
        setReducingParameter(27, 26, 1.015703, 1.020484, 0.766762, 0.852448, 0.000000);
        // O2 + H2S
        setReducingParameter(16, 19, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MEA + HCl
        setReducingParameter(26, 25, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // SO2 + O2
        setReducingParameter(22, 16, 0.927961, 1.035878, 1.219246, 1.660632, 0.000000);
        // MEA + Cl2
        setReducingParameter(26, 24, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MEA + O2
        setReducingParameter(26, 16, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // NH3 + MEA
        setReducingParameter(23, 26, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // DEA + O2
        setReducingParameter(27, 16, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MDEA + MEA
        setReducingParameter(28, 26, 1.000000, 0.805000, 1.000000, 1.000000, 0.000000);
        // HCl + O2
        setReducingParameter(25, 16, 1.000000, 1.069638, 1.000000, 1.001592, 0.000000);
        // DEA + HCl
        setReducingParameter(27, 25, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // Cl2 + O2
        setReducingParameter(24, 16, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // DEA + Cl2
        setReducingParameter(27, 24, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // NH3 + O2
        setReducingParameter(23, 16, 1.000000, 1.118566, 1.000000, 1.000002, 0.000000);
        // NH3 + DEA
        setReducingParameter(23, 27, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MDEA + O2
        setReducingParameter(28, 16, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MDEA + DEA
        setReducingParameter(28, 27, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // CO + Ar
        setReducingParameter(17, 21, 1.000000, 0.954216, 1.000000, 1.159721, 0.000000);
        // Cl2 + HCl
        setReducingParameter(24, 25, 1.007373, 0.968865, 0.928100, 0.917288, 0.000000);
        // H2 + Ar
        setReducingParameter(15, 21, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // NH3 + HCl
        setReducingParameter(23, 25, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // CH4 + Ar
        setReducingParameter(1, 21, 0.990954, 0.989843, 1.034630, 1.014679, 0.000000);
        // MDEA + HCl
        setReducingParameter(28, 25, 1.000000, 1.086325, 1.000000, 1.173873, 0.000000);
        // H2S + Ar
        setReducingParameter(19, 21, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // NH3 + Cl2
        setReducingParameter(23, 24, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // SO2 + Ar
        setReducingParameter(22, 21, 1.000000, 1.141020, 1.000000, 1.021291, 0.000000);
        // MDEA + Cl2
        setReducingParameter(28, 24, 1.000000, 1.041648, 1.000000, 1.096224, 0.000000);
        // MEA + Ar
        setReducingParameter(26, 21, 1.000000, 1.000000, 1.000000, 1.000000, 0.000000);
        // MDEA + NH3
        setReducingParameter(28, 23, 1.000000, 1.045755, 1.000000, 1.207629, 0.000000);
    }

    private void setReducingParameter(int i, int j, double betaT, double gammaT, double betaV, double gammaV, double departureWeight) {
        int row = Math.min(i, j);
        int col = Math.max(i, j);
        btij[row][col] = betaT;
        gtij[row][col] = gammaT;
        bvij[row][col] = betaV;
        gvij[row][col] = gammaV;
        fij[row][col] = departureWeight;
        fij[col][row] = departureWeight;
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
