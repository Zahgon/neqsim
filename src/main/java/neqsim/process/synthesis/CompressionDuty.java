package neqsim.process.synthesis;

import java.io.Serializable;
import neqsim.process.equipment.stream.StreamInterface;

/**
 * Declarative description of a compression problem handed to
 * {@link FlowsheetSynthesisEngine#proposeAndBuildCompression(CompressionDuty)}.
 *
 * <p>
 * A compression duty specifies a feed stream and a target discharge pressure. The synthesis engine decides on the
 * number of compression stages from the overall pressure ratio (limited per-stage by {@link #getMaxStageRatio()}),
 * inserts inter-stage coolers to control discharge temperature, and returns a fully wired
 * {@link neqsim.process.processmodel.ProcessSystem} with all units named.
 * </p>
 *
 * <p>
 * Defaults follow industry rules of thumb (NORSOK P-100, GPSA Engineering Data Book):
 * </p>
 * <ul>
 * <li>Maximum per-stage pressure ratio: 3.5 (centrifugal compressors, gas service)</li>
 * <li>Inter-stage cooler outlet temperature: 35 °C (typical ambient + 10 °C approach)</li>
 * <li>Polytropic efficiency: 0.78</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public final class CompressionDuty implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final String name;

    private final StreamInterface feed;

    private final double dischargePressureBara;

    private double maxStageRatio = 3.5;

    private double interstageCoolerTemperatureC = 35.0;

    private double polytropicEfficiency = 0.78;

    private boolean afterCooler = true;

    private double finalCoolerTemperatureC = 35.0;

    /**
     * Creates a compression duty.
     *
     * @param name short identifier used in the generated flowsheet
     * @param feed the feed stream; must have been {@code run()} so that flow, T and P are valid
     * @param dischargePressureBara target discharge pressure of the train, in bara; must be strictly greater than the
     * feed pressure
     */
    public CompressionDuty(String name, StreamInterface feed, double dischargePressureBara) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name must not be null or blank");
        }
        if (feed == null) {
            throw new IllegalArgumentException("feed must not be null");
        }
        if (!(dischargePressureBara > 0.0)) {
            throw new IllegalArgumentException("dischargePressureBara must be > 0");
        }
        if (!(dischargePressureBara > feed.getPressure("bara"))) {
            throw new IllegalArgumentException("dischargePressureBara (" + dischargePressureBara + ") must be > feed pressure (" + feed.getPressure("bara") + ")");
        }
        this.name = name;
        this.feed = feed;
        this.dischargePressureBara = dischargePressureBara;
    }

    public CompressionDuty setMaxStageRatio(double ratio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CompressionDuty setInterstageCoolerTemperatureC(double tC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CompressionDuty setPolytropicEfficiency(double eta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CompressionDuty setAfterCooler(boolean enabled, double tC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getFeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDischargePressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxStageRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInterstageCoolerTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPolytropicEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasAfterCooler() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFinalCoolerTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
