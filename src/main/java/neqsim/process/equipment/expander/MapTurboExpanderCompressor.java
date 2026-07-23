package neqsim.process.equipment.expander;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.stream.StreamInterface;

/**
 * MapTurboExpanderCompressor class.
 *
 * <p>
 * An alternative single-shaft turboexpander-compressor (companding machine) model that couples a real {@link Expander}
 * and a real {@link Compressor} on a common shaft. Unlike {@link TurboExpanderCompressor}, which uses bespoke U/C and
 * Q/N curve-fit correction factors, this model reuses NeqSim's existing compressor performance-map machinery
 * ({@code CompressorChart} or {@code CompressorChartKhader2015}) for the compressor side. The two machines are coupled
 * through a mechanical (shaft/bearing) efficiency and solved so that the shaft power produced by the expander equals
 * the power absorbed by the compressor at a common shaft speed.
 * </p>
 *
 * <p>
 * This is conceptually equivalent to the Atlas Copco Mafi-Trench / River City Engineering EC-OD off-design rating
 * utility for Aspen HYSYS, but built on the open NeqSim chart classes so that the compressor map can account for
 * changing gas composition (via the Mach-number based {@code CompressorChartKhader2015}).
 * </p>
 *
 * <p>
 * Two operating modes are supported:
 * </p>
 * <ul>
 * <li>{@link ShaftMode#SPECIFIED_PRESSURES} &ndash; both the expander outlet pressure and the compressor outlet
 * pressure are specified. The two machines are solved independently and the shaft power balance residual is reported.
 * Useful at the design point.</li>
 * <li>{@link ShaftMode#BALANCED_SPEED} &ndash; rigorous off-design rating. The expander outlet pressure is specified
 * and the compressor uses a performance map. The common shaft speed is solved so that the compressor power equals the
 * shaft power delivered by the expander; the compressor discharge pressure is then an output of the calculation.</li>
 * </ul>
 *
 * @author esol
 * @version $Id: $Id
 */
public class MapTurboExpanderCompressor extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Shaft solution mode for the turboexpander-compressor.
     */
    public enum ShaftMode {

        /**
         * Both outlet pressures specified; power balance residual reported.
         */
        SPECIFIED_PRESSURES,
        /**
         * Expander outlet pressure specified; common shaft speed solved from power balance.
         */
        BALANCED_SPEED
    }

    /**
     * Operating status returned after a {@link ShaftMode#BALANCED_SPEED} solution.
     */
    public enum OperatingStatus {

        /**
         * Interior shaft-speed solution found; expander and compressor power balanced.
         */
        BALANCED,
        /**
         * Expander cannot supply the compressor power even at the minimum map speed. The shaft is pegged at the minimum
         * speed and the compressor operating point has crossed its surge line; in practice the anti-surge / recycle valve
         * must open. This is the low-pressure turndown limit of the machine.
         */
        UNDER_POWER_SURGE,
        /**
         * Expander supplies more power than the compressor can absorb even at the maximum map speed. The shaft is pegged at
         * the maximum speed (over-speed / over-power limit).
         */
        OVER_POWER_MAX_SPEED
    }

    /**
     * Expander side of the machine.
     */
    private Expander expander;

    /**
     * Brake compressor side of the machine.
     */
    private Compressor compressor;

    /**
     * Mechanical (shaft transmission) efficiency, fraction (0-1).
     */
    private double mechanicalEfficiency = 0.98;

    /**
     * Parasitic bearing/seal power loss in Watt.
     */
    private double bearingLossPower = 0.0;

    /**
     * Selected shaft solution mode.
     */
    private ShaftMode shaftMode = ShaftMode.SPECIFIED_PRESSURES;

    /**
     * Lower bound for the shaft speed search in RPM (0 = use compressor chart minimum).
     */
    private double minShaftSpeed = 0.0;

    /**
     * Upper bound for the shaft speed search in RPM (0 = use compressor chart maximum).
     */
    private double maxShaftSpeed = 0.0;

    /**
     * Solved common shaft speed in RPM.
     */
    private double shaftSpeed = 0.0;

    /**
     * Shaft power delivered to the compressor in Watt (after mechanical losses).
     */
    private double availableShaftPower = 0.0;

    /**
     * Compressor absorbed power in Watt.
     */
    private double consumedCompressorPower = 0.0;

    /**
     * Power balance residual (available - consumed) in Watt.
     */
    private double powerBalanceResidual = 0.0;

    /**
     * Flag indicating whether the shaft speed was pegged at a search bound.
     */
    private boolean speedLimited = false;

    /**
     * Operating status after the latest solve.
     */
    private OperatingStatus operatingStatus = OperatingStatus.BALANCED;

    /**
     * Constructor for MapTurboExpanderCompressor.
     *
     * @param name name of the unit operation
     * @param expanderInletStream high-pressure feed to the expander
     * @param compressorInletStream feed to the brake compressor
     */
    public MapTurboExpanderCompressor(String name, StreamInterface expanderInletStream, StreamInterface compressorInletStream) {
        super(name);
        expander = new Expander(name + "_expander", expanderInletStream);
        compressor = new Compressor(name + "_compressor", compressorInletStream);
    }

    public Expander getExpander() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Compressor getCompressor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderOutletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderIsentropicEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorOutletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMechanicalEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMechanicalEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBearingLossPower(double powerWatt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBearingLossPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShaftMode(ShaftMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ShaftMode getShaftMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShaftSpeedBounds(double minSpeed, double maxSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShaftSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAvailableShaftPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConsumedCompressorPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPowerBalanceResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSpeedLimited() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OperatingStatus getOperatingStatus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFeasible() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getExpanderOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getCompressorOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compute the compressor absorbed power at a given shaft speed using the compressor performance map.
     *
     * @param speed shaft speed in RPM
     * @param id calculation identifier
     * @return compressor absorbed power in Watt
     */
    private double compressorPowerAtSpeed(double speed, UUID id) {
        compressor.getCompressorChart().setUseCompressorChart(true);
        compressor.setSolveSpeed(false);
        compressor.setCalcPressureOut(true);
        compressor.setSpeed(speed);
        compressor.run(id);
        return compressor.getPower();
    }

    @Override
    public void run(UUID id) {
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
}
