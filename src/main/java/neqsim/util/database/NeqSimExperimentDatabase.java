package neqsim.util.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * NeqSimExperimentDatabase class.
 *
 * @author Even Solbraa
 * @version Dec 2018
 */
public class NeqSimExperimentDatabase implements neqsim.util.util.FileSystemSettings, java.io.Serializable {

    public boolean createTemporaryTables() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCreateTemporaryTables(boolean createTemporaryTables) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(NeqSimExperimentDatabase.class);

    /**
     * Constant <code>dataBasePath=""</code>.
     */
    public static String dataBasePath = "";

    /**
     * Constant <code>username=""</code>
     */
    public static String username = "";

    /**
     * Constant <code>password=""</code>
     */
    public static String password = "";

    private static boolean createTemporaryTables = false;

    private static String dataBaseType = "MSAccessUCanAccess";

    /**
     * Constant <code>connectionString="jdbc:ucanaccess://C:/Users/esol/OneDriv"{trunked}</code>.
     */
    public static String connectionString = "jdbc:ucanaccess://C:/Users/esol/OneDrive - Equinor/programming/neqsimdatabase/MSAccess/NeqSimExperimentalData.mdb;memory=true";

    private transient Statement statement = null;

    protected transient Connection databaseConnection = null;

    /**
     * Constructor for NeqSimExperimentDatabase.
     */
    public NeqSimExperimentDatabase() {
        setDataBaseType(dataBaseType);
        try {
            databaseConnection = this.openConnection();
            statement = databaseConnection.createStatement();
        } catch (Exception ex) {
            logger.error("SQLException ", ex);
            throw new RuntimeException(ex);
        }
    }

    public Connection openConnection() throws SQLException, ClassNotFoundException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Connection getConnection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResultSet getResultSet(String sqlString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void execute(String sqlString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String getDataBaseType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setDataBaseType(String aDataBaseType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setDataBaseType(String aDataBaseType, String connectionString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Statement getStatement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStatement(Statement statement) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setUsername(String aUsername) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setPassword(String aPassword) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String getConnectionString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setConnectionString(String aConnectionString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
