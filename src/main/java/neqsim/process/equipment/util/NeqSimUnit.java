package neqsim.process.equipment.util;

import java.util.UUID;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.twophasenode.twophasepipeflownode.AnnularFlow;
import neqsim.fluidmechanics.flownode.twophasenode.twophasepipeflownode.DropletFlowNode;
import neqsim.fluidmechanics.flownode.twophasenode.twophasepipeflownode.StratifiedFlowNode;
import neqsim.fluidmechanics.geometrydefinitions.pipe.PipeData;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * NeqSimUnit class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class NeqSimUnit extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    SystemInterface thermoSystem;

    private String equipment = "pipeline";

    String flowPattern = "stratified";

    private double length = 1.0;

    public int numberOfNodes = 100;

    private double ID = 0.5;

    private double outerTemperature = 283.15;

    public double interfacialArea = 0.0;

    /**
     * Constructor for NeqSimUnit.
     *
     * @param inletStream a {@link neqsim.process.equipment.stream.Stream} object
     * @param equipment a {@link java.lang.String} object
     * @param flowPattern a {@link java.lang.String} object
     */
    public NeqSimUnit(StreamInterface inletStream, String equipment, String flowPattern) {
        super("NeqSimUnit");
        this.flowPattern = flowPattern;
        this.setEquipment(equipment);
        setInletStream(inletStream);
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runDroplet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runStratified() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runAnnular() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLength(double length) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getID() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setID(double iD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOuterTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOuterTemperature(double outerTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEquipment(String equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInterfacialArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfNodes(int numberOfNodes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
