package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseInterface;

/**
 * ComponentHydrateKluda class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ComponentHydrateKluda extends Component {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentHydrateKluda.class);

    double par1_struc1 = 17.44;

    double par2_struc1 = -6003.9;

    double par1_struc2 = 17.332;

    double par2_struc2 = -6017.6;

    int hydrateStructure = 0;

    // [structure][cavitytype]
    double[][][] coordNumb = new double[3][2][2];

    // [structure][cavitytype]
    double[][][] cavRadius = new double[3][2][2];

    // [structure][cavitytype]
    double[][] cavNumb = new double[2][2];

    // [structure][cavitytype]
    double[][] cavprwat = new double[2][2];

    double[] reffug = new double[20];

    /**
     * Constructor for ComponentHydrateKluda.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentHydrateKluda(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        coordNumb[0][0][0] = 20.0;
        coordNumb[0][0][1] = 24.0;
        cavRadius[0][0][0] = 3.906;
        cavRadius[0][0][1] = 4.326;
        coordNumb[1][0][0] = 20.0;
        coordNumb[1][0][1] = 24.0;
        cavRadius[1][0][0] = 6.593;
        cavRadius[1][0][1] = 7.078;
        coordNumb[2][0][0] = 50.0;
        coordNumb[2][0][1] = 50.0;
        cavRadius[2][0][0] = 8.086;
        cavRadius[2][0][1] = 8.285;
        cavNumb[0][0] = 2.0;
        cavNumb[0][1] = 6.0;
        cavprwat[0][0] = 1.0 / 23.0;
        cavprwat[0][1] = 3.0 / 23.0;
        coordNumb[0][1][0] = 20.0;
        coordNumb[0][1][1] = 28.0;
        cavRadius[0][1][0] = 3.902;
        cavRadius[0][1][1] = 4.683;
        cavNumb[1][0] = 16.0;
        cavNumb[1][1] = 8.0;
        cavprwat[1][0] = 2.0 / 17.0;
        cavprwat[1][1] = 1.0 / 17.0;
    }

    public double fugcoef(PhaseInterface phase, int numberOfComps, double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dfugdt(PhaseInterface phase, int numberOfComps, double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStructure(int structure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEmptyHydrateStructureVapourPressure(int type, double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEmptyHydrateStructureVapourPressuredT(int type, double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcYKI(int stucture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCKI(int stucture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRefFug(int compNumbm, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double potIntegral(int intnumb, int stucture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPot(int intnumb, double radius, int struccture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double delt(int intnumb, double n, double radius, int struccture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
