package neqsim.fluidmechanics.flowsolver.twophaseflowsolver.stirredcellsolver;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.fluidmechanics.flowsolver.twophaseflowsolver.twophasepipeflowsolver.TwoPhaseFixedStaggeredGridSolver;
import neqsim.fluidmechanics.flowsolver.twophaseflowsolver.twophasepipeflowsolver.TwoPhasePipeFlowSolver;
import neqsim.fluidmechanics.flowsystem.FlowSystemInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * StirredCellSolver class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class StirredCellSolver extends TwoPhasePipeFlowSolver implements neqsim.thermo.ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(StirredCellSolver.class);

    Matrix diffMatrix;

    double[][] dn;

    int iter = 0;

    Matrix[] diff4Matrix;

    double[][][] xNew;

    protected double[][] oldMass;

    protected double[][] oldComp;

    protected double[][] oldDensity;

    protected double[][] oldVelocity;

    protected double[][][] oldComposition;

    protected double[][] oldInternalEnergy;

    protected double[][] oldImpuls;

    protected double[][] oldEnergy;

    /**
     * Constructor for StirredCellSolver.
     */
    public StirredCellSolver() {
    }

    /**
     * Constructor for StirredCellSolver.
     *
     * @param pipe a {@link neqsim.fluidmechanics.flowsystem.FlowSystemInterface} object
     * @param length a double
     * @param nodes a int
     */
    public StirredCellSolver(FlowSystemInterface pipe, double length, int nodes) {
        super(pipe, length, nodes);
    }

    /**
     * Constructor for StirredCellSolver.
     *
     * @param pipe a {@link neqsim.fluidmechanics.flowsystem.FlowSystemInterface} object
     * @param length a double
     * @param nodes a int
     * @param dynamic a boolean
     */
    public StirredCellSolver(FlowSystemInterface pipe, double length, int nodes, boolean dynamic) {
        super(pipe, length, nodes);
        this.dynamic = dynamic;
        oldMass = new double[2][nodes];
        oldComp = new double[2][nodes];
        oldImpuls = new double[2][nodes];
        diff4Matrix = new Matrix[pipe.getNode(0).getBulkSystem().getPhases()[0].getNumberOfComponents()];
        oldEnergy = new double[2][nodes];
        oldVelocity = new double[2][nodes];
        oldDensity = new double[2][nodes];
        oldInternalEnergy = new double[2][nodes];
        oldComposition = new double[2][pipe.getNode(0).getBulkSystem().getPhases()[0].getNumberOfComponents()][nodes];
        numberOfVelocityNodes = nodes;
    }

    @Override
    public TwoPhaseFixedStaggeredGridSolver clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initProfiles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initPressure(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initVelocity(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initTemperature(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initPhaseFraction(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initComposition(int phaseNum, int comp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initFinalResults(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcFluxes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void solveTDMA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
