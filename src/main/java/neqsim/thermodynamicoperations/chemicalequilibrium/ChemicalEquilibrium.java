/*
 * ChemicalEquilibrium.java
 *
 * Created on 5. mai 2002, 20:53
 */
package neqsim.thermodynamicoperations.chemicalequilibrium;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.BaseOperation;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * ChemicalEquilibrium class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class ChemicalEquilibrium extends BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ChemicalEquilibrium.class);

    SystemInterface system;

    /**
     * Constructor for ChemicalEquilibrium.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ChemicalEquilibrium(SystemInterface system) {
        this.system = system;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getPoints(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
