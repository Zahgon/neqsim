package neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Abstract NonEquilibriumFluidBoundary class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public abstract class NonEquilibriumFluidBoundary extends neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundary {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(NonEquilibriumFluidBoundary.class);

    protected int neq = 0;

    protected Matrix dx;

    protected Matrix Jac;

    protected Matrix fvec;

    protected Matrix uMassTrans;

    protected Matrix uMassTransold;

    protected Matrix Xgij;

    public double[][] molFractionDifference;

    /**
     * Constructor for NonEquilibriumFluidBoundary.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public NonEquilibriumFluidBoundary(SystemInterface system) {
        super(system);
        neq = 3 * bulkSystem.getPhases()[0].getNumberOfComponents();
        Jac = new Matrix(neq, neq);
        fvec = new Matrix(neq, 1);
        massTransferCoefficientMatrix[0] = new Matrix(getBulkSystem().getPhases()[0].getNumberOfComponents() - 1, getBulkSystem().getPhases()[0].getNumberOfComponents() - 1);
        massTransferCoefficientMatrix[1] = new Matrix(getBulkSystem().getPhases()[0].getNumberOfComponents() - 1, getBulkSystem().getPhases()[0].getNumberOfComponents() - 1);
        totalMassTransferCoefficientMatrix[0] = new Matrix(getBulkSystem().getPhases()[0].getNumberOfComponents() - 1, getBulkSystem().getPhases()[0].getNumberOfComponents() - 1);
        totalMassTransferCoefficientMatrix[1] = new Matrix(getBulkSystem().getPhases()[0].getNumberOfComponents() - 1, getBulkSystem().getPhases()[0].getNumberOfComponents() - 1);
        molFractionDifference = new double[2][getBulkSystem().getPhases()[0].getNumberOfComponents() - 1];
        // interphaseSystem = bulkSystem.clone();
        // interphaseOps = new ThermodynamicOperations(interphaseSystem);
        // interphaseOps.TPflash();
        // // interphaseOps.displayResult();
    }

    /**
     * Constructor for NonEquilibriumFluidBoundary.
     *
     * @param flowNode a {@link neqsim.fluidmechanics.flownode.FlowNodeInterface} object
     */
    public NonEquilibriumFluidBoundary(FlowNodeInterface flowNode) {
        super(flowNode);
        neq = 3 * bulkSystem.getPhases()[0].getNumberOfComponents();
        Jac = new Matrix(neq, neq);
        fvec = new Matrix(neq, 1);
        massTransferCoefficientMatrix[0] = new Matrix(getBulkSystem().getPhases()[0].getNumberOfComponents() - 1, getBulkSystem().getPhases()[0].getNumberOfComponents() - 1);
        massTransferCoefficientMatrix[1] = new Matrix(getBulkSystem().getPhases()[0].getNumberOfComponents() - 1, getBulkSystem().getPhases()[0].getNumberOfComponents() - 1);
        totalMassTransferCoefficientMatrix[0] = new Matrix(getBulkSystem().getPhases()[0].getNumberOfComponents() - 1, getBulkSystem().getPhases()[0].getNumberOfComponents() - 1);
        totalMassTransferCoefficientMatrix[1] = new Matrix(getBulkSystem().getPhases()[0].getNumberOfComponents() - 1, getBulkSystem().getPhases()[0].getNumberOfComponents() - 1);
        // interphaseSystem = bulkSystem.clone();
        molFractionDifference = new double[2][getBulkSystem().getPhases()[0].getNumberOfComponents() - 1];
        // interphaseOps = new ThermodynamicOperations(interphaseSystem);
        // interphaseOps.TPflash();
        // // interphaseOps.displayResult();
    }

    @Override
    public NonEquilibriumFluidBoundary clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setfvecMassTrans() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setfvecMassTrans2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJacMassTrans() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJacMassTrans2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setuMassTrans() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void updateMassTrans() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcMolFractionDifference() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcHeatTransferCoefficients(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcHeatTransferCorrection(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initMassTransferCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initHeatTransferCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void heatTransSolve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void massTransSolve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] calcFluxes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
