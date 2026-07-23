/*
 * RachfordRice.java
 *
 * Created on 1.april 2024
 */
package neqsim.thermodynamicoperations.flashops;

import static neqsim.thermo.ThermodynamicModelSettings.phaseFractionMinimumLimit;
import java.io.Serializable;
import java.util.Arrays;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * RachfordRice classes.
 *
 * @author Even Solbraa
 */
public class RachfordRice implements Serializable {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(RachfordRice.class);

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double[] beta = new double[2];

    // alternative use Nielsen2023 or
    private static volatile String method = "Nielsen2023";

    // Michelsen2001
    // Work arrays reused across iterations
    private double[] c = new double[0];

    private double[] d = new double[0];

    public static String getMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setMethod(String method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcBeta(double[] K, double[] z) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcBetaMichelsen2001(double[] K, double[] z) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcBetaNielsen2023(double[] K, double[] z) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public final double calcBetaS(SystemInterface system) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
