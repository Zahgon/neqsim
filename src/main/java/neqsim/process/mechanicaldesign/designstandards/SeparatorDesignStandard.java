package neqsim.process.mechanicaldesign.designstandards;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.separator.SeparatorInterface;
import neqsim.process.mechanicaldesign.MechanicalDesign;
import neqsim.process.mechanicaldesign.MechanicalDesignMarginResult;

/**
 * SeparatorDesignStandard class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class SeparatorDesignStandard extends DesignStandard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SeparatorDesignStandard.class);

    public double getFg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFg(double Fg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double gasLoadFactor = 0.11;

    private double Fg = 0.8;

    private double volumetricDesignFactor = 1.0;

    private final MechanicalDesignMarginResult safetyMargins;

    /**
     * Constructor for SeparatorDesignStandard.
     *
     * @param name a {@link java.lang.String} object
     * @param equipmentInn a {@link neqsim.process.mechanicaldesign.MechanicalDesign} object
     */
    public SeparatorDesignStandard(String name, MechanicalDesign equipmentInn) {
        super(name, equipmentInn);
        safetyMargins = computeSafetyMargins();
        try (neqsim.util.database.NeqSimProcessDesignDataBase database = new neqsim.util.database.NeqSimProcessDesignDataBase();
            java.sql.ResultSet dataSet = database.getResultSet(("SELECT * FROM technicalrequirements_process WHERE EQUIPMENTTYPE='Separator' AND Company='" + resolveCompanyIdentifier() + "'"))) {
            while (dataSet.next()) {
                String specName = dataSet.getString("SPECIFICATION");
                if (specName.equals("GasLoadFactor")) {
                    gasLoadFactor = (Double.parseDouble(dataSet.getString("MAXVALUE")) + Double.parseDouble(dataSet.getString("MINVALUE"))) / 2.0;
                }
                if (specName.equals("Fg")) {
                    Fg = (Double.parseDouble(dataSet.getString("MAXVALUE")) + Double.parseDouble(dataSet.getString("MINVALUE"))) / 2.0;
                }
                if (specName.equals("VolumetricDesignFactor")) {
                    volumetricDesignFactor = (Double.parseDouble(dataSet.getString("MAXVALUE")) + Double.parseDouble(dataSet.getString("MINVALUE"))) / 2.0;
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public double getGasLoadFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVolumetricDesignFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVolumetricDesignFactor(double volumetricDesignFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidRetentionTime(String name, MechanicalDesign equipmentInn) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MechanicalDesignMarginResult getSafetyMargins() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private String resolveCompanyIdentifier() {
        String identifier = equipment != null ? equipment.getCompanySpecificDesignStandards() : null;
        if (identifier == null || identifier.isEmpty()) {
            return standardName;
        }
        return identifier;
    }
}
