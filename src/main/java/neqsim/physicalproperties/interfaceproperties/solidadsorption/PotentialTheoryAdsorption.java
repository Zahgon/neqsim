package neqsim.physicalproperties.interfaceproperties.solidadsorption;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * PotentialTheoryAdsorption class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class PotentialTheoryAdsorption implements AdsorptionInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PotentialTheoryAdsorption.class);

    SystemInterface system;

    // = 7.458; //7.630; // J/mol
    double[] eps0;

    // = 3.284; // * 1e-3; // m^3/kg
    double[] z0;

    // = 2.0;
    double[] beta;

    int integrationSteps = 500;

    double totalSurfaceExcess;

    double[][] compositionSurface;

    double[][] fugacityField;

    double[][] zField;

    double[][] epsField;

    double[] pressureField;

    double[] surfaceExcess;

    double[] surfaceExcessMolFraction;

    double[] deltaz;

    String solidMaterial = "AC";

    private boolean calculated = false;

    /**
     * Constructor for PotentialTheoryAdsorption.
     */
    public PotentialTheoryAdsorption() {
    }

    /**
     * Constructor for PotentialTheoryAdsorption.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public PotentialTheoryAdsorption(SystemInterface system) {
        this.system = system;
        compositionSurface = new double[integrationSteps][system.getPhase(0).getNumberOfComponents()];
        pressureField = new double[integrationSteps];
        zField = new double[system.getPhase(0).getNumberOfComponents()][integrationSteps];
        epsField = new double[system.getPhase(0).getNumberOfComponents()][integrationSteps];
        fugacityField = new double[system.getPhase(0).getNumberOfComponents()][integrationSteps];
        deltaz = new double[system.getPhase(0).getNumberOfComponents()];
    }

    @Override
    public void setSolidMaterial(String solidM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcAdsorption(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSurfaceExcess(int component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalSurfaceExcess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public IsothermType getIsothermType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isCalculated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSurfaceExcess(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void readDBParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
