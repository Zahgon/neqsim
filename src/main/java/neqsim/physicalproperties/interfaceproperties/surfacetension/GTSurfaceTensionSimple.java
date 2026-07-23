package neqsim.physicalproperties.interfaceproperties.surfacetension;

import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.DecompositionSolver;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.system.SystemInterface;

/**
 * GTSurfaceTensionSimple class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class GTSurfaceTensionSimple extends SurfaceTension {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(GTSurfaceTensionSimple.class);

    int ite_step = 200;

    SystemInterface localSystem = null;

    double[][] den_interface = null;

    double[] z_step = null;

    double[] pressure_interface = null;

    boolean calcInfluenceParameter = true;

    double[] influenceParam;

    private double[][][] dmudn2 = null;

    /**
     * Constructor for GTSurfaceTensionSimple.
     */
    public GTSurfaceTensionSimple() {
    }

    /**
     * Constructor for GTSurfaceTensionSimple.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public GTSurfaceTensionSimple(SystemInterface system) {
        super(system);
    }

    public void calcInfluenceParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcSurfaceTension(int interface1, int interface2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getMolarDensity(int compnum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getMolarDensityTotal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getz() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInfluenceParameter(double interfaceTension, int componentNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][][] getDmudn2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDmudn2(double[][][] dmudn2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
