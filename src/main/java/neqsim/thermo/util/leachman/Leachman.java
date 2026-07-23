package neqsim.thermo.util.leachman;

import org.netlib.util.StringW;
import org.netlib.util.doubleW;
import org.netlib.util.intW;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * The Leachman class provides methods to calculate the density, pressure, and various thermodynamic properties of
 * hydrogen using the Leachman method. It supports different types of hydrogen: normal, para, and ortho.
 *
 * <p>
 * The class includes methods for setting up the parameters for different hydrogen types, calculating the density from
 * temperature and pressure, and calculating various thermodynamic properties.
 * </p>
 *
 * <p>
 * The main methods include:
 * </p>
 * <ul>
 * <li>{@link #SetupLeachman(String)}: Initializes the constants and parameters for the specified hydrogen type.</li>
 * <li>{@link #DensityLeachman(int, double, double, doubleW, intW, StringW)}: Calculates the density as a function of
 * temperature and pressure.</li>
 * <li>{@link #PressureLeachman(double, double, doubleW, doubleW)}: Calculates the pressure and compressibility
 * factor.</li>
 * <li>{@link #propertiesLeachman(double, double, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW, doubleW)}:
 * Calculates various thermodynamic properties.</li>
 * </ul>
 *
 * <p>
 * The class also includes helper methods for calculating the ideal gas and real gas Helmholtz energy and their
 * derivatives.
 * </p>
 *
 * <p>
 * Example usage:
 * </p>
 *
 * <pre>
 * {@code
 * Leachman leachman = new Leachman();
 * leachman.SetupLeachman("normal");
 * doubleW density = new doubleW(30);
 * doubleW pressure = new doubleW(500.0);
 * intW ierr = new intW(0);
 * StringW herr = new StringW("");
 * leachman.DensityLeachman(0, 500, pressure.val, density, ierr, herr);
 * System.out.println("Density: " + density.val);
 * }
 * </pre>
 *
 * <p>
 * Note: The class uses the doubleW and intW classes from the org.netlib.util package to handle output parameters.
 * </p>
 *
 * @see org.netlib.util.doubleW
 * @see org.netlib.util.intW
 * @see org.netlib.util.StringW
 * @author victor
 */
public class Leachman {

    private String hydrogenType;

    // Constants for hydrogen
    double R_L;

    // = 2.01588; // Molar mass for hydrogen (g/mol)
    double M_L;

    double Tc;

    double Dc;

    double dPdDsave;

    // a0 parameters
    int K;

    double[] a0k, b0k;

    int K_normal = 7;

    double[] a0k_normal = new double[K_normal + 1];

    double[] b0k_normal = new double[K_normal + 1];

    int K_para = 9;

    double[] a0k_para = new double[K_para + 1];

    double[] b0k_para = new double[K_para + 1];

    int K_ortho = 6;

    double[] a0k_ortho = new double[K_ortho + 1];

    double[] b0k_ortho = new double[K_ortho + 1];

    // ar parameters
    int l = 7;

    int m = 9;

    int n = 14;

    double[] N_i, t_i, d_i, p_i, phi_i, beta_i, gamma_i, D_i;

    double[] N_i_normal = new double[n + 1];

    double[] t_i_normal = new double[n + 1];

    double[] d_i_normal = new double[n + 1];

    double[] p_i_normal = new double[n + 1];

    double[] phi_i_normal = new double[n + 1];

    double[] beta_i_normal = new double[n + 1];

    double[] gamma_i_normal = new double[n + 1];

    double[] D_i_normal = new double[n + 1];

    double[] N_i_para = new double[n + 1];

    double[] t_i_para = new double[n + 1];

    double[] d_i_para = new double[n + 1];

    double[] p_i_para = new double[n + 1];

    double[] phi_i_para = new double[n + 1];

    double[] beta_i_para = new double[n + 1];

    double[] gamma_i_para = new double[n + 1];

    double[] D_i_para = new double[n + 1];

    double[] N_i_ortho = new double[n + 1];

    double[] t_i_ortho = new double[n + 1];

    double[] d_i_ortho = new double[n + 1];

    double[] p_i_ortho = new double[n + 1];

    double[] phi_i_ortho = new double[n + 1];

    double[] beta_i_ortho = new double[n + 1];

    double[] gamma_i_ortho = new double[n + 1];

    double[] D_i_ortho = new double[n + 1];

    double epsilon = 1e-15;

    public void DensityLeachman(int iFlag, double T, double P, doubleW D, intW ierr, StringW herr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PressureLeachman(double T, double D, doubleW P, doubleW Z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void AlpharLeachman(int itau, int idelta, double T, double D, doubleW[][] ar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void Alpha0Leachman(double T, double D, doubleW[] a0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void propertiesLeachman(double T, double D, doubleW P, doubleW Z, doubleW dPdD, doubleW d2PdD2, doubleW d2PdTD, doubleW dPdT, doubleW U, doubleW H, doubleW S, doubleW Cv, doubleW Cp, doubleW W, doubleW G, doubleW JT, doubleW Kappa, doubleW A) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void PseudoCriticalPointLeachman(doubleW Tcx, doubleW Dcx) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // The following routine must be called once before any other routine.
    public void SetupLeachman(String hydrogenType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void SetupLeachman() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * //a0 parameters a0k_normal = new double[] {-1.4579856475, 1.888076782, 1.616, -0.4117, -0.792, 0.758, 1.217};
   * b0k_normal = new double[] {0, 0, -16.0205159149, -22.6580178006, -60.0090511389, -74.9434303817, -206.9392065168};
   *
   * a0k_para = new double[] {-1.4485891134, 1.884521239, 4.30256, 13.0289, -47.7365, 50.0013, -18.6261, 0.993973,
   * 0.536078}; b0k_para = new double[] {0, 0, -15.1496751472, -25.0925982148, -29.4735563787, -35.4059141417,
   * -40.724998482, -163.7925799988, -309.2173173842};
   *
   *
   * a0k_ortho = new double[] {-1.4675442336, 1.8845068862, 2.54151, -2.3661, 1.00365, 1.22447}; b0k_ortho = new
   * double[] {0, 0, -25.7676098736, -43.4677904877, -66.0445514750, -209.7531607465};
   *
   *
   * //ar paramaters // Initialize normal hydrogen parameters N_i_normal = new double[] {-6.93643, 0.01, 2.1101,
   * 4.52059, 0.732564, -1.34086, 0.130985, -0.777414, 0.351944, -0.0211716, 0.0226312, 0.032187, -0.0231752,
   * 0.0557346}; t_i_normal = new double[] {0.6844, 1, 0.989, 0.489, 0.803, 1.1444, 1.409, 1.754, 1.311, 4.187, 5.646,
   * 0.791, 7.249, 2.986}; d_i_normal = new double[] {1, 4, 1, 1, 2, 2, 3, 1, 3, 2, 1, 3, 1, 1}; p_i_normal = new
   * double[] {0, 0, 0, 0, 0, 0, 0, 1, 1}; phi_i_normal = new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, -1.685, -0.489,
   * -0.103, -2.506, -1.607}; beta_i_normal = new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, -0.171, -0.2245, -0.1304,
   * -0.2785, -0.3967}; gamma_i_normal = new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0.7164, 1.3444, 1.4517, 0.7204,
   * 1.5445}; D_i_normal = new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 1.506, 0.156, 1.736, 0.67, 1.662};
   *
   * // Initialize para hydrogen parameters N_i_para = new double[] {-7.33375, 0.01, 2.60375, 4.66279, 0.68239,
   * -1.47078, 0.135801, -1.05327, 0.328239, -0.057783, 0.044974, 0.070346, -0.040176, 0.11951}; t_i_para = new double[]
   * {0.6855, 1, 1, 0.489, 0.774, 1.133, 1.386, 1.619, 1.162, 3.96, 5.276, 0.99, 6.791, 3.19}; d_i_para = new double[]
   * {1, 4, 1, 1, 2, 2, 3, 1, 3, 2, 1, 3, 1, 1}; p_i_para = new double[] {0, 0, 0, 0, 0, 0, 0, 1, 1}; phi_i_para = new
   * double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, -1.7437, -0.5516, -0.0634, -2.1341, -1.777}; beta_i_para = new double[] {0, 0,
   * 0, 0, 0, 0, 0, 0, 0, -0.194, -0.2019, -0.0301, -0.2383, -0.3253}; gamma_i_para = new double[] {0, 0, 0, 0, 0, 0, 0,
   * 0, 0, 0.8048, 1.5248, 0.6648, 0.6832, 1.493}; D_i_para = new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 1.5487, 0.1785,
   * 1.28, 0.6319, 1.7104};
   *
   * // Initialize ortho hydrogen parameters N_i_ortho = new double[] {-6.83148, 0.01, 2.11505, 4.38353, 0.211292,
   * -1.00939, 0.142086, -0.87696, 0.804927, -0.710775, 0.0639688, 0.0710858, -0.087654, 0.647088}; t_i_ortho = new
   * double[] {0.7333, 1, 1.1372, 0.5136, 0.5638, 1.6248, 1.829, 2.404, 2.105, 4.1, 7.658, 1.259, 7.589, 3.946};
   * d_i_ortho = new double[] {1, 4, 1, 1, 2, 2, 3, 1, 3, 2, 1, 3, 1, 1}; p_i_ortho = new double[] {0, 0, 0, 0, 0, 0, 0,
   * 1, 1}; phi_i_ortho = new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, -1.169, -0.894, -0.04, -2.072, -1.306}; beta_i_ortho
   * = new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, -0.4555, -0.4046, -0.0869, -0.4415, -0.5743}; gamma_i_ortho = new
   * double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 1.5444, 0.6627, 0.763, 0.6587, 1.4327}; D_i_ortho = new double[] {0, 0, 0, 0,
   * 0, 0, 0, 0, 0, 0.6366, 0.3876, 0.9437, 0.3976, 0.9626};
   */
    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
