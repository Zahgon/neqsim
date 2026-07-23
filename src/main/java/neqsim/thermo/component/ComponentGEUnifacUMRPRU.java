package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.atomelement.UNIFACgroup;
import neqsim.thermo.phase.PhaseGEUnifac;
import neqsim.thermo.phase.PhaseGEUnifacUMRPRU;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentGEUnifacUMRPRU class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentGEUnifacUMRPRU extends ComponentGEUnifac {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentGEUnifacUMRPRU.class);

    int numberOfUnifacSubGroups = 139;

    double[][] aij = null;

    double[][] aijdT = null;

    double[][] aijdTdT = null;

    double[][] tempExpaij = null;

    double oldTemperature = -10.0;

    double old2Temperature = -10;

    double[] sum2Comp = null;

    double[] sum2Mix = null;

    double[] sum2CompdT = null;

    double[] sum2CompdTdT = null;

    double[] sum2MixdT = null;

    double[] sum2MixdTdT = null;

    /**
     * Constructor for ComponentGEUnifacUMRPRU.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentGEUnifacUMRPRU(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        // System.out.println("finished reading UNIFAC ");
        if (name.contains("_PC")) {
            double number = getMolarMass() / 0.014;
            int intNumb = (int) Math.round(number) - 2;
            unifacGroups.clear();
            unifacGroups.add(new UNIFACgroup(1, 2));
            unifacGroups.add(new UNIFACgroup(2, intNumb));
            unifacGroupsArray = unifacGroups.toArray(unifacGroupsArray);
            // System.out.println("adding unifac pseudo.." + intNumb);
            for (int i = 0; i < getNumberOfUNIFACgroups(); i++) {
                getUnifacGroup(i).calcXComp(this);
            }
            for (int i = 0; i < getNumberOfUNIFACgroups(); i++) {
                getUnifacGroup(i).calcQComp(this);
            }
            return;
        }
        try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase()) {
            java.sql.ResultSet dataSet = null;
            try {
                dataSet = database.getResultSet(("SELECT * FROM unifaccompumrpru WHERE Name='" + name + "'"));
                dataSet.next();
                // dataSet.getClob("name");
            } catch (Exception ex) {
                dataSet.close();
                dataSet = database.getResultSet(("SELECT * FROM unifaccompumrpru WHERE Name='" + name + "'"));
                dataSet.next();
                logger.error("Something went wrong. Closing database.", ex);
            }
            unifacGroups.clear();
            for (int p = 1; p < numberOfUnifacSubGroups; p++) {
                int temp = Integer.parseInt(dataSet.getString("sub" + Integer.toString(p)));
                if (temp > 0) {
                    unifacGroups.add(new UNIFACgroup(p, temp));
                    // System.out.println("compUMR " + name + " adding UNIFAC group " +
                    // p);
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        unifacGroupsArray = unifacGroups.toArray(unifacGroupsArray);
        for (int i = 0; i < getNumberOfUNIFACgroups(); i++) {
            getUnifacGroup(i).calcXComp(this);
        }
        for (int i = 0; i < getNumberOfUNIFACgroups(); i++) {
            getUnifacGroup(i).calcQComp(this);
        }
    }

    @Override
    public void initPCUNIFACGroups() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcTempExpaij(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcSum2Comp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcSum2CompdTdT(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calclnGammak(int k, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calclnGammakdn(int k, PhaseInterface phase, int derCompNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calclnGammakdTdT(int k, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // TODO impement dlngammadn
    @Override
    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcUnifacGroupParams(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcUnifacGroupParamsdT(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcGammaNumericalDerivatives(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getaij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getaijdT(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getaijdTdT(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcaij(PhaseInterface phase, int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcaijdT(PhaseInterface phase, int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcaijdTdT(PhaseInterface phase, int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
