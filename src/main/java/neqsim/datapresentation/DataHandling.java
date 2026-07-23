package neqsim.datapresentation;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * DataHandling class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class DataHandling {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(DataHandling.class);

    /**
     * Constructor for DataHandling.
     */
    public DataHandling() {
    }

    public int getItemCount(int series) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getLegendItemCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getLegendItemLabels() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getSeriesCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSeriesName(int series) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Number getXValue(int series, int item) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Number getYValue(int series, int item) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void printToFile(double[][] points, String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
