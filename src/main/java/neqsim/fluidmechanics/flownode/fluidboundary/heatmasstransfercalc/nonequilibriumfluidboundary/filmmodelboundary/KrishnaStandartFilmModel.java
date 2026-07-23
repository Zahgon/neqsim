package neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.twophasenode.twophasepipeflownode.AnnularFlow;
import neqsim.fluidmechanics.geometrydefinitions.pipe.PipeData;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * KrishnaStandartFilmModel class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class KrishnaStandartFilmModel extends neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.NonEquilibriumFluidBoundary implements ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(KrishnaStandartFilmModel.class);

    Matrix phiMatrix;

    Matrix redPhiMatrix;

    Matrix redCorrectionMatrix;

    Matrix betaMatrix;

    /**
     * Constructor for KrishnaStandartFilmModel.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public KrishnaStandartFilmModel(SystemInterface system) {
        super(system);
        binaryMassTransferCoefficient = new double[2][getBulkSystem().getPhases()[0].getNumberOfComponents()][getBulkSystem().getPhases()[0].getNumberOfComponents()];
        binarySchmidtNumber = new double[2][getBulkSystem().getPhases()[0].getNumberOfComponents()][getBulkSystem().getPhases()[0].getNumberOfComponents()];
        uMassTrans = new Matrix(neq, 1);
        Xgij = new Matrix(neq, 4);
        this.setuMassTrans();
        uMassTransold = uMassTrans.copy();
    }

    /**
     * Constructor for KrishnaStandartFilmModel.
     *
     * @param flowNode a {@link neqsim.fluidmechanics.flownode.FlowNodeInterface} object
     */
    public KrishnaStandartFilmModel(FlowNodeInterface flowNode) {
        super(flowNode);
        binaryMassTransferCoefficient = new double[2][getBulkSystem().getPhases()[0].getNumberOfComponents()][getBulkSystem().getPhases()[0].getNumberOfComponents()];
        binarySchmidtNumber = new double[2][getBulkSystem().getPhases()[0].getNumberOfComponents()][getBulkSystem().getPhases()[0].getNumberOfComponents()];
        uMassTrans = new Matrix(neq, 1);
        Xgij = new Matrix(neq, 4);
        this.setuMassTrans();
        uMassTransold = uMassTrans.copy();
        phiMatrix = new Matrix(getBulkSystem().getPhases()[0].getNumberOfComponents() - 1, getBulkSystem().getPhases()[0].getNumberOfComponents() - 1);
        redCorrectionMatrix = new Matrix(getBulkSystem().getPhases()[0].getNumberOfComponents() - 1, 1);
    }

    @Override
    public KrishnaStandartFilmModel clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcBinarySchmidtNumbers(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcBinaryMassTransferCoefficients(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcMassTransferCoefficients(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPhiMatrix(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcRedPhiMatrix(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcRedCorrectionMatrix(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcCorrectionMatrix(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcTotalMassTransferCoefficientMatrix(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initCorrections(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Checks whether a matrix contains any NaN or Infinite values.
     *
     * @param mat the matrix to check
     * @return true if any element is NaN or Infinite
     */
    private boolean hasNaN(Matrix mat) {
        for (int i = 0; i < mat.getRowDimension(); i++) {
            for (int j = 0; j < mat.getColumnDimension(); j++) {
                if (Double.isNaN(mat.get(i, j)) || Double.isInfinite(mat.get(i, j))) {
                    return true;
                }
            }
        }
        return false;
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
    public void solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
