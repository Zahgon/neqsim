package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseDesmukhMather;
import neqsim.thermo.phase.PhaseGE;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentDesmukhMather class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentDesmukhMather extends ComponentGE {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double deshMathIonicDiameter = 1.0;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentDesmukhMather.class);

    /**
     * Constructor for ComponentDesmukhMather.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentDesmukhMather(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        java.sql.ResultSet dataSet = null;
        try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase()) {
            if (!name.equals("default")) {
                try {
                    dataSet = database.getResultSet(("SELECT * FROM comptemp WHERE name='" + name + "'"));
                    dataSet.next();
                    dataSet.getString("FORMULA");
                } catch (Exception ex) {
                    dataSet.close();
                    logger.info("no parameters in tempcomp -- trying comp.. " + name);
                    dataSet = database.getResultSet(("SELECT * FROM comp WHERE name='" + name + "'"));
                    dataSet.next();
                }
                deshMathIonicDiameter = Double.parseDouble(dataSet.getString("DeshMatIonicDiameter"));
            }
        } catch (Exception ex) {
            logger.error("error in comp");
        }
    }

    @Override
    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double[][] HValpha, double[][] HVgij, double[][] intparam, String[][] mixRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoef(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolality(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
