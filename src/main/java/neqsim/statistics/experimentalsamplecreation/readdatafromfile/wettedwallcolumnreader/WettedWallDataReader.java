/*
 * WettedWallDataReader.java
 *
 * Created on 1. februar 2001, 13:05
 */
package neqsim.statistics.experimentalsamplecreation.readdatafromfile.wettedwallcolumnreader;

import java.io.RandomAccessFile;
import java.util.StringTokenizer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.statistics.experimentalsamplecreation.readdatafromfile.DataReader;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * WettedWallDataReader class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class WettedWallDataReader extends DataReader {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(WettedWallDataReader.class);

    /**
     * Constructor for WettedWallDataReader.
     */
    public WettedWallDataReader() {
    }

    /**
     * Constructor for WettedWallDataReader.
     *
     * @param fileName a {@link java.lang.String} object
     */
    public WettedWallDataReader(String fileName) {
        super(fileName);
    }

    @Override
    public void readData() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
