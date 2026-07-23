package neqsim.process.measurementdevice.online;

import java.util.Date;

/**
 * OnlineSignal class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class OnlineSignal implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUnit(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    Date dateStamp = new Date();

    String name = "";

    String plantName = "Kaarsto";

    String transmitterName = "21TI1117";

    transient java.sql.ResultSet dataSet = null;

    double value = 1.0;

    private String unit = "C";

    transient neqsim.util.database.AspenIP21Database database = null;

    /**
     * Constructor for OnlineSignal.
     *
     * @param plantName a {@link java.lang.String} object
     * @param transmitterName a {@link java.lang.String} object
     */
    public OnlineSignal(String plantName, String transmitterName) {
        this.plantName = plantName;
        this.transmitterName = transmitterName;
        connect();
    }

    public boolean connect() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Date getTimeStamp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
