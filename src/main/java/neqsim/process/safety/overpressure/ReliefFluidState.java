package neqsim.process.safety.overpressure;

import java.util.List;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Package-private immutable snapshot of the relieving-fluid properties evaluated at a given relief pressure and
 * temperature.
 *
 * <p>
 * The snapshot is produced by flashing a clone of a NeqSim fluid at the relieving conditions and reading the
 * specific-heat ratio, molar mass, compressibility, density and phase distribution. It is used by the TR3001
 * relief-load calculators so the same property-evaluation logic is shared and any flash failure degrades gracefully to
 * documented default values.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
final class ReliefFluidState {

    /**
     * Specific-heat ratio Cp/Cv (dimensionless).
     */
    final double specificHeatRatio;

    /**
     * Molar mass in kg/mol.
     */
    final double molarMassKgPerMol;

    /**
     * Compressibility factor Z (dimensionless).
     */
    final double compressibility;

    /**
     * Bulk density in kg/m^3.
     */
    final double densityKgPerM3;

    /**
     * Relieving temperature in K.
     */
    final double temperatureK;

    /**
     * Phase classification of the relieving stream.
     */
    final ReliefPhase phase;

    /**
     * Creates an immutable relieving-fluid property snapshot.
     *
     * @param specificHeatRatio specific-heat ratio Cp/Cv (dimensionless)
     * @param molarMassKgPerMol molar mass in kg/mol
     * @param compressibility compressibility factor Z (dimensionless)
     * @param densityKgPerM3 bulk density in kg/m^3
     * @param temperatureK relieving temperature in K
     * @param phase phase classification of the relieving stream
     */
    private ReliefFluidState(double specificHeatRatio, double molarMassKgPerMol, double compressibility, double densityKgPerM3, double temperatureK, ReliefPhase phase) {
        this.specificHeatRatio = specificHeatRatio;
        this.molarMassKgPerMol = molarMassKgPerMol;
        this.compressibility = compressibility;
        this.densityKgPerM3 = densityKgPerM3;
        this.temperatureK = temperatureK;
        this.phase = phase;
    }

    static ReliefFluidState evaluate(SystemInterface fluid, double pressureBara, double temperatureK, List<String> warnings) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Classifies the phase of a flashed fluid state into vapour, liquid or two-phase.
     *
     * @param state the flashed NeqSim fluid state; not null
     * @return the {@link ReliefPhase} classification
     */
    private static ReliefPhase classifyPhase(SystemInterface state) {
        if (state.getNumberOfPhases() > 1) {
            return ReliefPhase.TWO_PHASE;
        }
        if (state.hasPhaseType("gas")) {
            return ReliefPhase.VAPOUR;
        }
        return ReliefPhase.LIQUID;
    }
}
