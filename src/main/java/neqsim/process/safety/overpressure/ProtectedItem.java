package neqsim.process.safety.overpressure;

import java.io.Serializable;

/**
 * A pressure-containing item protected by an overpressure protection device, with the pressure and temperature design
 * data required for TR3001 / API STD 521 relief evaluation.
 *
 * <p>
 * The maximum allowable working pressure (MAWP) is the basis for the accumulated-pressure acceptance limits (ASME VIII
 * Div 1 / TR3001 section 2). The pressure relief device set pressure defaults to the MAWP but may be set lower.
 * Built-up back pressure is used by downstream sizing.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class ProtectedItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;

    private double maximumAllowableWorkingPressureBara;

    private double reliefSetPressureBara;

    private double designTemperatureC = Double.NaN;

    private double backPressureBara = 1.01325;

    /**
     * Creates a protected item with a given name and MAWP. The relief device set pressure defaults to the MAWP.
     *
     * @param name the item name (vessel/equipment tag); not null
     * @param maximumAllowableWorkingPressureBara the MAWP in bara; must be positive
     */
    public ProtectedItem(String name, double maximumAllowableWorkingPressureBara) {
        this.name = name;
        this.maximumAllowableWorkingPressureBara = maximumAllowableWorkingPressureBara;
        this.reliefSetPressureBara = maximumAllowableWorkingPressureBara;
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaximumAllowableWorkingPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProtectedItem setMaximumAllowableWorkingPressureBara(double maximumAllowableWorkingPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReliefSetPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProtectedItem setReliefSetPressureBara(double reliefSetPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProtectedItem setDesignTemperatureC(double designTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBackPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProtectedItem setBackPressureBara(double backPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
