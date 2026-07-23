/*
 * DataReader.java
 *
 * Created on 1. februar 2001, 11:38
 */
package neqsim.statistics.experimentalsamplecreation.readdatafromfile;

import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.StringTokenizer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * DataReader class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class DataReader implements DataReaderInterface {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(DataReader.class);

    protected String fileName;

    protected ArrayList<DataObject> sampleObjectList = new ArrayList<DataObject>();

    /**
     * Constructor for DataReader.
     */
    public DataReader() {
    }

    /**
     * Constructor for DataReader.
     *
     * @param fileName a {@link java.lang.String} object
     */
    public DataReader(String fileName) {
        this.fileName = fileName;
        readData();
    }

    @Override
    public void readData() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ArrayList<DataObject> getSampleObjectList() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
