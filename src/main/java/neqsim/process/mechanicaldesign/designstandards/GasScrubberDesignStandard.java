package neqsim.process.mechanicaldesign.designstandards;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.mechanicaldesign.MechanicalDesign;

/**
 * GasScrubberDesignStandard class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class GasScrubberDesignStandard extends DesignStandard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(GasScrubberDesignStandard.class);

    double gasLoadFactor = 0.11;

    double designFactorVolumeFlow = 1.1;

    // unit: mm
    double lengthGasInletToMeshpad = 550.0;

    // unit: mm
    double lengthGasInetToHHLL = 550.0;

    // unit: mm
    double lengthMeshPadToDemistingCyclone = 550.0;

    /**
     * Constructor for GasScrubberDesignStandard.
     *
     * @param name a {@link java.lang.String} object
     * @param equipmentInn a {@link neqsim.process.mechanicaldesign.MechanicalDesign} object
     */
    public GasScrubberDesignStandard(String name, MechanicalDesign equipmentInn) {
        super(name, equipmentInn);
        try (neqsim.util.database.NeqSimProcessDesignDataBase database = new neqsim.util.database.NeqSimProcessDesignDataBase();
            java.sql.ResultSet dataSet = database.getResultSet(("SELECT * FROM technicalrequirements_process WHERE EQUIPMENTTYPE='Gas scrubber' AND Company='" + standardName + "'"))) {
            while (dataSet.next()) {
                String specName = dataSet.getString("SPECIFICATION");
                if (specName.equals("GasLoadFactor")) {
                    gasLoadFactor = Double.parseDouble(dataSet.getString("MAXVALUE"));
                } else if (specName.equals("FlowDesignFactor")) {
                    designFactorVolumeFlow = Double.parseDouble(dataSet.getString("MAXVALUE"));
                } else if (specName.equals("LengthGasInetToHHLL")) {
                    designFactorVolumeFlow = Double.parseDouble(dataSet.getString("MINVALUE"));
                } else if (specName.equals("LengthMeshPadToDemistingCyclone")) {
                    designFactorVolumeFlow = Double.parseDouble(dataSet.getString("MINVALUE"));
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
}
