package neqsim.process.equipment.blackoil;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import neqsim.blackoil.BlackOilFlashResult;
import neqsim.blackoil.SystemBlackOil;
import neqsim.process.equipment.ProcessEquipmentBaseClass;

/**
 * Equilibrium Black-Oil separator at given (P_out, T_out).
 *
 * <p>
 * Extends {@link ProcessEquipmentBaseClass} so it can be added to a {@link neqsim.process.processmodel.ProcessSystem}
 * and participate in sequential flowsheet execution alongside compositional equipment.
 * </p>
 *
 * <p>
 * Inlet and outlet fluids are represented as {@link SystemBlackOil} objects (not
 * {@link neqsim.thermo.system.SystemInterface}). Access them via {@link #getBlackOilInlet()}, {@link #getOilOut()},
 * {@link #getGasOut()}, {@link #getWaterOut()}.
 * </p>
 *
 * @author esol
 * @version 2.0
 */
public class BlackOilSeparator extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001L;

    private SystemBlackOil inlet;

    private double outletPressure;

    private double outletTemperature;

    private SystemBlackOil oilOut;

    private SystemBlackOil gasOut;

    private SystemBlackOil waterOut;

    private BlackOilFlashResult lastResult;

    /**
     * Constructs a BlackOilSeparator.
     *
     * @param name equipment name used in the process system
     * @param inlet the inlet Black-Oil fluid
     * @param outletPressure separator outlet pressure in bar(a)
     * @param outletTemperature separator outlet temperature in Kelvin
     */
    public BlackOilSeparator(String name, SystemBlackOil inlet, double outletPressure, double outletTemperature) {
        super(name);
        this.inlet = inlet;
        this.outletPressure = outletPressure;
        this.outletTemperature = outletTemperature;
    }

    public void setInlet(SystemBlackOil inlet) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemBlackOil getBlackOilInlet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemBlackOil getOilOut() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemBlackOil getGasOut() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemBlackOil getWaterOut() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BlackOilFlashResult getLastFlashResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutletPressure(double outletPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutletTemperature(double outletTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runSeparation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, String> getResultsMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
