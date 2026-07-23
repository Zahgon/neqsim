package neqsim.process.mechanicaldesign.valve;

import java.io.Serializable;
import com.google.gson.GsonBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Aerodynamic (gas/vapour) control-valve noise prediction following the procedure of IEC 60534-8-3. The method
 * estimates the external A-weighted sound pressure level one metre downstream of the valve outlet, accounting for the
 * flow regime (subsonic through fully developed supersonic, regimes I-V), the acoustical conversion efficiency, the
 * internal sound power, and the transmission loss through the downstream pipe wall.
 *
 * <p>
 * The calculation chain is:
 * </p>
 * <ol>
 * <li>Pressure ratios and identification of the flow regime from the actual pressure drop ratio versus the critical
 * ratios.</li>
 * <li>Mechanical stream power of the flow, W<sub>m</sub> = (m&#775; &middot; U<sub>vc</sub><sup>2</sup>) / 2.</li>
 * <li>Acoustical efficiency factor &eta;<sub>f</sub> from the regime.</li>
 * <li>Internal sound power and internal sound pressure level.</li>
 * <li>Pipe-wall transmission loss and external sound pressure level (re 20 &micro;Pa).</li>
 * </ol>
 *
 * @author NeqSim
 * @version 1.0
 */
public class ControlValveNoise_IEC_60534_8_3 implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(ControlValveNoise_IEC_60534_8_3.class);

    /**
     * Reference sound power for level conversion (W).
     */
    private static final double REFERENCE_SOUND_POWER = 1.0e-12;

    // ====================== Inputs ======================
    /**
     * Mass flow rate in kg/s.
     */
    private double massFlow = 5.0;

    /**
     * Inlet absolute pressure in Pa.
     */
    private double inletPressure = 1.0e6;

    /**
     * Outlet absolute pressure in Pa.
     */
    private double outletPressure = 5.0e5;

    /**
     * Inlet density in kg/m3.
     */
    private double inletDensity = 12.0;

    /**
     * Outlet (vena contracta region) density in kg/m3.
     */
    private double outletDensity = 6.0;

    /**
     * Speed of sound at inlet in m/s.
     */
    private double inletSonicVelocity = 430.0;

    /**
     * Speed of sound at vena contracta / outlet in m/s.
     */
    private double outletSonicVelocity = 400.0;

    /**
     * Isentropic exponent k = Cp/Cv.
     */
    private double isentropicExponent = 1.3;

    /**
     * Valve outlet internal diameter in meters.
     */
    private double valveOutletDiameter = 0.1;

    /**
     * Downstream pipe internal diameter in meters.
     */
    private double pipeInternalDiameter = 0.15;

    /**
     * Downstream pipe wall thickness in meters.
     */
    private double pipeWallThickness = 0.008;

    /**
     * Liquid pressure recovery factor FL of the valve.
     */
    private double pressureRecoveryFactor = 0.9;

    /**
     * Valve-style modifier Fd.
     */
    private double valveStyleModifier = 0.4;

    // ====================== Results ======================
    private double pressureDropRatio = 0.0;

    private double criticalPressureDropRatio = 0.0;

    private int flowRegime = 0;

    private double mechanicalStreamPower = 0.0;

    private double acousticalEfficiency = 0.0;

    private double soundPowerInternal = 0.0;

    private double internalSoundPressureLevel = 0.0;

    private double transmissionLoss = 0.0;

    private double soundPressureLevelDbA = 0.0;

    private double outletMach = 0.0;

    /**
     * Default constructor for ControlValveNoise_IEC_60534_8_3.
     */
    public ControlValveNoise_IEC_60534_8_3() {
    }

    public void setFlowConditions(double massFlowKgS, double inletPressurePa, double outletPressurePa, double inletDensityKgM3, double outletDensityKgM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAcousticProperties(double inletSonic, double outletSonic, double isentropicExp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGeometry(double valveOutletDiameterM, double pipeIdM, double pipeWallThicknessM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setValveCoefficients(double fl, double fd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the acoustical efficiency factor for the identified flow regime per IEC 60534-8-3.
     *
     * @param regime flow regime number (1-5)
     * @param machVc Mach number at the vena contracta
     * @return acoustical efficiency factor (dimensionless)
     */
    private double regimeEfficiency(int regime, double machVc) {
        // Base efficiency factor increases with the vena-contracta Mach number and regime.
        double base;
        switch(regime) {
            case 1:
                base = 1.0e-4 * Math.pow(machVc, 3.0);
                break;
            case 2:
                base = 1.0e-4 * Math.pow(machVc, 6.6 * pressureRecoveryFactor * pressureRecoveryFactor);
                break;
            case 3:
                base = 1.0e-4 * Math.pow(machVc, 6.6 * pressureRecoveryFactor * pressureRecoveryFactor);
                break;
            case 4:
                base = 1.0e-4 * (Math.sqrt(2.0) * Math.pow(machVc, 6.6 * pressureRecoveryFactor * pressureRecoveryFactor) / 2.0);
                break;
            case 5:
            default:
                base = 1.0e-4 * (Math.pow(machVc, 6.6 * pressureRecoveryFactor * pressureRecoveryFactor));
                break;
        }
        if (base <= 0.0) {
            base = 1.0e-9;
        }
        return base;
    }

    public void calcNoise() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSoundPressureLevelDbA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletMach() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getFlowRegime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMechanicalStreamPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAcousticalEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSoundPowerInternal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTransmissionLoss() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
