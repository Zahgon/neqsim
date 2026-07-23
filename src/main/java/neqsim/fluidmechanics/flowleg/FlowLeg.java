/*
 * FlowLeg.java
 *
 * Created on 8. desember 2000, 19:30
 */
package neqsim.fluidmechanics.flowleg;

import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.FlowNodeSelector;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Abstract FlowLeg class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public abstract class FlowLeg implements FlowLegInterface, java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected FlowNodeInterface[] flowNode;

    protected int numberOfNodes = 0;

    protected double startLongitudionalCoordinate, endLongitudionalCoordinate;

    protected double startHeightCoordinate, endHeightCoordinate;

    protected double startOuterTemperature, endOuterTemperature, startOuterHeatTransferCoefficient, endOuterHeatTransferCoefficient, startWallHeatTransferCOefficients, endWallHeatTransferCOefficients;

    protected SystemInterface thermoSystem;

    protected GeometryDefinitionInterface equipmentGeometry;

    protected double heightChangePerNode = 0, longitudionalChangePerNode = 0, temperatureChangePerNode = 0;

    protected FlowNodeSelector nodeSelector = new FlowNodeSelector();

    /**
     * Constructor for FlowLeg.
     */
    public FlowLeg() {
        flowNode = new FlowNodeInterface[this.getNumberOfNodes()];
    }

    @Override
    public void createFlowNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowNodeTypes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFlowPattern(String flowPattern) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setThermoSystem(SystemInterface thermoSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEquipmentGeometry(GeometryDefinitionInterface equipmentGeometry) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfNodes(int numberOfNodes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHeightCoordinates(double startHeightCoordinate, double endHeightCoordinate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOuterHeatTransferCoefficients(double startHeatTransferCoefficient, double endHeatTransferCoefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setWallHeatTransferCoefficients(double startHeatTransferCoefficient, double endHeatTransferCoefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLongitudionalCoordinates(double startLongitudionalCoordinate, double endLongitudionalCoordinate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOuterTemperatures(double startTemperature, double endTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowNodeInterface[] getFlowNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowNodeInterface getNode(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
