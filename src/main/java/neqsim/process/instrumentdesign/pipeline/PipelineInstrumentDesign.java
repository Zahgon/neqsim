package neqsim.process.instrumentdesign.pipeline;

import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.instrumentdesign.InstrumentDesign;
import neqsim.process.instrumentdesign.InstrumentSpecification;

/**
 * Instrument design for pipelines.
 *
 * <p>
 * Determines the required instrumentation for a pipeline segment. A pipeline typically requires:
 * </p>
 * <ul>
 * <li>Pressure: inlet PT, outlet PT</li>
 * <li>Temperature: inlet TT, outlet TT</li>
 * <li>Flow: inlet FT (custody transfer or operational metering)</li>
 * <li>Pig detection: pig signaller at inlet and outlet</li>
 * <li>Safety: PSHH (overpressure), PSLL (low pressure / leak detection)</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class PipelineInstrumentDesign extends InstrumentDesign {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Whether pig detection instruments are included.
     */
    private boolean includePigDetection = true;

    /**
     * Whether leak detection instrumentation is included.
     */
    private boolean includeLeakDetection = true;

    /**
     * Constructor for PipelineInstrumentDesign.
     *
     * @param processEquipment the pipeline equipment
     */
    public PipelineInstrumentDesign(ProcessEquipmentInterface processEquipment) {
        super(processEquipment);
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludePigDetection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncludePigDetection(boolean includePigDetection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeLeakDetection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncludeLeakDetection(boolean includeLeakDetection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
