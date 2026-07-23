package neqsim.datapresentation.filehandling;

import java.io.File;
import java.io.FileWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * TextFile class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class TextFile implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(TextFile.class);

    String fileName = "c:/example.txt";

    String[][] values;

    /**
     * Constructor for TextFile.
     */
    public TextFile() {
    }

    public void setOutputFileName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void newFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setValues(String[][] values) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setValues(double[][] valuesloca) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void createFile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
