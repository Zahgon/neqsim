package neqsim.pvtsimulation.regression;

/**
 * Experimental viscosity data point for PVT regression.
 *
 * @author ESOL
 * @version 1.0
 */
public class ViscosityDataPoint {

    private double pressure;

    private double temperature;

    private double viscosity;

    private String phaseName;

    /**
     * Create a viscosity data point.
     *
     * @param pressure pressure in bara
     * @param temperature temperature in K
     * @param viscosity dynamic viscosity in Pa s
     * @param phaseName phase name: gas, oil, liquid, aqueous, or water
     * @throws IllegalArgumentException if phaseName is null or empty
     */
    public ViscosityDataPoint(double pressure, double temperature, double viscosity, String phaseName) {
        if (phaseName == null || phaseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Viscosity phase name must be specified");
        }
        this.pressure = pressure;
        this.temperature = temperature;
        this.viscosity = viscosity;
        this.phaseName = phaseName.trim().toLowerCase();
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPhaseName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getPhaseIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
