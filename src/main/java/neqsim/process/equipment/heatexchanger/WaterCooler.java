package neqsim.process.equipment.heatexchanger;

import java.util.UUID;
import neqsim.physicalproperties.system.PhysicalPropertyModel;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.util.steam.Iapws_if97;

/**
 * Cooler for water streams using the water property package.
 *
 * @author esol
 */
public class WaterCooler extends Cooler {

    private static final long serialVersionUID = 1000;

    // K
    private double waterInletTemperature = 298.15;

    // K
    private double waterOutletTemperature = 308.15;

    // bara
    private double waterPressure = 1.0;

    // kg/s
    private double coolingWaterFlowRate = 0.0;

    /**
     * Constructor for WaterCooler.
     *
     * @param name a {@link java.lang.String} object
     */
    public WaterCooler(String name) {
        super(name);
    }

    /**
     * Constructor for WaterCooler.
     *
     * @param name a {@link java.lang.String} object
     * @param inStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public WaterCooler(String name, StreamInterface inStream) {
        super(name, inStream);
        setWaterModel();
    }

    public void setWaterInletTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterOutletTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoolingWaterFlowRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void setWaterModel() {
        if (inStream != null) {
            inStream.getThermoSystem().setPhysicalPropertyModel(PhysicalPropertyModel.WATER);
        }
        if (outStream != null) {
            outStream.getThermoSystem().setPhysicalPropertyModel(PhysicalPropertyModel.WATER);
        }
    }

    @Override
    public void setInletStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void calculateCoolingWaterFlowRate() {
        // convert from bara to MPa
        double pinMPa = waterPressure / 10.0;
        double hin = Iapws_if97.h_pt(pinMPa, waterInletTemperature);
        double hout = Iapws_if97.h_pt(pinMPa, waterOutletTemperature);
        // kJ/kg
        double deltaH = hout - hin;
        if (Math.abs(deltaH) < 1e-6) {
            coolingWaterFlowRate = 0.0;
            return;
        }
        coolingWaterFlowRate = -getEnergyInput() / (deltaH * 1000.0);
    }
}
