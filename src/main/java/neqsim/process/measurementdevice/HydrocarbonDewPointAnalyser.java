package neqsim.process.measurementdevice;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * WaterDewPointAnalyser class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class HydrocarbonDewPointAnalyser extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(WaterDewPointAnalyser.class);

    private double referencePressure = 50.0;

    private String method = "EOS";

    /**
     * Constructor for WaterDewPointAnalyser.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public HydrocarbonDewPointAnalyser(StreamInterface stream) {
        this("HydrocarbonDewPointAnalyser", stream);
    }

    /**
     * Constructor for WaterDewPointAnalyser.
     *
     * @param name Name of WaterDewPointAnalyser
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public HydrocarbonDewPointAnalyser(String name, StreamInterface stream) {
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

    public double getReferencePressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferencePressure(double referencePressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMethod(String method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
