package neqsim.process.equipment.subsea;

import java.util.UUID;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.pipeline.AdiabaticTwoPhasePipe;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * SimpleFlowLine class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class SimpleFlowLine extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double height = 100.0;

    public double length = 520.0;

    double outletTemperature = 313.15;

    AdiabaticTwoPhasePipe pipeline;

    /**
     * Constructor for SimpleFlowLine.
     *
     * @param name Name of SimpleFlowLine object
     * @param inStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public SimpleFlowLine(String name, StreamInterface inStream) {
        super(name);
        setInletStream(inStream);
        pipeline = new AdiabaticTwoPhasePipe("pipeline", inStream);
    }

    public AdiabaticTwoPhasePipe getPipeline() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeight(double height) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
