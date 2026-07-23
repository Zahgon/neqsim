package neqsim.thermodynamicoperations.flashops.saturationops;

import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * WaterDewPointEquilibriumLine class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class WaterDewPointEquilibriumLine extends ConstantDutyTemperatureFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double[][] hydratePoints = null;

    double minPressure = 1.0;

    double maxPressure = 200.0;

    int numberOfPoints = 10;

    /**
     * Constructor for WaterDewPointEquilibriumLine.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param minPres a double
     * @param maxPres a double
     */
    public WaterDewPointEquilibriumLine(SystemInterface system, double minPres, double maxPres) {
        super(system);
        minPressure = minPres;
        maxPressure = maxPres;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getPoints(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
