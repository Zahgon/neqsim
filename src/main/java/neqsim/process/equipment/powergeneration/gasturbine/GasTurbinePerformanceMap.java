package neqsim.process.equipment.powergeneration.gasturbine;

import java.io.Serializable;

/**
 * Part-load and ambient-correction performance map for a gas turbine.
 *
 * <p>
 * The map combines three effects to map ISO rated performance from {@link GasTurbineSpec} to actual site conditions and
 * operating load:
 * </p>
 * <ul>
 * <li><b>Part-load heat rate</b> — polynomial in load fraction (load = actual power / rated power at site conditions).
 * Default coefficients reproduce the classical aeroderivative shape: ~+5 % heat rate at 75 % load, ~+18 % at 50 %, ~+45
 * % at 30 %.</li>
 * <li><b>Ambient temperature correction</b> — linear loss of available power above 15 °C ISO (~0.7 %/°C for
 * aeroderivatives, ~0.5 %/°C for industrial frames) and a small heat-rate penalty.</li>
 * <li><b>Site pressure / altitude correction</b> — power scales linearly with ambient pressure ratio relative to 1.013
 * bara.</li>
 * </ul>
 *
 * <p>
 * All coefficients can be overridden if vendor maps are available.
 * </p>
 *
 * @author neqsim
 * @version $Id: $Id
 */
public class GasTurbinePerformanceMap implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * ISO reference ambient temperature [K].
     */
    public static final double T_ISO_K = 288.15;

    /**
     * ISO reference ambient pressure [bara].
     */
    public static final double P_ISO_BARA = 1.01325;

    // Heat-rate polynomial: HR / HR_iso = a0 + a1*x + a2*x^2 with x = load fraction
    private double heatRatePolyA0;

    private double heatRatePolyA1;

    private double heatRatePolyA2;

    // Ambient correction
    private double powerLossPerKelvin;

    private double heatRateRisePerKelvin;

    // Minimum acceptable load before flame-out / unstable combustion
    private double minLoadFraction = 0.30;

    /**
     * Create a default map suitable for a low-emission aeroderivative turbine.
     */
    public GasTurbinePerformanceMap() {
        // Calibrated so that HR/HRiso(1.0)=1.00, HR/HRiso(0.75)=1.05,
        // HR/HRiso(0.50)=1.18, HR/HRiso(0.30)=1.45
        // Least-squares fit of polynomial a0 + a1*x + a2*x^2.
        this.heatRatePolyA0 = 2.106;
        this.heatRatePolyA1 = -2.587;
        this.heatRatePolyA2 = 1.481;
        this.powerLossPerKelvin = 0.007;
        this.heatRateRisePerKelvin = 0.0008;
    }

    public static GasTurbinePerformanceMap forIndustrial() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static GasTurbinePerformanceMap fromSpec(GasTurbineSpec spec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAvailablePower(double ratedPowerW, double ambientTemperatureK, double ambientPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatRate(double isoHeatRateKJPerKWh, double loadFraction, double ambientTemperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEfficiency(double isoHeatRateKJPerKWh, double loadFraction, double ambientTemperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExhaustFlow(double ratedExhaustFlowKgPerS, double loadFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExhaustTemperature(double ratedExhaustTemperatureK, double loadFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinLoadFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinLoadFraction(double minLoadFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatRatePolynomial(double a0, double a1, double a2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAmbientCorrection(double powerLossPerKelvin, double heatRateRisePerKelvin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
