package neqsim.process.measurementdevice;

import neqsim.process.equipment.stream.StreamInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Online composition analyzer (gas chromatograph surrogate). Reports the mole fraction of a specified component in a
 * chosen phase of the attached stream.
 *
 * <p>
 * The analyzer is read-only: it does not modify the stream and does not implement {@code applyFieldValue}. The
 * measurement unit is dimensionless ("mole/mole").
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class CompositionAnalyzer extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Phase enumeration for the analyzer pickup point.
     */
    public enum AnalyzerPhase {

        /**
         * Use the overall (total) feed composition.
         */
        OVERALL,
        /**
         * First gas phase (phase index 0 when present).
         */
        GAS,
        /**
         * First liquid phase (typically phase index 1 in a two-phase system).
         */
        LIQUID
    }

    private final String componentName;

    private final AnalyzerPhase analyzerPhase;

    /**
     * Constructor with default name derived from component.
     *
     * @param stream the stream to monitor
     * @param componentName the component to track
     * @param analyzerPhase the phase to sample
     */
    public CompositionAnalyzer(StreamInterface stream, String componentName, AnalyzerPhase analyzerPhase) {
        this("Composition Analyzer " + componentName, stream, componentName, analyzerPhase);
    }

    /**
     * Constructor.
     *
     * @param name device tag
     * @param stream the stream to monitor
     * @param componentName the component to track (must match a component in the stream)
     * @param analyzerPhase the phase to sample
     */
    public CompositionAnalyzer(String name, StreamInterface stream, String componentName, AnalyzerPhase analyzerPhase) {
        super(name, "mole/mole", stream);
        if (componentName == null || componentName.trim().isEmpty()) {
            throw new IllegalArgumentException("componentName must be non-blank");
        }
        if (analyzerPhase == null) {
            throw new IllegalArgumentException("analyzerPhase must be non-null");
        }
        this.componentName = componentName;
        this.analyzerPhase = analyzerPhase;
    }

    public String getComponentName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnalyzerPhase getAnalyzerPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
