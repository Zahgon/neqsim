package neqsim.thermodynamicoperations.flashops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.ejml.data.Complex_F64;
import org.ejml.data.DMatrixRMaj;
import org.ejml.dense.row.factory.DecompositionFactory_DDRM;
import org.ejml.interfaces.decomposition.EigenDecomposition_F64;
import org.ejml.simple.SimpleMatrix;
import neqsim.thermo.system.SystemInterface;

/**
 * CriticalPointFlash class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class CriticalPointFlash extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(CriticalPointFlash.class);

    SimpleMatrix Mmatrix = null;

    SimpleMatrix Nmatrix = null;

    SimpleMatrix fmatrix = null;

    int numberOfComponents;

    double Vc0;

    double Tc0;

    /**
     * Constructor for CriticalPointFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public CriticalPointFlash(SystemInterface system) {
        this.system = system;
        // clonedsystem = system.clone();
        numberOfComponents = system.getPhase(0).getNumberOfComponents();
        Mmatrix = new SimpleMatrix(numberOfComponents, numberOfComponents);
        Nmatrix = new SimpleMatrix(numberOfComponents, numberOfComponents);
        fmatrix = new SimpleMatrix(numberOfComponents, 1);
    }

    public void calcMmatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimpleMatrix getCriticalEigenVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdpd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
