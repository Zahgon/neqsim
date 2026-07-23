package neqsim.process.measurementdevice;

import neqsim.process.equipment.separator.Separator;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * LevelTransmitter class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class LevelTransmitter extends MeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected Separator separator = null;

    /**
     * Constructor for LevelTransmitter.
     *
     * @param separator a {@link neqsim.process.equipment.separator.Separator} object
     */
    public LevelTransmitter(Separator separator) {
        this("LevelTransmitter", separator);
    }

    /**
     * Constructor for LevelTransmitter.
     *
     * @param name Name of LevelTransmitter
     * @param separator a {@link neqsim.process.equipment.separator.Separator} object
     */
    public LevelTransmitter(String name, Separator separator) {
        super(name, "");
        this.setMaximumValue(1);
        this.setMinimumValue(0);
        this.separator = separator;
    }

    public Separator getSeparator() {
        throw new UnsupportedOperationException("STUB: not implemented");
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
}
