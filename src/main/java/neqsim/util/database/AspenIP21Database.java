package neqsim.util.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * AspenIP21Database class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AspenIP21Database implements neqsim.util.util.FileSystemSettings, java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(AspenIP21Database.class);

    protected transient Connection databaseConnection = null;

    private static String dataBaseType = "Karsto";

    private transient Statement statement = null;

    /**
     * Constructor for AspenIP21Database.
     */
    public AspenIP21Database() {
        try {
            if (dataBaseType.equals("Karsto")) {
                Class.forName("sun.jdbc.odbc.JdbcOdbcDriver").getDeclaredConstructor().newInstance();
            }
        } catch (Exception ex) {
            logger.error("error in Online Karsto ", ex);
            logger.error("The database must be registered on the local DBMS to work.");
        }
        try {
            databaseConnection = this.openConnection("Karsto");
            setStatement(databaseConnection.createStatement());
        } catch (Exception ex) {
            logger.error("SQLException ", ex);
        }
    }

    public Connection openConnection(String database) throws SQLException, ClassNotFoundException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStatement(Statement statement) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResultSet getResultSet(String sqlString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResultSet getResultSet(String database, String sqlString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Statement getStatement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
