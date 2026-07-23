package neqsim.process.equipment.electrolyzer;

/**
 * Simple I-V (polarisation) characteristic for water electrolyzers.
 *
 * <p>
 * Computes the cell voltage from current density as the sum of three terms:
 * </p>
 *
 * <ul>
 * <li><b>Reversible voltage</b> from the Nernst equation, temperature-corrected from 1.229 V at 25&nbsp;&deg;C using
 * d{@code E_rev}/d{@code T} = -0.85 mV/K (Larminie &amp; Dicks, Fuel Cell Systems Explained, 2nd ed., 2003, Ch.
 * 2).</li>
 * <li><b>Activation overpotential</b> from a Tafel form {@code A &middot; ln(j / j0)} with technology-specific Tafel
 * slope {@code A} and exchange current density {@code j0}.</li>
 * <li><b>Ohmic + diffusion losses</b> from an effective area-specific resistance {@code R} multiplied by current
 * density.</li>
 * </ul>
 *
 * <p>
 * For a textbook PEM stack at 80&nbsp;&deg;C and 2&nbsp;A/cm&sup2; this yields about 1.85 V (Carmo et al., Int. J.
 * Hydrogen Energy 38 (2013) 4901-4934). For alkaline at 80&nbsp;&deg;C and 0.4&nbsp;A/cm&sup2; it yields about 1.85 V
 * (Ursua et al., Proc. IEEE 100 (2012) 410-426). The model is deliberately a coarse engineering correlation, not a
 * CFD-resolved electrochemistry model.
 * </p>
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class ElectrolyzerIVCharacteristic implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Reversible voltage at standard state (25 &deg;C, 1 bar).
     */
    private static final double E_REV_25C = 1.229;

    /**
     * dE_rev/dT (V/K), Larminie &amp; Dicks.
     */
    private static final double DE_REV_DT = -0.85e-3;

    private final ElectrolyzerTechnology technology;

    /**
     * Tafel slope (V/decade) used internally as A in V*ln10.
     */
    private double tafelSlope;

    /**
     * Exchange current density (A/cm2).
     */
    private double exchangeCurrentDensity;

    /**
     * Area-specific resistance (ohm*cm2).
     */
    private double areaSpecificResistance;

    /**
     * Create an I-V characteristic with technology-specific defaults.
     *
     * <p>
     * Default coefficients (Tafel slope, exchange current density, area-specific resistance) are picked to reproduce the
     * cell voltage in {@link ElectrolyzerTechnology} at the technology's nominal current density and temperature within
     * ~3%.
     * </p>
     *
     * @param technology electrolyzer technology
     */
    public ElectrolyzerIVCharacteristic(ElectrolyzerTechnology technology) {
        if (technology == null) {
            throw new IllegalArgumentException("technology must not be null");
        }
        this.technology = technology;
        switch(technology) {
            case PEM:
                // Tafel slope 0.060 V/decade, j0 = 1e-3 A/cm2, R = 0.18 ohm*cm2.
                tafelSlope = 0.060;
                exchangeCurrentDensity = 1.0e-3;
                areaSpecificResistance = 0.18;
                break;
            case ALKALINE:
                // Lower j0, higher slope and resistance.
                tafelSlope = 0.090;
                exchangeCurrentDensity = 1.0e-4;
                areaSpecificResistance = 0.50;
                break;
            case SOEC:
                // High temperature reduces both the reversible voltage and the kinetic loss.
                tafelSlope = 0.040;
                exchangeCurrentDensity = 1.0e-2;
                areaSpecificResistance = 0.20;
                break;
            case AEM:
            default:
                tafelSlope = 0.075;
                exchangeCurrentDensity = 5.0e-4;
                areaSpecificResistance = 0.40;
                break;
        }
    }

    public void setTafelSlope(double tafelSlope) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTafelSlope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExchangeCurrentDensity(double exchangeCurrentDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExchangeCurrentDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAreaSpecificResistance(double areaSpecificResistance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAreaSpecificResistance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ElectrolyzerTechnology getTechnology() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReversibleVoltage(double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCellVoltage(double currentDensity, double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
