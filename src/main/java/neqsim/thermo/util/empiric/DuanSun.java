package neqsim.thermo.util.empiric;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemElectrolyteCPAstatoil;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * DuanSun class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class DuanSun {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(DuanSun.class);

    double[] c = new double[] { 0.1, 0.2, 0.3, 0.4, 0.5 };

    double[] d = new double[] { 0.1, 0.2, 0.3, 0.4, 0.5 };

    /**
     * Constructor for DuanSun.
     */
    public DuanSun() {
    }

    public double bublePointPressure(double temperature, double x_CO2, double salinity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCO2solubility(double temperature, double pressure, double salinity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
