package neqsim.process.processmodel.processmodules;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.absorber.SimpleTEGAbsorber;
import neqsim.process.equipment.heatexchanger.Cooler;
import neqsim.process.equipment.heatexchanger.Heater;
import neqsim.process.equipment.pump.Pump;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.util.StreamSaturatorUtil;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.processmodel.ProcessModuleBaseClass;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * GlycolDehydrationlModule class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class GlycolDehydrationlModule extends ProcessModuleBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(GlycolDehydrationlModule.class);

    protected StreamInterface gasStreamToAbsorber = null;

    protected StreamInterface strippingGas = null;

    protected StreamInterface gasStreamFromAbsorber = null;

    protected StreamInterface gasFromStripper = null;

    protected StreamInterface leanTEGStreamToAbsorber = null;

    protected SimpleTEGAbsorber absorbtionColumn = null;

    // protected DistillationColumn stripperColumn = null;
    protected Separator stripperColumn = null;

    Heater reboiler = null;

    protected Pump HPpump = null;

    protected Separator glycolFlashDrum = null;

    protected Separator waterSeparator = null;

    protected ThrottlingValve valveHP = null;

    protected ThrottlingValve valveMP = null;

    Cooler heatExchanger1 = null;

    Cooler heatExchanger2 = null;

    Cooler heatExchanger3 = null;

    double waterDewPontSpecification = 273.15 - 10.0;

    double numberOfTheoreticalEquilibriumStages = 2;

    private double flashPressure = 5.0;

    double designStandardGasFlowRate = 20.0;

    double maxAbsorberDesignPressure = 70.0;

    double designGasFeedTemperature = 273.15 + 30.0;

    double leanGlycolMolarFraction = 0.95;

    double leanGlycolwtFraction = 0.99;

    double leanGlycolMolarFlowRate = 1.0;

    double maxglycolFlowRate = 1;

    String glycolTypeName = "TEG";

    double reboilerTemperature = 273.15 + 204.0;

    double regenerationPressure = 1.4;

    /**
     * Constructor for GlycolDehydrationlModule.
     *
     * @param name a {@link java.lang.String} object
     */
    public GlycolDehydrationlModule(String name) {
        super(name);
    }

    @Override
    public void addInputStream(String streamName, StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getOutputStream(String streamName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double solveAbsorptionFactor(double Ea) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initializeStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initializeModule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setProperty(String specificationName, double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setProperty(String specificationName, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcGlycolConcentration(double y0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcKglycol() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlashPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlashPressure(double flashPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
