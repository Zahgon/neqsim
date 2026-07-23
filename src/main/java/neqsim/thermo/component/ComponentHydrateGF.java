package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentHydrateGF class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ComponentHydrateGF extends ComponentHydrate {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentHydrateGF.class);

    // [structure][cavitytype]
    double[][] Ak = new double[2][2];

    // [structure][cavitytype]
    double[][] Bk = new double[2][2];

    /**
     * Constructor for ComponentHydrateGF.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentHydrateGF(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        java.sql.ResultSet dataSet = null;
        if (!name.equals("default")) {
            try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase()) {
                // System.out.println("reading GF hydrate parameters ..............");
                try {
                    dataSet = database.getResultSet(("SELECT * FROM comp WHERE name='" + name + "'"));
                    dataSet.next();
                    dataSet.getString("ID");
                } catch (Exception ex) {
                    logger.info("no parameters in tempcomp -- trying comp.. " + name);
                    dataSet.close();
                    dataSet = database.getResultSet(("SELECT * FROM comp WHERE name='" + name + "'"));
                    dataSet.next();
                }
                Ak[0][0] = Double.parseDouble(dataSet.getString("A1_SmallGF"));
                Bk[0][0] = Double.parseDouble(dataSet.getString("B1_SmallGF"));
                Ak[0][1] = Double.parseDouble(dataSet.getString("A1_LargeGF"));
                Bk[0][1] = Double.parseDouble(dataSet.getString("B1_LargeGF"));
                Ak[1][0] = Double.parseDouble(dataSet.getString("A2_SmallGF"));
                Bk[1][0] = Double.parseDouble(dataSet.getString("B2_SmallGF"));
                Ak[1][1] = Double.parseDouble(dataSet.getString("A2_LargeGF"));
                Bk[1][1] = Double.parseDouble(dataSet.getString("B2_LargeGF"));
                dataSet.close();
            } catch (Exception ex) {
                logger.error("error in comp");
            } finally {
                try {
                    dataSet.close();
                } catch (Exception ex) {
                    logger.error("error closing database.....");
                }
            }
        }
    }

    @Override
    public double fugcoef(PhaseInterface phase, int numberOfComps, double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fugcoef2(PhaseInterface phase, int numberOfComps, double temp, double pres) {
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
}
