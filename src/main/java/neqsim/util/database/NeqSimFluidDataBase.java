package neqsim.util.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * NeqSimFluidDataBase class.
 *
 * @author esol
 * @version The database is used for storing fluid info and recreating a fluid it uses the database neqsimfluiddatabase
 * for storing fluid information
 */
public class NeqSimFluidDataBase implements neqsim.util.util.FileSystemSettings, java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(NeqSimFluidDataBase.class);

    static boolean started = false;

    protected transient Connection databaseConnection;

    /**
     * Constant <code>useOnlineBase=false</code>.
     */
    public static boolean useOnlineBase = false;

    static int numb = 0;

    transient Statement statement = null;

    /**
     * Constructor for NeqSimFluidDataBase.
     */
    public NeqSimFluidDataBase() {
        try {
            if (useOnlineBase) {
                // Class.forName("org.gjt.mm.mysql.Driver");
            } else {
                numb++;
                if (numb == 1) {
                    Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
                }
            }
            databaseConnection = this.openConnection("FluidDatabase");
            statement = databaseConnection.createStatement();
        } catch (Exception ex) {
            logger.error("error in FluidDatabase ", ex);
            logger.error("The database must be rgistered on the local DBMS to work.");
        }
    }

    public Connection openConnection(String database) throws SQLException, ClassNotFoundException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Connection getConnection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResultSet getResultSet(String database, String sqlString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResultSet getResultSet(String sqlString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void execute(String sqlString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
