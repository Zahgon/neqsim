package neqsim.process.safety.overpressure;

import java.util.ArrayList;
import java.util.List;
import neqsim.thermo.system.SystemInterface;

/**
 * Calculates the relief load from check-valve leakage per TR3001 section 4.7.3 (SR-26466) and API STD 521 section
 * 4.4.9.3.
 *
 * <p>
 * TR3001 SR-26466 requires the leakage area to be taken as 1% of the nominal check-valve flow area (with a recommended
 * minimum of 0.1%), with the upstream pressure at the maximum accumulated pressure (MAAP) of the high-pressure source.
 * The leaking gas flow through this small area is computed with the isentropic compressible nozzle relations and
 * selects the choked or sub-critical branch automatically.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class CheckValveLeakRelief {

    private String name = "Check valve leakage";

    private double nominalDiameterM = Double.NaN;

    private double leakAreaFraction = 0.01;

    private double upstreamPressureBara = Double.NaN;

    private double upstreamTemperatureK = Double.NaN;

    private double downstreamPressureBara = Double.NaN;

    private double dischargeCoefficient = 0.85;

    private SystemInterface fluid = null;

    private double specificHeatRatio = Double.NaN;

    private double molarMassKgPerMol = Double.NaN;

    public CheckValveLeakRelief setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CheckValveLeakRelief setNominalDiameterM(double nominalDiameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CheckValveLeakRelief setNominalDiameterInch(double nominalDiameterInch) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CheckValveLeakRelief setLeakAreaFraction(double leakAreaFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CheckValveLeakRelief setUpstreamPressureBara(double upstreamPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CheckValveLeakRelief setUpstreamTemperatureC(double upstreamTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CheckValveLeakRelief setDownstreamPressureBara(double downstreamPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CheckValveLeakRelief setDischargeCoefficient(double dischargeCoefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CheckValveLeakRelief setFluid(SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CheckValveLeakRelief setSpecificHeatRatio(double specificHeatRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CheckValveLeakRelief setMolarMassKgPerMol(double molarMassKgPerMol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefScenario calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
