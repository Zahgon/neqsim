package neqsim.thermo.atomelement;

import java.util.Arrays;
import java.util.Objects;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.component.ComponentGEUnifac;
import neqsim.thermo.phase.PhaseGEUnifac;

/**
 * UNIFACgroup class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class UNIFACgroup implements ThermodynamicConstantsInterface, Comparable<UNIFACgroup> {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(UNIFACgroup.class);

    double R = 0.0;

    double Q = 0.0;

    int n = 0;

    double xComp = 0.0;

    double QComp = 0.0;

    double QMix = 0.0;

    // , xMixdN = null;
    public double[] QMixdN = null;

    double[] lnGammaMixdn = new double[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];

    double lnGammaComp = 0.0;

    double lnGammaMix = 0.0;

    double lnGammaCompdT = 0.0;

    double lnGammaMixdT = 0.0;

    private double lnGammaCompdTdT = 0.0;

    private double lnGammaMixdTdT = 0.0;

    int groupIndex = 0;

    String groupName = "";

    int mainGroup = 0;

    int subGroup = 0;

    public double[] getQMixdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setQMixdN(double[] QMixdN) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for UNIFACgroup.
     */
    public UNIFACgroup() {
    }

    /**
     * Constructor for UNIFACgroup.
     *
     * @param groupNumber a int
     * @param temp a int
     */
    public UNIFACgroup(int groupNumber, int temp) {
        try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase()) {
            java.sql.ResultSet dataSet = null;
            try {
                dataSet = database.getResultSet(("SELECT * FROM unifacgroupparam WHERE Secondary=" + groupNumber + ""));
                dataSet.next();
                dataSet.getClob("name");
            } catch (Exception ex) {
                dataSet.close();
                dataSet = database.getResultSet(("SELECT * FROM unifacgroupparam WHERE Secondary=" + groupNumber + ""));
                dataSet.next();
            }
            n = temp;
            R = Double.parseDouble(dataSet.getString("VolumeR"));
            Q = Double.parseDouble(dataSet.getString("SurfAreaQ"));
            mainGroup = Integer.parseInt(dataSet.getString("Main"));
            subGroup = Integer.parseInt(dataSet.getString("Secondary"));
            groupName = dataSet.getString("Name");
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public double getR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setR(double R) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getQ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setQ(double Q) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setN(int n) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMainGroup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMainGroup(int mainGroup) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getSubGroup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSubGroup(int subGroup) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.lang.String getGroupName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGroupName(java.lang.String groupName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int compareTo(UNIFACgroup o) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    // @Override
    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcXComp(ComponentGEUnifac component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public double calcXMix(PhaseGEUnifac phase) { double temp = 0.0, temp2 = 0.0, tempVal = 0.0;
   *
   * for (int j = 0; j < phase.getNumberOfComponents(); j++) { for (int i = 0; i < ((ComponentGEUnifac)
   * phase.getComponent(j)).getNumberOfUNIFACgroups(); i++) { tempVal = phase.getComponent(j).getNumberOfMolesInPhase()
   * * ((ComponentGEUnifac) phase.getComponent(j)).getUnifacGroup(i).getN(); temp += tempVal; if (((ComponentGEUnifac)
   * phase.getComponent(j)).getUnifacGroup(i).getSubGroup() == subGroup) { temp2 += tempVal; } } } xMix = temp2 / temp;
   * return xMix; }
   */
    public double calcQComp(ComponentGEUnifac component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcQMix(PhaseGEUnifac phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calcQMixdN(PhaseGEUnifac phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getQMixdN(int comp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public double getXMixdN(int comp) { return xMixdN[comp]; }
   *
   * public void setXMixdN(double[] xMixdN) { this.xMixdN = xMixdN; }
   */
    public double getXComp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setXComp(double xComp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getQComp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setQComp(double QComp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getQMix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setQMix(double QMix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getGroupIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGroupIndex(int groupIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLnGammaComp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLnGammaComp(double lnGammaComp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLnGammaMix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLnGammaMixdn(int compNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLnGammaMixdn(double lnGammaMixdn1, int compNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLnGammaMix(double lnGammaMix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLnGammaCompdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLnGammaCompdT(double lnGammaCompdT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLnGammaMixdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLnGammaMixdT(double lnGammaMixdT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLnGammaCompdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLnGammaCompdTdT(double lnGammaCompdTdT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLnGammaMixdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLnGammaMixdTdT(double lnGammaMixdTdT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
