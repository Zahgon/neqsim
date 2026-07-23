package neqsim.process.safety.overpressure;

import java.util.ArrayList;
import java.util.List;
import neqsim.process.util.fire.ReliefValveSizing;
import neqsim.thermo.system.SystemInterface;

/**
 * Calculates the vapour relief load from an external pool-fire exposure per TR3001 section 4.7.8 (SR-26504) and API STD
 * 521 section 4.4.13 using the API 521 Table 4 wetted-surface heat-input correlation.
 *
 * <p>
 * The fire heat absorption is obtained from
 * {@link ReliefValveSizing#calculateAPI521FireHeatInput(double, boolean, boolean)} as Q = C1 &times; F &times;
 * A<sub>ws</sub><sup>0.82</sup>, where C1 is 21000 BTU/hr&middot;ft<sup>2</sup> with adequate drainage and 34500
 * BTU/hr&middot;ft<sup>2</sup> without. The relief rate is the vapour generation rate Q / h<sub>vap</sub>, where
 * h<sub>vap</sub> is the latent heat of vaporization at the relieving pressure.
 * </p>
 *
 * <p>
 * The wetted area may be supplied directly or computed from the vessel diameter and wetted (liquid) height for the
 * shell. API 521 limits the credited wetted area to the portion below an elevation of about 7.6 m (25 ft) above the
 * fire source; that elevation cut-off is the responsibility of the caller when supplying geometry.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class FireCaseRelief {

    private String name = "Pool fire";

    private double wettedAreaM2 = Double.NaN;

    private double vesselDiameterM = Double.NaN;

    private double wettedHeightM = Double.NaN;

    private boolean hasDrainage = true;

    private boolean hasFireFighting = true;

    private double latentHeatJPerKg = Double.NaN;

    private double reliefPressureBara = Double.NaN;

    private double reliefTemperatureK = Double.NaN;

    private SystemInterface fluid = null;

    public FireCaseRelief setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireCaseRelief setWettedAreaM2(double wettedAreaM2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireCaseRelief setVesselDiameterM(double vesselDiameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireCaseRelief setWettedHeightM(double wettedHeightM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireCaseRelief setHasDrainage(boolean hasDrainage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireCaseRelief setHasFireFighting(boolean hasFireFighting) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireCaseRelief setLatentHeatJPerKg(double latentHeatJPerKg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireCaseRelief setReliefPressureBara(double reliefPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireCaseRelief setReliefTemperatureC(double reliefTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireCaseRelief setFluid(SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefScenario calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
