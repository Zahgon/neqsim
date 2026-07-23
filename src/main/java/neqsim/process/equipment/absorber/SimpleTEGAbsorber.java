package neqsim.process.equipment.absorber;

import java.awt.Container;
import java.awt.FlowLayout;
import java.text.DecimalFormat;
import java.text.FieldPosition;
import java.util.ArrayList;
import java.util.UUID;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SimpleTEGAbsorber class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SimpleTEGAbsorber extends SimpleAbsorber {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SimpleTEGAbsorber.class);

    protected ArrayList<StreamInterface> streams = new ArrayList<StreamInterface>(0);

    protected double pressure = 0;

    protected int numberOfInputStreams = 0;

    protected StreamInterface mixedStream;

    protected StreamInterface gasInStream;

    protected StreamInterface solventInStream;

    private StreamInterface gasOutStream;

    private StreamInterface solventOutStream;

    protected StreamInterface outStream;

    private double kwater = 1e-4;

    int solventStreamNumber = 0;

    private boolean isSetWaterInDryGas = false;

    private double waterInDryGas = 30e-6;

    /**
     * Constructor for SimpleTEGAbsorber.
     *
     * @param name a {@link java.lang.String} object
     */
    public SimpleTEGAbsorber(String name) {
        super(name);
    }

    @Override
    public void addStream(StreamInterface newStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addGasInStream(StreamInterface newStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSolventInStream(StreamInterface newStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void replaceSolventInStream(StreamInterface newStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void mixStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double guessTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcMixStreamEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getInStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getGasOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getGasInStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getLiquidOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getSolventInStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcEa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcY0() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcNumberOfTheoreticalStages() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcNTU(double y0, double y1, double yb, double ymix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGasLoadFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasOutStream(StreamInterface gasOutStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getSolventOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolventOutStream(StreamInterface solventOutStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runConditionAnalysis(ProcessEquipmentInterface refTEGabsorberloc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterInDryGas(double waterInDryGasInput) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void isSetWaterInDryGas(boolean isSetwaterInDryGas) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFsFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxAllowableFsFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFsFactorWithinDesignLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFsFactorUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumDiameterForFsLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLeanTEGEquilibriumWaterDewPoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasAdequateTEGQualityMargin(double targetDewPointC, double marginC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String validateContactorDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
