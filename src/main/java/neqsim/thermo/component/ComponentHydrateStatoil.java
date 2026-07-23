package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseInterface;

/**
 * ComponentHydrateStatoil class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ComponentHydrateStatoil extends ComponentHydrate {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentHydrateStatoil.class);

    double[][] coordNumb = new double[2][2];

    double[][] cavRadius = new double[2][2];

    double[][] cavNumb = new double[2][2];

    double[][] cavprwat = new double[2][2];

    /**
     * Constructor for ComponentHydrateStatoil.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentHydrateStatoil(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        coordNumb[0][0] = 20.0;
        coordNumb[0][1] = 24.0;
        cavRadius[0][0] = 3.95;
        cavRadius[0][1] = 4.33;
        cavNumb[0][0] = 2.0;
        cavNumb[0][1] = 6.0;
        cavprwat[0][0] = 1.0 / 23.0;
        cavprwat[0][1] = 3.0 / 23.0;
        coordNumb[1][0] = 20.0;
        coordNumb[1][1] = 28.0;
        cavRadius[1][0] = 3.91;
        cavRadius[1][1] = 4.73;
        cavNumb[1][0] = 16.0;
        cavNumb[1][1] = 8.0;
        cavprwat[1][0] = 2.0 / 17.0;
        cavprwat[1][1] = 1.0 / 17.0;
    }

    @Override
    public double fugcoef(PhaseInterface phase, int numberOfComps, double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcYKI(int stucture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcCKI(int stucture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double potIntegral(int stucture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPot(double radius, int struccture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double delt(double n, double radius, int struccture, int cavityType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
