package neqsim.standards.gasquality;

import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.DecompositionSolver;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * UKspecifications_ICF_SI class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class UKspecifications_ICF_SI extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(UKspecifications_ICF_SI.class);

    String componentName = "";

    String unit = "-";

    Standard_ISO6976 iso6976 = null;

    double propaneNumber = 0.0;

    /**
     * Constructor for UKspecifications_ICF_SI.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public UKspecifications_ICF_SI(SystemInterface thermoSystem) {
        super("UKspecifications_ICF_SI", "UKspecifications_ICF_SI", thermoSystem);
        iso6976 = new Standard_ISO6976(thermoSystem, 15, 15, "volume");
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getUnit(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isOnSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcPropaneNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcWithNitrogenAsInert() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
