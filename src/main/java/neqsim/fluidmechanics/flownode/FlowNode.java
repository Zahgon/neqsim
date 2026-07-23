package neqsim.fluidmechanics.flownode;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.text.DecimalFormat;
import java.text.FieldPosition;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundaryInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.InterphaseTransportCoefficientBaseClass;
import neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.InterphaseTransportCoefficientInterface;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.util.DoubleCloneable;

/**
 * Abstract FlowNode class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public abstract class FlowNode implements FlowNodeInterface, ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(FlowNode.class);

    protected double distanceToCenterOfNode = 0;

    protected double lengthOfNode = 0;

    protected double veticalPositionOfNode = 0;

    protected double[] hydraulicDiameter;

    protected double[] reynoldsNumber;

    protected int[] flowDirection;

    protected double[] interphaseContactLength;

    protected double[] wallContactLength;

    protected double[] phaseFraction;

    public double[] molarFlowRate;

    public double[] massFlowRate;

    public double[] volumetricFlowRate;

    protected ThermodynamicOperations operations;

    protected String flowNodeType = null;

    protected FluidBoundaryInterface fluidBoundary = null;

    public SystemInterface bulkSystem;

    protected double inclination = 0;

    public DoubleCloneable[] velocityIn;

    public DoubleCloneable[] velocityOut;

    public double[] superficialVelocity;

    public double interphaseContactArea = 0;

    public double[] velocity;

    public GeometryDefinitionInterface pipe;

    protected InterphaseTransportCoefficientInterface interphaseTransportCoefficient;

    protected double[] wallFrictionFactor;

    protected double[] interphaseFrictionFactor;

    protected Double[] specifiedFrictionFactor = null;

    protected ThermodynamicOperations phaseOps;

    /**
     * Constructor for FlowNode.
     */
    public FlowNode() {
        this.bulkSystem = null;
        this.pipe = null;
        this.fluidBoundary = null;
        this.interphaseTransportCoefficient = null;
    }

    /**
     * Constructor for FlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public FlowNode(SystemInterface system) {
        this.interphaseTransportCoefficient = new InterphaseTransportCoefficientBaseClass(this);
        this.velocityIn = new DoubleCloneable[2];
        this.velocityOut = new DoubleCloneable[2];
        this.velocity = new double[2];
        this.flowDirection = new int[2];
        this.wallFrictionFactor = new double[2];
        this.specifiedFrictionFactor = new Double[2];
        this.superficialVelocity = new double[2];
        phaseFraction = new double[2];
        hydraulicDiameter = new double[2];
        reynoldsNumber = new double[2];
        interphaseContactLength = new double[2];
        wallContactLength = new double[2];
        molarFlowRate = new double[2];
        massFlowRate = new double[2];
        volumetricFlowRate = new double[2];
        interphaseFrictionFactor = new double[2];
        velocity[0] = 0.0;
        this.bulkSystem = system.clone();
        if (this.bulkSystem.isChemicalSystem()) {
            this.bulkSystem.chemicalReactionInit();
        }
        operations = new ThermodynamicOperations(this.bulkSystem);
        // bulkSystem.getChemicalReactionOperations().setSystem(bulkSystem);
        for (int i = 0; i < 2; i++) {
            this.velocityOut[i] = new DoubleCloneable();
            this.velocityIn[i] = new DoubleCloneable();
            this.flowDirection[i] = 1;
        }
    }

    /**
     * Constructor for FlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public FlowNode(SystemInterface system, GeometryDefinitionInterface pipe) {
        this(system);
        this.pipe = pipe.clone();
    }

    /**
     * Constructor for FlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     * @param lengthOfNode a double
     * @param distanceToCenterOfNode a double
     */
    public FlowNode(SystemInterface system, GeometryDefinitionInterface pipe, double lengthOfNode, double distanceToCenterOfNode) {
        this(system, pipe);
        this.lengthOfNode = lengthOfNode;
        this.distanceToCenterOfNode = distanceToCenterOfNode;
    }

    @Override
    public void setFrictionFactorType(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setGeometryDefinitionInterface(GeometryDefinitionInterface pipe) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDistanceToCenterOfNode(double distanceToCenterOfNode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public InterphaseTransportCoefficientInterface getInterphaseTransportCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDistanceToCenterOfNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVerticalPositionOfNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVerticalPositionOfNode(double veticalPositionOfNode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSuperficialVelocity(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getFlowNodeType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLengthOfNode(double lengthOfNode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLengthOfNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowNode clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initBulkSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getBulkSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public DoubleCloneable getVelocityOut(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public DoubleCloneable getVelocityIn(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVelocity(int phase, double vel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVelocityIn(int phase, double vel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVelocityIn(int phase, DoubleCloneable vel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVelocityOut(int phase, double vel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVelocityOut(int phase, DoubleCloneable vel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVelocity(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setWallFrictionFactor(int phase, double frictionFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWallFrictionFactor(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterPhaseFrictionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getReynoldsNumber(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHydraulicDiameter(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getInterphaseSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FluidBoundaryInterface getFluidBoundary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public GeometryDefinitionInterface getGeometry() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInterphaseSystem(SystemInterface interphaseSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInterphaseModelType(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setBulkSystem(SystemInterface bulkSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowNodeInterface getNextNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumetricFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcFluxes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFluxes(double[] dn) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcSherwoodNumber(double schmidtNumber, int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcNusseltNumber(double prandtlNumber, int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPrandtlNumber(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSchmidtNumber(int phase, int component1, int component2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEffectiveSchmidtNumber(int phase, int component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcStantonNumber(double schmidtNumber, int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getArea(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void updateMolarFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPhaseFraction(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterphaseContactArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPhaseFraction(int phase, double frac) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWallContactLength(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterphaseContactLength(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassFlowRate(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void increaseMolarRate(double moles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcTotalHeatTransferCoefficient(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEnhancementType(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void display(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void update() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public neqsim.thermodynamicoperations.ThermodynamicOperations getOperations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOperations(neqsim.thermodynamicoperations.ThermodynamicOperations operations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolarMassTransferRate(int componentNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getFlowDirection(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFlowDirection(int flowDirection, int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[][] createTable(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void write(String name, String filename, boolean newfile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
