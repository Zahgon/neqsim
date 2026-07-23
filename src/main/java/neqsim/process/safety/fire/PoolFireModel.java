package neqsim.process.safety.fire;

import java.io.Serializable;

/**
 * Pool-fire thermal radiation model for liquid hydrocarbon fires (API 521 / Mudan).
 *
 * <p>
 * Computes burn rate (mass-burning velocity), pool diameter (steady or growing), flame height (Thomas correlation),
 * surface emissive power (SEP), and view-factor-weighted incident heat flux at a receiver.
 *
 * <p>
 * <b>References:</b>
 * <ul>
 * <li>API STD 521, §4.6 Pool fires</li>
 * <li>Mudan K.S. (1984) — Thermal radiation hazards from hydrocarbon pool fires. Prog. Energy Combust. Sci. 10,
 * 59–80</li>
 * <li>Thomas P.H. (1963) — The size of flames from natural fires. 9th Symp. Combustion</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class PoolFireModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double poolDiameterM;

    private final double burnRateKgPerM2PerS;

    private final double heatOfCombustionJPerKg;

    private final double liquidDensityKgPerM3;

    private final double radiativeFraction;

    private double airDensityKgPerM3 = 1.20;

    /**
     * Construct a pool-fire model.
     *
     * @param poolDiameterM equivalent circular pool diameter in m
     * @param burnRateKgPerM2PerS mass burning rate per unit area, kg/(m²·s) (typical 0.04 LNG, 0.055 gasoline, 0.078
     * crude oil)
     * @param heatOfCombustionJPerKg ΔHc lower heating value of fuel, J/kg
     * @param liquidDensityKgPerM3 liquid density, kg/m³
     * @param radiativeFraction fraction of combustion heat radiated (0.20 – 0.40)
     */
    public PoolFireModel(double poolDiameterM, double burnRateKgPerM2PerS, double heatOfCombustionJPerKg, double liquidDensityKgPerM3, double radiativeFraction) {
        if (poolDiameterM <= 0.0 || burnRateKgPerM2PerS <= 0.0) {
            throw new IllegalArgumentException("Pool diameter and burn rate must be positive");
        }
        this.poolDiameterM = poolDiameterM;
        this.burnRateKgPerM2PerS = burnRateKgPerM2PerS;
        this.heatOfCombustionJPerKg = heatOfCombustionJPerKg;
        this.liquidDensityKgPerM3 = liquidDensityKgPerM3;
        this.radiativeFraction = radiativeFraction;
    }

    public PoolFireModel setAirDensity(double rhoAir) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double totalBurnRateKgPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double flameHeightM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double surfaceEmissivePowerWPerM2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double viewFactorVertical(double distanceM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double incidentHeatFlux(double distanceM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double distanceToFlux(double targetFluxWperM2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
