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
import neqsim.thermo.component.ComponentSrkCPA;
import neqsim.thermo.mixingrule.CPAMixingRuleHandler;
import neqsim.thermo.mixingrule.CPAMixingRulesInterface;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * PhaseSrkCPA class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseSrkCPA extends PhaseSrkEos implements PhaseCPAInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseSrkCPA.class);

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

    double gcpav = 0.0;

    protected double[] dFdNtemp = { 0, 0 };

    int cpaon = 1;

    int oldTotalNumberOfAccociationSites = 0;

    int totalNumberOfAccociationSites = 0;

    int[][][] selfAccociationScheme = null;

    int[][][][] crossAccociationScheme = null;

    // new int[100];
    int[] activeAccosComp = null;

    private double[] lngi;

    int[] moleculeNumber = null;

    int[] assSiteNumber = null;

    private double[][] gvector = null;

    protected double[][] delta = null;

    protected double[][] deltaNog = null;

    private double[][] deltadT = null;

    private double[][] deltadTdT = null;

    double[][][] Klkni = null;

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
     * Cached LU factorization of {@code hessianMatrix}. Reused by {@link #applyHessianInv} instead of multiplying by an
     * explicit inverse when available. The solver is rebuilt when the number of association sites changes.
     */
    private transient LinearSolverDense<DMatrixRMaj> hessianLU = null;

    /**
     * Reusable scratch copy of {@code hessianMatrix.getMatrix()} passed into the LU solver. EJML factories may decompose
     * in place, so we always feed the solver a copy to keep {@code hessianMatrix} readable by other call sites.
     */
    private transient DMatrixRMaj hessianLUinput = null;

    private transient int hessianLUSize = -1;

    private SimpleMatrix KlkVMatrix = null;

    private DMatrixRMaj corr2Matrix = null;

    private DMatrixRMaj corr3Matrix = null;

    private DMatrixRMaj corr4Matrix = null;

    /**
     * Constructor for PhaseSrkCPA.
     */
    public PhaseSrkCPA() {
        thermoPropertyModelName = "SRK-CPA-EoS";
    }

    @Override
    public PhaseSrkCPA clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initCPAMatrix(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcDelta() {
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

    // @Override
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

    protected double[] calcdFdNtemp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcXsitedV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Apply the inverse of the current Hessian to a right-hand side. If an LU factorization is available (cached by
     * {@link #solveX}), it is used to back-solve; otherwise, the explicit {@code hessianInvers} matrix is used (e.g. when
     * called from legacy code paths).
     *
     * @param rhs right-hand side
     * @return {@code H^{-1} * rhs} as a SimpleMatrix
     */
    private SimpleMatrix applyHessianInv(SimpleMatrix rhs) {
        if (hessianLU != null && hessianLUSize == totalNumberOfAccociationSites) {
            DMatrixRMaj rhsMat = rhs.getDDRM();
            DMatrixRMaj out = new DMatrixRMaj(rhsMat.numRows, rhsMat.numCols);
            hessianLU.solve(rhsMat, out);
            return SimpleMatrix.wrap(out);
        }
        return hessianInvers.mult(rhs);
    }

    public boolean solveX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean solveX2(int maxIter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getdFdNtemp() {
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
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double molarVolumeChangePhase(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume2(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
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

    public void initOld2(double totalNumberOfMoles, int numberOfComponents, int type, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initCPAMatrixOld(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean solveXOld() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean solveX2Old(int maxIter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double molarVolumeOld(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
