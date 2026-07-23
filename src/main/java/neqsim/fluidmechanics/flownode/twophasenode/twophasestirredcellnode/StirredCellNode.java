package neqsim.fluidmechanics.flownode.twophasenode.twophasestirredcellnode;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphasetwophase.stirredcell.InterphaseStirredCellFlow;
import neqsim.fluidmechanics.flownode.twophasenode.TwoPhaseFlowNode;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.fluidmechanics.geometrydefinitions.stirredcell.StirredCell;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkCPAstatoil;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * StirredCellNode class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class StirredCellNode extends TwoPhaseFlowNode {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(StirredCellNode.class);

    private double[] stirrerRate = { 1.0, 1.0 };

    private double[] stirrerDiameter = { 1.0, 1.0 };

    private double dt = 1.0;

    /**
     * Constructor for StirredCellNode.
     */
    public StirredCellNode() {
        this.flowNodeType = "stirred cell";
    }

    /**
     * Constructor for StirredCellNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public StirredCellNode(SystemInterface system, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.flowNodeType = "stirred cell";
        this.interphaseTransportCoefficient = new InterphaseStirredCellFlow(this);
        this.fluidBoundary = new neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel(this);
    }

    /**
     * Constructor for StirredCellNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param interphaseSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public StirredCellNode(SystemInterface system, SystemInterface interphaseSystem, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.flowNodeType = "stirred cell";
        this.interphaseTransportCoefficient = new InterphaseStirredCellFlow(this);
        this.fluidBoundary = new neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel(this);
    }

    @Override
    public double calcHydraulicDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcReynoldNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StirredCellNode clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initFlowCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcContactLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcGasLiquidContactArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void update() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowNodeInterface getNextNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStirrerRate(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStirrerSpeed(int i, double stirrerRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStirrerSpeed(double stirrerRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDt() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDt(double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getStirrerDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStirrerDiameter(double stirrerDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStirrerDiameter(double[] stirrerDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
