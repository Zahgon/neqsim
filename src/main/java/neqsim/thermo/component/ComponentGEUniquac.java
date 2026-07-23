/*
 * ComponentGEUniquac.java
 *
 * Created on 10. juli 2000, 21:06
 */
package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentGEUniquac class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentGEUniquac extends ComponentGE {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentGEUniquac.class);

    double r = 0;

    double q = 0;

    /**
     * Constructor for ComponentGEUniquac.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentGEUniquac(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        if (!this.getClass().equals(ComponentGEUniquac.class)) {
            return;
        }
        if (name.contains("_PC")) {
            // double number = getMolarMass() / 0.014;
            // int intNumb = (int) Math.round(number) - 2;
            r = 1.0;
            q = 1.0;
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
            r = Double.parseDouble(dataSet.getString("rUNIQUAQ"));
            q = Double.parseDouble(dataSet.getString("qUNIQUAQ"));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public double fugcoef(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double[][] HValpha, double[][] HVgij, double[][] intparam, String[][] mixRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fugcoefDiffPres(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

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
    public double getr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getq() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
