package neqsim.process.mechanicaldesign.data;

import java.sql.ResultSet;
import java.util.Locale;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.mechanicaldesign.DesignLimitData;
import neqsim.util.database.NeqSimProcessDesignDataBase;

/**
 * Reads mechanical design limits from the NeqSim process design database.
 */
public class DatabaseMechanicalDesignDataSource implements MechanicalDesignDataSource {

    private static final Logger logger = LogManager.getLogger(DatabaseMechanicalDesignDataSource.class);

    private static final String QUERY_TEMPLATE = "SELECT SPECIFICATION, MAXVALUE, MINVALUE FROM " + "TechnicalRequirements_Process WHERE EQUIPMENTTYPE='%s' AND Company='%s'";

    @Override
    public Optional<DesignLimitData> getDesignLimits(String equipmentTypeName, String companyIdentifier) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double parseDouble(String value) {
        if (value == null) {
            return Double.NaN;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            return Double.NaN;
        }
    }
}
