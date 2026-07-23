package neqsim.process.safety.overpressure;

import java.util.ArrayList;
import java.util.List;
import neqsim.thermo.system.SystemInterface;

/**
 * Calculates the relief load for a blocked-outlet contingency per TR3001 section 4.7.2 (SR-26460) and API STD 521
 * section 4.4.2.
 *
 * <p>
 * TR3001 SR-26460 states that the safe and simple approach is to design the pressure relief device for the full inflow
 * to the protected item. This calculator therefore sets the required relief rate equal to the maximum credible inflow,
 * evaluated at the relieving conditions to obtain the relieving-fluid properties needed for downstream device sizing.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class BlockedOutletRelief {

    private String name = "Blocked outlet";

    private double inflowRateKgPerS = Double.NaN;

    private double reliefPressureBara = Double.NaN;

    private double reliefTemperatureK = Double.NaN;

    private SystemInterface fluid = null;

    public BlockedOutletRelief setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BlockedOutletRelief setInflowRateKgPerS(double inflowRateKgPerS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BlockedOutletRelief setInflowRateKgPerHr(double inflowRateKgPerHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BlockedOutletRelief setReliefPressureBara(double reliefPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BlockedOutletRelief setReliefTemperatureC(double reliefTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BlockedOutletRelief setFluid(SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefScenario calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
