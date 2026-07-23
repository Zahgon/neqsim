package neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc;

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
import Jama.Matrix;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.reactivefilmmodel.enhancementfactor.EnhancementFactor;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Abstract FluidBoundary class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public abstract class FluidBoundary implements FluidBoundaryInterface, java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(FluidBoundary.class);

    protected FlowNodeInterface flowNode;

    protected SystemInterface bulkSystem;

    protected SystemInterface interphaseSystem;

    protected ThermodynamicOperations interphaseOps;

    protected ThermodynamicOperations bulkSystemOps;

    public double[] interphaseHeatFlux = new double[2];

    public boolean massTransferCalc = true;

    public boolean heatTransferCalc = false;

    public boolean[] thermodynamicCorrections;

    public boolean[] finiteFluxCorrection;

    // protected double[] dn;
    protected boolean numeric = false;

    protected Matrix jFlux;

    protected Matrix nFlux;

    protected EnhancementFactor enhancementFactor;

    // protected double[][][] massTransferCoefficient;
    protected double totalFlux = 0;

    protected Matrix[] nonIdealCorrections;

    protected Matrix[] fluxTypeCorrectionMatrix;

    protected Matrix[] rateCorrectionMatrix;

    protected Matrix[] fluxTypeCorrectionMatrixV;

    protected Matrix[] totalMassTransferCoefficientMatrix;

    protected Matrix[] massTransferCoefficientMatrix;

    protected double[][][] binarySchmidtNumber;

    public double[][][] binaryMassTransferCoefficient;

    public double[] heatTransferCoefficient;

    public double[] heatTransferCorrection;

    protected double[] prandtlNumber;

    protected int solverType = 0;

    /**
     * Constructor for FluidBoundary.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public FluidBoundary(SystemInterface system) {
        this.bulkSystem = system;
        bulkSystemOps = new ThermodynamicOperations(bulkSystem);
        nonIdealCorrections = new Matrix[2];
        fluxTypeCorrectionMatrix = new Matrix[2];
        fluxTypeCorrectionMatrixV = new Matrix[2];
        rateCorrectionMatrix = new Matrix[2];
        totalMassTransferCoefficientMatrix = new Matrix[2];
        massTransferCoefficientMatrix = new Matrix[2];
        jFlux = new Matrix(system.getPhases()[0].getNumberOfComponents() - 1, 1);
        nFlux = new Matrix(system.getPhases()[0].getNumberOfComponents(), 1);
        nFlux.set(0, 0, 0.0);
        if (system.getPhases()[0].getNumberOfComponents() > 1) {
            nFlux.set(1, 0, 0.0);
        }
        // nFlux.set(1, 0, 0.0);
        heatTransferCoefficient = new double[2];
        heatTransferCorrection = new double[2];
        thermodynamicCorrections = new boolean[2];
        finiteFluxCorrection = new boolean[2];
        prandtlNumber = new double[2];
        initInterphaseSystem();
        // interphaseSystem.display();
        // interphaseOps.chemicalEquilibrium();
    }

    public void initInterphaseSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for FluidBoundary.
     *
     * @param flowNode a {@link neqsim.fluidmechanics.flownode.FlowNodeInterface} object
     */
    public FluidBoundary(FlowNodeInterface flowNode) {
        this(flowNode.getBulkSystem());
        this.flowNode = flowNode;
    }

    @Override
    public FluidBoundary clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolverType(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initMassTransferCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initHeatTransferCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getBulkSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBulkSystem(SystemInterface bulkSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getInterphaseSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInterphaseSystem(SystemInterface interphaseSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ThermodynamicOperations getInterphaseOpertions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ThermodynamicOperations getBulkSystemOpertions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcFluxTypeCorrectionMatrix(int phaseNum, int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcNonIdealCorrections(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterphaseMolarFlux(int component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterphaseHeatFlux(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void massTransSolve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void heatTransSolve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Matrix[] getMassTransferCoefficientMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getBinaryMassTransferCoefficient(int phaseNum, int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEffectiveMassTransferCoefficient(int phaseNum, int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public EnhancementFactor getEnhancementFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEnhancementType(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isHeatTransferCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setHeatTransferCalc(boolean heatTransferCalc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMassTransferCalc(boolean massTransferCalc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean useThermodynamicCorrections(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void useThermodynamicCorrections(boolean thermodynamicCorrections) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void useThermodynamicCorrections(boolean thermodynamicCorrections, int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean useFiniteFluxCorrection(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void useFiniteFluxCorrection(boolean finiteFluxCorrection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void useFiniteFluxCorrection(boolean finiteFluxCorrection, int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[][] createTable(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void display(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void write(String name, String filename, boolean newfile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
