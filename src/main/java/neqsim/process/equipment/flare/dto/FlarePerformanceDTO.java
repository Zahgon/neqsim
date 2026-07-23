package neqsim.process.equipment.flare.dto;

import java.io.Serializable;
import java.util.Collections;
import java.util.Map;

/**
 * DTO encapsulating emission, radiation, dispersion and capacity responses for a flare.
 */
public class FlarePerformanceDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String label;

    private final double heatDutyW;

    private final double massRateKgS;

    private final double molarRateMoleS;

    private final double co2EmissionKgS;

    private final double heatFluxAt30mWm2;

    private final double distanceTo4kWm2;

    private final FlareDispersionSurrogateDTO dispersion;

    private final Map<String, Double> emissions;

    private final FlareCapacityDTO capacity;

    public FlarePerformanceDTO(String label, double heatDutyW, double massRateKgS, double molarRateMoleS, double co2EmissionKgS, double heatFluxAt30mWm2, double distanceTo4kWm2, FlareDispersionSurrogateDTO dispersion, Map<String, Double> emissions, FlareCapacityDTO capacity) {
        this.label = label;
        this.heatDutyW = heatDutyW;
        this.massRateKgS = massRateKgS;
        this.molarRateMoleS = molarRateMoleS;
        this.co2EmissionKgS = co2EmissionKgS;
        this.heatFluxAt30mWm2 = heatFluxAt30mWm2;
        this.distanceTo4kWm2 = distanceTo4kWm2;
        this.dispersion = dispersion;
        this.emissions = emissions == null ? Collections.emptyMap() : Collections.unmodifiableMap(emissions);
        this.capacity = capacity;
    }

    public String getLabel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatDutyW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatDutyMW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMassRateKgS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMolarRateMoleS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCo2EmissionKgS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCo2EmissionTonPerDay() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatFluxAt30mWm2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDistanceTo4kWm2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlareDispersionSurrogateDTO getDispersion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getEmissions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlareCapacityDTO getCapacity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isOverloaded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
