/*
 * Element.java
 *
 * Created on 4. februar 2001, 22:11
 */
package neqsim.thermo.atomelement;

import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;

/**
 * Element class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Element implements ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Element.class);

    private String name;

    private String[] nameArray;

    private double[] coefArray;

    /**
     * Constructor for Element.
     *
     * @param name Name of component.
     */
    public Element(String name) {
        this.name = name;
        ArrayList<String> names = new ArrayList<String>();
        ArrayList<String> stocCoef = new ArrayList<String>();
        try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase();
            java.sql.ResultSet dataSet = database.getResultSet(("SELECT * FROM element WHERE componentname='" + name + "'"))) {
            if (!dataSet.next()) {
                return;
            }
            do {
                names.add(dataSet.getString("atomelement").trim());
                stocCoef.add(dataSet.getString("number"));
            } while (dataSet.next());
            nameArray = new String[names.size()];
            coefArray = new double[nameArray.length];
            for (int i = 0; i < nameArray.length; i++) {
                coefArray[i] = Double.parseDouble(stocCoef.get(i));
                nameArray[i] = names.get(i);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getElementNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNumberOfElements(String elementName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getElementCoefs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ArrayList<String> getAllElementComponentNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
