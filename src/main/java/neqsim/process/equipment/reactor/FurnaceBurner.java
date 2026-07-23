package neqsim.process.equipment.reactor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.util.monitor.FurnaceBurnerResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemInterface;

/**
 * FurnaceBurner mixes a fuel gas stream with combustion air and evaluates combustion using the {@link GibbsReactor}.
 * The unit supports adiabatic and cooled designs, returning the reacted outlet stream together with emission estimates
 * and heat release.
 */
public class FurnaceBurner extends ProcessEquipmentBaseClass {

    private static final long serialVersionUID = 1L;

    private StreamInterface fuelInlet;

    private StreamInterface airInlet;

    private StreamInterface outletStream;

    private GibbsReactor reactor;

    /**
     * Burner design options controlling how the energy balance is handled.
     */
    public enum BurnerDesign {

        /**
         * Fully adiabatic combustion (default).
         */
        ADIABATIC,
        /**
         * Combustion with heat loss to surroundings represented by a cooling factor.
         */
        COOLED
    }

    private BurnerDesign burnerDesign = BurnerDesign.ADIABATIC;

    private double surroundingsTemperatureK = Double.NaN;

    private double coolingFactor = 0.0;

    private double excessAirFraction = 0.0;

    private double airFuelRatioMass = Double.NaN;

    private double flameTemperature = Double.NaN;

    private double heatReleasekW = Double.NaN;

    private final Map<String, Double> emissionRatesKgPerHr = new HashMap<>();

    /**
     * Create a furnace burner with the provided name.
     *
     * @param name unit name
     */
    public FurnaceBurner(String name) {
        super(name);
    }

    public void setFuelInlet(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAirInlet(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBurnerDesign(BurnerDesign design) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoolingFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSurroundingsTemperature(double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExcessAirFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAirFuelRatioMass(double ratio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAirFuelRatioMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getFuelInlet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getAirInlet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOutletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlameTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatReleasekW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getEmissionRatesKgPerHr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson(ReportConfig cfg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
