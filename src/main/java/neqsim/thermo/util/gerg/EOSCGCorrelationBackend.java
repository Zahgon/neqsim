package neqsim.thermo.util.gerg;

import org.netlib.util.StringW;
import org.netlib.util.doubleW;
import org.netlib.util.intW;

/**
 * EOS-CG correlation wrapper implemented using the EOSCGModel (based on GERG-2008 functional form).
 */
public class EOSCGCorrelationBackend {

    private final EOSCGModel model = new EOSCGModel();

    private boolean initialized;

    public void setup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void pressure(double temperature, double density, double[] composition, doubleW p, doubleW z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void molarMass(double[] composition, doubleW mm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void density(int flag, double temperature, double pressure, double[] composition, doubleW D, intW ierr, StringW herr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void properties(double temperature, double density, double[] composition, doubleW p, doubleW z, doubleW dpdd, doubleW d2pdd2, doubleW d2pdtd, doubleW dpdt, doubleW u, doubleW h, doubleW s, doubleW cv, doubleW cp, doubleW w, doubleW g, doubleW jt, doubleW kappa, doubleW A) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void alpha0(double temperature, double density, double[] composition, doubleW[] a0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void alphar(int itau, int idelta, double temperature, double density, double[] composition, doubleW[][] ar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void validateSetup() {
        if (!initialized) {
            setup();
        }
    }
}
