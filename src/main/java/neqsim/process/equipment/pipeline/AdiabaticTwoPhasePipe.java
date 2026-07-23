package neqsim.process.equipment.pipeline;

import java.util.UUID;
import neqsim.fluidmechanics.flowsystem.FlowSystemInterface;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * AdiabaticTwoPhasePipe class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class AdiabaticTwoPhasePipe extends Pipeline {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double inletPressure = 0;

    boolean setTemperature = false;

    boolean setPressureOut = false;

    protected double temperatureOut = 270;

    protected double pressureOut = 0.0;

    private double pressureOutLimit = 0.0;

    double length = 100.0;

    double flowLimit = 1e20;

    String maxflowunit = "kg/hr";

    double insideDiameter = 0.1;

    double velocity = 1.0;

    double pipeWallRoughness = 1e-5;

    double dH = 0.0;

    String flowPattern = "unknown";

    String pipeSpecification = "AP02";

    /**
     * Constructor for AdiabaticTwoPhasePipe.
     *
     * @param name name of pipe
     */
    public AdiabaticTwoPhasePipe(String name) {
        super(name);
    }

    /**
     * Constructor for AdiabaticTwoPhasePipe.
     *
     * @param name name of pipe
     * @param inStream input stream
     */
    public AdiabaticTwoPhasePipe(String name, StreamInterface inStream) {
        super(name, inStream);
    }

    @Override
    public void setPipeSpecification(double nominalDiameter, String pipeSec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcWallFrictionFactor(double reynoldsNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcPressureOut() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcFlow(double pressureOut) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSuperficialVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowSystemInterface getPipe() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInitialFlowPattern(String flowPattern) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLength(double length) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPipeWallRoughness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPipeWallRoughness(double pipeWallRoughness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureOutLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureOutLimit(double pressureOutLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowLimit(double flowLimit, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
