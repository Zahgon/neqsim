/*
 * ComponentGEUniquac.java
 *
 * Created on 10. juli 2000, 21:06
 */
package neqsim.thermo.component;

import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.atomelement.UNIFACgroup;
import neqsim.thermo.phase.PhaseGEUnifac;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentGEUnifac class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentGEUnifac extends ComponentGEUniquac {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentGEUnifac.class);

    ArrayList<UNIFACgroup> unifacGroups = new ArrayList<UNIFACgroup>();

    UNIFACgroup[] unifacGroupsArray = new UNIFACgroup[0];

    double[] lnGammakComp = null;

    double[] lnGammakMix = null;

    double Q = 0.0;

    double R = 0.0;

    int numberOfUnifacSubGroups = 133;

    /**
     * Constructor for ComponentGEUnifac.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentGEUnifac(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        if (!this.getClass().equals(ComponentGEUnifac.class)) {
            return;
        }
        if (name.contains("_PC")) {
            double number = getMolarMass() / 0.014;
            int intNumb = (int) Math.round(number) - 2;
            unifacGroups.add(new UNIFACgroup(1, 2));
            unifacGroups.add(new UNIFACgroup(2, intNumb));
            logger.info("adding unifac pseudo.." + intNumb);
            return;
        }
        try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase()) {
            java.sql.ResultSet dataSet = null;
            try {
                dataSet = database.getResultSet(("SELECT * FROM unifaccomp WHERE Name='" + name + "'"));
                dataSet.next();
                dataSet.getClob("name");
            } catch (Exception ex) {
                dataSet.close();
                dataSet = database.getResultSet(("SELECT * FROM unifaccomp WHERE Name='" + name + "'"));
                dataSet.next();
            }
            for (int p = 1; p < numberOfUnifacSubGroups; p++) {
                int temp = Integer.parseInt(dataSet.getString("sub" + Integer.toString(p)));
                if (temp > 0) {
                    unifacGroups.add(new UNIFACgroup(p, temp));
                    // System.out.println("comp " + name + " adding UNIFAC group " + p);
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public void initPCUNIFACGroups() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addUNIFACgroup(int p, int n) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getQ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoef(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calclnGammak(int k, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoefDiffPres(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoefDiffTemp(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public double fugcoefDiffPres(PhaseInterface phase, int numberOfComponents, double temperature, double pressure,
   * PhaseType pt){ // NumericalDerivative deriv = new NumericalDerivative(); // System.out.println("dfugdP : " +
   * NumericalDerivative.fugcoefDiffPres(this, phase, numberOfComponents, temperature, pressure, pt)); return
   * NumericalDerivative.fugcoefDiffPres(this, phase, numberOfComponents, temperature, pressure, pt); }
   *
   * public double fugcoefDiffTemp(PhaseInterface phase, int numberOfComponents, double temperature, double pressure,
   * PhaseType pt){ NumericalDerivative deriv = new NumericalDerivative(); // System.out.println("dfugdT : " +
   * NumericalDerivative.fugcoefDiffTemp(this, phase, numberOfComponents, temperature, pressure, pt)); return
   * NumericalDerivative.fugcoefDiffTemp(this, phase, numberOfComponents, temperature, pressure, pt); }
   */
    public ArrayList<UNIFACgroup> getUnifacGroups2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UNIFACgroup[] getUnifacGroups() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.thermo.atomelement.UNIFACgroup getUnifacGroup2(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.thermo.atomelement.UNIFACgroup getUnifacGroup(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUnifacGroups(ArrayList<UNIFACgroup> unifacGroups) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfUNIFACgroups() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setQ(double Q) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setR(double R) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
