package neqsim.process.measurementdevice;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * CricondenbarAnalyser class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class CricondenbarAnalyser extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(CricondenbarAnalyser.class);

    /**
     * Constructor for CricondenbarAnalyser.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public CricondenbarAnalyser(StreamInterface stream) {
        this("CricondenbarAnalyser", stream);
    }

    /**
     * Constructor for CricondenbarAnalyser.
     *
     * @param name Name of CricondenbarAnalyser
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public CricondenbarAnalyser(String name, StreamInterface stream) {
        super(name, "K", stream);
        setConditionAnalysisMaxDeviation(1.0);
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

    public double getMeasuredValue2(String unit, double temp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
