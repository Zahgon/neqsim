package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.ejml.data.DMatrixRMaj;
import org.ejml.dense.row.CommonOps_DDRM;
import org.ejml.dense.row.NormOps_DDRM;
import org.ejml.dense.row.factory.LinearSolverFactory_DDRM;
import org.ejml.interfaces.linsol.LinearSolverDense;
import org.ejml.simple.SimpleMatrix;
import neqsim.thermo.component.ComponentCPAInterface;
import neqsim.thermo.component.ComponentElectrolyteCPA;
import neqsim.thermo.mixingrule.CPAMixingRuleHandler;
import neqsim.thermo.mixingrule.CPAMixingRulesInterface;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * PhaseElectrolyteCPA class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseElectrolyteCPA extends PhaseModifiedFurstElectrolyteEos implements PhaseCPAInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseElectrolyteCPA.class);

    public CPAMixingRuleHandler cpaSelect = new CPAMixingRuleHandler();

    public CPAMixingRulesInterface cpamix;

    double gcpavv = 0.0;

    double gcpavvv = 0.0;

    double gcpa = 0.0;

    double hcpatot = 1.0;

    double FCPA = 0.0;

    double dFCPAdTdV;

    double dFCPAdTdT = 0.0;

    double dFCPAdT = 0;

    double dFCPAdV = 0;

    double dFCPAdVdV = 0.0;

    double dFCPAdVdVdV = 0.0;

    private double gcpav = 0.0;

    int cpaon = 1;

    int oldTotalNumberOfAccociationSites = 0;

    private int totalNumberOfAccociationSites = 0;

    int[][][] selfAccociationScheme = null;

    int[][][][] crossAccociationScheme = null;

    int[] moleculeNumber = null;

    int[] assSiteNumber = null;

    private double[][] gvector = null;

    private double[][] delta = null;

    private double[][] deltaNog = null;

    private double[][] deltadT = null;

    private double[][] deltadTdT = null;

    private double[][][] Klkni = null;

    private SimpleMatrix KlkTVMatrix = null;

    private SimpleMatrix KlkTTMatrix = null;

    private SimpleMatrix KlkTMatrix = null;

    private SimpleMatrix udotTimesmMatrix = null;

    private SimpleMatrix mVector = null;

    private SimpleMatrix udotMatrix = null;

    private SimpleMatrix uMatrix = null;

    private SimpleMatrix QMatksiksiksi = null;

    private SimpleMatrix KlkVVVMatrix = null;

    private SimpleMatrix KlkVVMatrix = null;

    private SimpleMatrix udotTimesmiMatrix = null;

    private SimpleMatrix ksiMatrix = null;

    private SimpleMatrix KlkMatrix = null;

    private SimpleMatrix hessianMatrix = null;

    private SimpleMatrix hessianInvers = null;

    /**
     * Cached LU factorization of {@code hessianMatrix} for repeated Hessian backsolves.
     */
    private transient LinearSolverDense<DMatrixRMaj> hessianLU = null;

    /**
     * Scratch matrix passed to EJML LU because the solver may decompose its input in place.
     */
    private transient DMatrixRMaj hessianLUinput = null;

    /**
     * Matrix size associated with the cached Hessian LU factorization.
     */
    private transient int hessianLUSize = -1;

    private SimpleMatrix KlkVMatrix = null;

    DMatrixRMaj corr2Matrix = null;

    DMatrixRMaj corr3Matrix = null;

    DMatrixRMaj corr4Matrix = null;

    private double[] lngi;

    /**
     * Constructor for PhaseElectrolyteCPA.
     */
    public PhaseElectrolyteCPA() {
    }

    @Override
    public PhaseElectrolyteCPA clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcDelta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initCPAMatrix(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getF() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FCPA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcXsitedV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Applies the current Hessian inverse to a right-hand side without forming the inverse when a cached LU factorization
     * is available.
     *
     * @param rhs right-hand-side matrix with one row per association site
     * @return solution of {@code hessianMatrix * x = rhs}
     */
    private SimpleMatrix applyHessianInv(SimpleMatrix rhs) {
        if (hessianInvers != null) {
            return hessianInvers.mult(rhs);
        }
        if (hessianLU != null && hessianLUSize == totalNumberOfAccociationSites) {
            DMatrixRMaj rhsMat = rhs.getDDRM();
            DMatrixRMaj out = new DMatrixRMaj(rhsMat.numRows, rhsMat.numCols);
            hessianLU.solve(rhsMat, out);
            return SimpleMatrix.wrap(out);
        }
        throw new IllegalStateException("Hessian factorization has not been initialized");
    }

    public boolean solveX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean solveX2(int maxIter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHcpatot() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHcpatot(double hcpatot) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGcpa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcRootVolFinder(PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume2(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double molarVolumeChangePhase(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGcpav() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGcpav(double gcpav) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public CPAMixingRulesInterface getCpaMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getCrossAssosiationScheme(int comp1, int comp2, int site1, int site2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] croeneckerProduct(double[][] a, double[][] b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getTotalNumberOfAccociationSites() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTotalNumberOfAccociationSites(int totalNumberOfAccociationSites) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
