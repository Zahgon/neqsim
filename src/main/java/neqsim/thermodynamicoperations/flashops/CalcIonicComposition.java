/*
 * CalcIonicComposition.java
 *
 * Created on 8. mars 2001, 10:56
 */
package neqsim.thermodynamicoperations.flashops;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * CalcIonicComposition class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class CalcIonicComposition extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    Logger logger = LogManager.getLogger(CalcIonicComposition.class);

    int phaseNumber;

    String[][] resultTable = null;

    /**
     * Constructor for CalcIonicComposition.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param phaseNum a int
     */
    public CalcIonicComposition(SystemInterface system, int phaseNum) {
        this.system = system;
        phaseNumber = phaseNum;
    }

    @Override
    public void run() {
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
