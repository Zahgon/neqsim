package neqsim.process.safety.overpressure;

import java.util.ArrayList;
import java.util.List;
import neqsim.thermo.system.SystemInterface;

/**
 * Calculates the relief load from heat-exchanger tube rupture per TR3001 section 4.8.6.2 (SR-26616) and API STD 521
 * section 4.4.14.
 *
 * <p>
 * TR3001 SR-26616 requires the full-bore rupture of a single tube to be evaluated, which presents two open ends to the
 * low-pressure side (the flow area is therefore twice the tube cross-section). The high-pressure fluid is taken at its
 * maximum operating pressure and the relief inlet pressure must not exceed the lowest MAWP on the low-pressure side.
 * Vaporization/flashing of the high-pressure fluid as it enters the low-pressure side should be accounted for; this
 * screening calculator records that assumption and uses the high-pressure fluid properties for the compressible nozzle
 * flow.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class TubeRuptureRelief {

    private String name = "Tube rupture";

    private double tubeInnerDiameterM = Double.NaN;

    private int numberOfOpenEnds = 2;

    private double highPressureBara = Double.NaN;

    private double highTemperatureK = Double.NaN;

    private double lowPressureBara = Double.NaN;

    private double dischargeCoefficient = 0.85;

    private SystemInterface highPressureFluid = null;

    private double specificHeatRatio = Double.NaN;

    private double molarMassKgPerMol = Double.NaN;

    public TubeRuptureRelief setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubeRuptureRelief setTubeInnerDiameterM(double tubeInnerDiameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubeRuptureRelief setTubeInnerDiameterMm(double tubeInnerDiameterMm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubeRuptureRelief setNumberOfOpenEnds(int numberOfOpenEnds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubeRuptureRelief setHighPressureBara(double highPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubeRuptureRelief setHighTemperatureC(double highTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubeRuptureRelief setLowPressureBara(double lowPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubeRuptureRelief setDischargeCoefficient(double dischargeCoefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubeRuptureRelief setHighPressureFluid(SystemInterface highPressureFluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubeRuptureRelief setSpecificHeatRatio(double specificHeatRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubeRuptureRelief setMolarMassKgPerMol(double molarMassKgPerMol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefScenario calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
