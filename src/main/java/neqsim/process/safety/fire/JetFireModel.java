package neqsim.process.safety.fire;

import java.io.Serializable;

/**
 * Point-source thermal radiation model for jet fires from horizontal/vertical gas releases.
 *
 * <p>
 * Implements the API 521 §4.6 / Mudan &amp; Croce point-source method:
 * <ul>
 * <li>Total radiative heat = η · m_dot · ΔHc, where η is the radiative fraction</li>
 * <li>Incident heat flux at distance r = (η · m_dot · ΔHc · τ) / (4 π r²)</li>
 * <li>τ is atmospheric transmissivity (Wayne 1991 simplified)</li>
 * </ul>
 *
 * <p>
 * <b>References:</b>
 * <ul>
 * <li>API STD 521, §4.6 Flares — Radiation</li>
 * <li>Chamberlain D. (1987) — Developments in design methods for predicting thermal radiation from flares. Chem. Eng.
 * Res. Des. 65, 299–309</li>
 * <li>CCPS Yellow Book — Thermal radiation models</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class JetFireModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double massFlowKgPerS;

    private final double heatOfCombustionJPerKg;

    private final double radiativeFraction;

    // 0..1
    private double humidityRH = 0.5;

    /**
     * Construct a jet fire radiation model.
     *
     * @param massFlowKgPerS release rate burning at the jet, kg/s
     * @param heatOfCombustionJPerKg lower heating value of fuel, J/kg
     * @param radiativeFraction fraction of combustion heat radiated (0.10 – 0.40 typical; natural gas ≈ 0.20)
     */
    public JetFireModel(double massFlowKgPerS, double heatOfCombustionJPerKg, double radiativeFraction) {
        if (massFlowKgPerS < 0.0 || heatOfCombustionJPerKg <= 0.0) {
            throw new IllegalArgumentException("massFlow >= 0 and heatOfCombustion > 0 required");
        }
        if (radiativeFraction < 0.0 || radiativeFraction > 1.0) {
            throw new IllegalArgumentException("radiativeFraction must be in [0,1]");
        }
        this.massFlowKgPerS = massFlowKgPerS;
        this.heatOfCombustionJPerKg = heatOfCombustionJPerKg;
        this.radiativeFraction = radiativeFraction;
    }

    public JetFireModel setHumidity(double rh) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double totalRadiativePowerW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double transmissivity(double distanceM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double incidentHeatFlux(double distanceM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double distanceToFlux(double targetFluxWperM2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
