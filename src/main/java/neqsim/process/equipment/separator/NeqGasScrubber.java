package neqsim.process.equipment.separator;

import java.util.ArrayList;
import java.util.UUID;
import neqsim.process.equipment.separator.sectiontype.SeparatorSection;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.separator.GasScrubberMechanicalDesign;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * NeqGasScrubber class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class NeqGasScrubber extends Separator {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    SystemInterface thermoSystem;

    SystemInterface gasSystem;

    SystemInterface waterSystem;

    SystemInterface liquidSystem;

    SystemInterface thermoSystemCloned;

    StreamInterface inletStream;

    StreamInterface gasOutStream;

    StreamInterface liquidOutStream;

    ArrayList<SeparatorSection> scrubberSection = null;

    /**
     * Constructor for NeqGasScrubber.
     *
     * @param name name of unit operation
     */
    public NeqGasScrubber(String name) {
        super(name);
        this.setOrientation("vertical");
    }

    /**
     * Constructor for NeqGasScrubber.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public NeqGasScrubber(String name, StreamInterface inletStream) {
        super(name, inletStream);
        this.setOrientation("vertical");
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public GasScrubberMechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addScrubberSection(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getLiquidOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getGasOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getGas() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getLiquid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
