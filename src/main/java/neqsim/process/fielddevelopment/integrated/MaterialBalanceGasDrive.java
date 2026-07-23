package neqsim.process.fielddevelopment.integrated;

/**
 * Volumetric (depletion) gas-reservoir drive based on the p/z material balance.
 *
 * <p>
 * For a dry/wet gas reservoir without water influx the p/z material balance is linear in cumulative production:
 * </p>
 *
 * <p>
 * p/z = (p_i/z_i) (1 - G_p / G)
 * </p>
 *
 * <p>
 * where {@code p_i} and {@code z_i} are the initial pressure and gas deviation factor, {@code G} is the initial gas in
 * place (GIIP, surface Sm3) and {@code G_p} is the cumulative gas produced. A constant average {@code z} is used here
 * for a fast surrogate suitable for screening and integrated network coupling; the pressure therefore declines
 * essentially linearly with recovery.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see ReservoirDrive
 */
public class MaterialBalanceGasDrive implements ReservoirDrive {

    private static final long serialVersionUID = 1000L;

    // bara
    private final double initialPressure;

    // initial gas in place, surface Sm3
    private final double giipSm3;

    // average gas deviation factor
    private final double zFactor;

    // Sm3
    private double cumulativeProduction;

    /**
     * Creates a volumetric gas-drive model.
     *
     * @param initialPressureBara initial reservoir pressure in bara
     * @param giipSm3 initial gas in place in surface Sm3
     * @param averageZ average gas deviation factor (dimensionless, &gt; 0)
     */
    public MaterialBalanceGasDrive(double initialPressureBara, double giipSm3, double averageZ) {
        if (initialPressureBara <= 0.0 || giipSm3 <= 0.0 || averageZ <= 0.0) {
            throw new IllegalArgumentException("pressure, GIIP and z must be positive");
        }
        this.initialPressure = initialPressureBara;
        this.giipSm3 = giipSm3;
        this.zFactor = averageZ;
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
}
