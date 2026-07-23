package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.util.database.NeqSimDataBase;

/**
 * ComponentHydratePVTsim class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ComponentHydratePVTsim extends ComponentHydrate {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentHydratePVTsim.class);

    // [structure][cavitytype]
    double[][] Ak = new double[2][2];

    // [structure][cavitytype]
    double[][] Bk = new double[2][2];

    /**
     * Constructor for ComponentHydratePVTsim.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentHydratePVTsim(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        java.sql.ResultSet dataSet = null;
        if (!name.equals("default")) {
            try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase()) {
                logger.info("reading hydrate parameters ..............");
                try {
                    if (NeqSimDataBase.createTemporaryTables()) {
                        dataSet = database.getResultSet(("SELECT * FROM comptemp WHERE name='" + name + "'"));
                    } else {
                        dataSet = database.getResultSet(("SELECT * FROM comp WHERE name='" + name + "'"));
                    }
                    dataSet.next();
                } catch (Exception ex) {
                    dataSet.close();
                    logger.info("no parameters in tempcomp -- trying comp.. " + name);
                    dataSet = database.getResultSet(("SELECT * FROM comp WHERE name='" + name + "'"));
                    dataSet.next();
                }
                Ak[0][0] = Double.parseDouble(dataSet.getString("HydrateA1Small"));
                Bk[0][0] = Double.parseDouble(dataSet.getString("HydrateB1Small"));
                Ak[0][1] = Double.parseDouble(dataSet.getString("HydrateA1Large"));
                Bk[0][1] = Double.parseDouble(dataSet.getString("HydrateB1Large"));
                Ak[1][0] = Double.parseDouble(dataSet.getString("HydrateA2Small"));
                Bk[1][0] = Double.parseDouble(dataSet.getString("HydrateB2Small"));
                Ak[1][1] = Double.parseDouble(dataSet.getString("HydrateA2Large"));
                Bk[1][1] = Double.parseDouble(dataSet.getString("HydrateB2Large"));
            } catch (Exception ex) {
                logger.error("error in comp");
            } finally {
                try {
                    dataSet.close();
                } catch (Exception ex2) {
                    logger.error("error closing comp hydrate database....." + name);
                }
            }
        }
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

    public double calcDeltaChemPot(PhaseInterface phase, int numberOfComps, double temp, double pres, int hydrateStruct) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
