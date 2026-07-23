package neqsim.process.measurementdevice;

import neqsim.process.equipment.separator.ThreePhaseSeparator;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * OilLevelTransmitter class for measuring oil level in three-phase separators.
 *
 * <p>
 * This transmitter measures the total liquid level (water + oil) from the bottom of the separator. In a three-phase
 * separator, the oil phase floats on top of the water phase. The oil level represents the interface between the oil and
 * gas phases.
 * </p>
 *
 * <p>
 * To get the oil layer thickness, subtract the water level from the oil level: oilThickness = oilLevel - waterLevel
 * </p>
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class OilLevelTransmitter extends MeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected ThreePhaseSeparator separator = null;

    /**
     * Constructor for OilLevelTransmitter.
     *
     * @param separator a {@link neqsim.process.equipment.separator.ThreePhaseSeparator} object
     */
    public OilLevelTransmitter(ThreePhaseSeparator separator) {
        this("OilLevelTransmitter", separator);
    }

    /**
     * Constructor for OilLevelTransmitter.
     *
     * @param name Name of OilLevelTransmitter
     * @param separator a {@link neqsim.process.equipment.separator.ThreePhaseSeparator} object
     */
    public OilLevelTransmitter(String name, ThreePhaseSeparator separator) {
        super(name, "m");
        this.separator = separator;
        this.setMaximumValue(separator.getMaxLiquidHeight());
        this.setMinimumValue(0.0);
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
