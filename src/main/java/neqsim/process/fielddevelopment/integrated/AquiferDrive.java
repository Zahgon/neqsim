package neqsim.process.fielddevelopment.integrated;

/**
 * Gas-reservoir drive with steady-state aquifer water influx (Fetkovich-style support).
 *
 * <p>
 * Pure volumetric depletion ({@link MaterialBalanceGasDrive}) overestimates pressure decline when an aquifer provides
 * pressure support. This model adds a Fetkovich steady-state influx term: the water influx rate is proportional to the
 * drawdown between the aquifer and the reservoir,
 * </p>
 *
 * <p>
 * q_w = J_aq (p_aq - p_res)
 * </p>
 *
 * <p>
 * and the cumulative influx partially replaces the produced gas voidage, slowing the p/z decline. The aquifer pressure
 * itself is depleted by the cumulative influx relative to its capacity. The model remains a fast linearised surrogate
 * suitable for integrated network coupling.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see ReservoirDrive
 * @see MaterialBalanceGasDrive
 */
public class AquiferDrive implements ReservoirDrive {

    private static final long serialVersionUID = 1000L;

    // bara
    private final double initialPressure;

    // initial gas in place, surface Sm3
    private final double giipSm3;

    // average gas deviation factor
    private final double zFactor;

    // Sm3/day per bar drawdown (gas-equivalent voidage)
    private final double aquiferProductivity;

    // equivalent gas-voidage capacity of the aquifer
    private final double aquiferCapacitySm3;

    // Sm3
    private double cumulativeProduction;

    // Sm3 gas-equivalent voidage replaced
    private double cumulativeInflux;

    // bara
    private double reservoirPressure;

    /**
     * Creates an aquifer-supported gas drive.
     *
     * @param initialPressureBara initial reservoir pressure in bara
     * @param giipSm3 initial gas in place in surface Sm3
     * @param averageZ average gas deviation factor (dimensionless, &gt; 0)
     * @param aquiferProductivity aquifer influx index in Sm3/day of gas-equivalent voidage per bar
     * @param aquiferCapacitySm3 total gas-equivalent voidage the aquifer can supply, in Sm3
     */
    public AquiferDrive(double initialPressureBara, double giipSm3, double averageZ, double aquiferProductivity, double aquiferCapacitySm3) {
        if (initialPressureBara <= 0.0 || giipSm3 <= 0.0 || averageZ <= 0.0) {
            throw new IllegalArgumentException("pressure, GIIP and z must be positive");
        }
        this.initialPressure = initialPressureBara;
        this.giipSm3 = giipSm3;
        this.zFactor = averageZ;
        this.aquiferProductivity = Math.max(0.0, aquiferProductivity);
        this.aquiferCapacitySm3 = Math.max(0.0, aquiferCapacitySm3);
        this.reservoirPressure = initialPressureBara;
    }

    @Override
    public double getReservoirPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void produce(double producedVolumeSm3, double dtDays) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCumulativeProduction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInPlaceVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCumulativeInflux() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
