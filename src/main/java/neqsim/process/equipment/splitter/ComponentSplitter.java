package neqsim.process.equipment.splitter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.util.monitor.ComponentSplitterResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Splitter class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentSplitter extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentSplitter.class);

    SystemInterface thermoSystem;

    StreamInterface inletStream;

    StreamInterface[] splitStream;

    protected int splitNumber = 1;

    double[] splitFactor = new double[1];

    /**
     * Constructor for Splitter.
     *
     * @param name name of splitter
     */
    public ComponentSplitter(String name) {
        super(name);
    }

    /**
     * Constructor for Splitter.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public ComponentSplitter(String name, StreamInterface inletStream) {
        this(name);
        this.setInletStream(inletStream);
    }

    public StreamInterface getInletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSplitFactors(double[] factors) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getSplitFactors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getSplitStream(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getSplitNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getInletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson(ReportConfig cfg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
