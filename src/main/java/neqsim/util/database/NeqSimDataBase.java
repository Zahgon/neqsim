package neqsim.util.database;

import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.h2.jdbc.JdbcSQLSyntaxErrorException;

/**
 * NeqSimDataBase class.
 *
 * @author Even Solbraa
 * @version Dec 2018
 */
public class NeqSimDataBase implements neqsim.util.util.FileSystemSettings, java.io.Serializable, AutoCloseable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(NeqSimDataBase.class);

    /**
     * Constant <code>dataBasePath=""</code>.
     */
    public static String dataBasePath = "";

    private static boolean createTemporaryTables = false;

    private static String username = "remote";

    private static String password = "remote";

    // Default databasetype
    private static String dataBaseType = "H2fromCSV";

    private static String connectionString = "jdbc:h2:mem:neqsimthermodatabase";

    /**
     * True if h2 database has been initialized, i.e., populated with tables
     */
    private static volatile boolean h2IsInitialized = false;

    /**
     * True while h2 database is being initialized.
     */
    private static volatile boolean h2IsInitalizing = false;

    // static String dataBaseType = "MSAccessUCanAccess";
    // public static String connectionString =
    // "jdbc:ucanaccess://C:/Users/esol/OneDrive -
    // Equinor/programming/neqsimdatabase/MSAccess/NeqSimDataBase.mdb;memory=true";
    private transient Statement statement = null;

    protected transient Connection databaseConnection = null;

    /**
     * Constructor for NeqSimDataBase.
     */
    public NeqSimDataBase() {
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

    public Statement getStatement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStatement(Statement statement) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean execute(String sqlString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void executeQuery(String sqlString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResultSet getResultSet(String sqlString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void close() throws SQLException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean createTemporaryTables() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setCreateTemporaryTables(boolean createTemporaryTables) {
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

    public static String[] getComponentNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean hasComponent(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean hasTempComponent(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void updateTable(String tableName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void useExtendedComponentDatabase(boolean useExtendedDatabase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Checks whether a table exists and contains at least one row.
     *
     * @param tableName Name of table to check.
     * @return true if the table exists and is readable, false otherwise.
     */
    private static boolean tableIsUsable(String tableName) {
        try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase();
            java.sql.ResultSet dataSet = database.getResultSet("SELECT COUNT(*) FROM " + tableName)) {
            return dataSet.next() && dataSet.getInt(1) > 0;
        } catch (Exception ex) {
            return false;
        }
    }

    public static void updateTable(String tableName, String path) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void replaceTable(String tableName, String path) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void initH2DatabaseFromCSVfiles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
