package neqsim.thermo.util.referenceequations;

import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * methaneBWR32 class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class methaneBWR32 {

    double gamma = 0.0096;

    double[] N = new double[] { -1.84E-02, 1.051016206, 1.61E+01, 8.48E+02, -4.27E+04, 7.66E-04, -4.84E-01, 8.52E+01, -1.66E+04, -3.75E-05, 2.86E-02, -2.868528597, 1.19E-04, -8.53E-03, 3.836506384, 2.50E-05, 5.80E-06, -7.16E-03, 1.26E-04, 2.22E+04, -1.48E+06, 5.05E+01, 1.64E+06, 2.13E-01, 3.78E+01, -1.19E-05, -3.16E+01, -4.10E-06, 1.49E-03, 3.15E-09, -2.17E-06, 2.40E-05 };

    public double calcPressure(double molDens, double temp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double molDens(double temp, double pres, boolean gas) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
