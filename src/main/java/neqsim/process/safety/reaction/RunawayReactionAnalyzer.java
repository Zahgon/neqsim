package neqsim.process.safety.reaction;

import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * Screening analyzer for runaway (exothermic) reaction excursions.
 *
 * <p>
 * Implements the standard adiabatic thermal-hazard screening relations used in reaction-hazard assessment (Stoessel,
 * <i>Thermal Safety of Chemical Processes</i>; CCPS <i>Guidelines for Chemical Reactivity Evaluation</i>; DIERS):
 *
 * <ul>
 * <li><b>Adiabatic temperature rise</b>: {@code dT_ad = Q / (m · Cp)} where {@code Q = |ΔH_rxn| · n_limiting} is the
 * total heat released by complete conversion of the limiting reactant.</li>
 * <li><b>Maximum temperature of the synthesis reaction</b> (worst-case, adiabatic): {@code MTSR = T0 + dT_ad}.</li>
 * <li><b>Margin</b> to a supplied maximum-allowable temperature (decomposition onset or material limit):
 * {@code margin = MAT - MTSR}.</li>
 * <li><b>Adiabatic time-to-maximum-rate</b> (Townsend &amp; Tou): {@code TMR_ad = Cp · R · T0² / (q0 · Ea)} where
 * {@code q0} is the specific heat-release rate at {@code T0} and {@code Ea} the apparent activation energy.</li>
 * </ul>
 *
 * <p>
 * This is a HAZOP <i>Other than &rarr; runaway reaction</i> screening tool. A {@code RUNAWAY_RISK} or marginal verdict,
 * or a gas-generating ("gassy") system, flags the need for a full reaction-calorimetry study and DIERS two-phase
 * emergency-relief design — it does not size relief by itself.
 *
 * @author ESOL
 * @version 1.0
 */
public class RunawayReactionAnalyzer {

    private static final Logger logger = LogManager.getLogger(RunawayReactionAnalyzer.class);

    /**
     * Universal gas constant [J/(mol·K)].
     */
    private static final double R_GAS = 8.314462618;

    /**
     * Default acceptable margin between the maximum-allowable temperature and MTSR [K].
     */
    private static final double DEFAULT_ACCEPTABLE_MARGIN_K = 50.0;

    /**
     * Adiabatic temperature rise above which an unrated system is treated as a runaway risk [K].
     */
    private static final double HIGH_SEVERITY_DT_K = 200.0;

    /**
     * Adiabatic temperature rise above which an unrated system is treated as marginal [K].
     */
    private static final double MARGINAL_SEVERITY_DT_K = 50.0;

    /**
     * Screening verdict for a runaway-reaction scenario.
     */
    public enum RunawayVerdict {

        /**
         * No maximum-allowable temperature supplied; verdict based on adiabatic severity only.
         */
        NO_RATING,
        /**
         * MTSR is comfortably below the maximum-allowable temperature.
         */
        ACCEPTABLE_MARGIN,
        /**
         * MTSR approaches the maximum-allowable temperature (small margin).
         */
        MARGINAL,
        /**
         * MTSR exceeds the maximum-allowable temperature, or adiabatic severity is high.
         */
        RUNAWAY_RISK
    }

    private double processTemperatureK = Double.NaN;

    private double reactionEnthalpyJPerMol = Double.NaN;

    private double limitingReactantMoles = Double.NaN;

    private double totalMassKg = Double.NaN;

    private double specificHeatJPerKgK = Double.NaN;

    private double maxAllowableTemperatureK = Double.NaN;

    private boolean maxAllowableProvided = false;

    private double activationEnergyJPerMol = Double.NaN;

    private double initialHeatReleaseRateWPerKg = Double.NaN;

    private double acceptableMarginK = DEFAULT_ACCEPTABLE_MARGIN_K;

    private boolean gassySystem = false;

    private SystemInterface fluid = null;

    /**
     * Create a runaway-reaction screening analyzer with no inputs set.
     */
    public RunawayReactionAnalyzer() {
    }

    public RunawayReactionAnalyzer setProcessTemperature(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionAnalyzer setReactionEnthalpy(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionAnalyzer setLimitingReactantMoles(double moles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionAnalyzer setTotalMass(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionAnalyzer setSpecificHeat(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionAnalyzer setMaxAllowableTemperature(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionAnalyzer setActivationEnergy(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionAnalyzer setInitialHeatReleaseRate(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionAnalyzer setAcceptableMargin(double marginK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionAnalyzer setGassySystem(boolean gassy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionAnalyzer setFluid(SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunawayReactionResult analyze() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Validate that the mandatory inputs are present and physically meaningful.
     *
     * @throws IllegalStateException if any mandatory input is missing or invalid
     */
    private void validateInputs() {
        if (Double.isNaN(processTemperatureK) || processTemperatureK <= 0.0) {
            throw new IllegalStateException("Process temperature must be set to a positive value");
        }
        if (Double.isNaN(reactionEnthalpyJPerMol)) {
            throw new IllegalStateException("Reaction enthalpy must be set");
        }
        if (Double.isNaN(limitingReactantMoles) || limitingReactantMoles <= 0.0) {
            throw new IllegalStateException("Limiting-reactant moles must be set to a positive value");
        }
        if (maxAllowableProvided && maxAllowableTemperatureK <= processTemperatureK) {
            throw new IllegalStateException("Maximum-allowable temperature must exceed the process temperature");
        }
    }

    /**
     * Resolve the total reacting mass from the explicit value or the supplied fluid.
     *
     * @param warnings list to which non-fatal warnings are appended
     * @return total reacting mass [kg]
     * @throws IllegalStateException if no mass can be resolved
     */
    private double resolveMass(List<String> warnings) {
        if (!Double.isNaN(totalMassKg) && totalMassKg > 0.0) {
            return totalMassKg;
        }
        if (fluid != null) {
            double m = fluid.getFlowRate("kg/sec");
            if (m > 0.0) {
                warnings.add("Total mass derived from fluid flow rate (kg/sec) treated as a 1-second inventory basis");
                return m;
            }
        }
        throw new IllegalStateException("Total reacting mass must be set explicitly or via a fluid");
    }

    /**
     * Resolve the specific heat from the explicit value or the supplied fluid.
     *
     * @param warnings list to which non-fatal warnings are appended
     * @return specific heat [J/(kg·K)]
     * @throws IllegalStateException if no specific heat can be resolved
     */
    private double resolveSpecificHeat(List<String> warnings) {
        if (!Double.isNaN(specificHeatJPerKgK) && specificHeatJPerKgK > 0.0) {
            return specificHeatJPerKgK;
        }
        if (fluid != null) {
            try {
                SystemInterface state = fluid.clone();
                state.setTemperature(processTemperatureK);
                new neqsim.thermodynamicoperations.ThermodynamicOperations(state).TPflash();
                state.initProperties();
                double cp = state.getCp("J/kgK");
                if (cp > 0.0) {
                    return cp;
                }
            } catch (RuntimeException ex) {
                warnings.add("Could not derive specific heat from fluid: " + ex.getMessage());
            }
        }
        throw new IllegalStateException("Specific heat must be set explicitly or via a fluid");
    }

    /**
     * Classify the screening verdict from the adiabatic severity and the margin to the maximum-allowable temperature.
     *
     * @param dTad adiabatic temperature rise [K]
     * @param margin margin = MAT - MTSR [K], NaN if no MAT supplied
     * @param marginExceeded true if MTSR exceeds the maximum-allowable temperature
     * @return the screening verdict
     */
    private RunawayVerdict classify(double dTad, double margin, boolean marginExceeded) {
        if (!maxAllowableProvided) {
            if (dTad >= HIGH_SEVERITY_DT_K) {
                return RunawayVerdict.RUNAWAY_RISK;
            }
            if (dTad >= MARGINAL_SEVERITY_DT_K) {
                return RunawayVerdict.MARGINAL;
            }
            return RunawayVerdict.NO_RATING;
        }
        if (marginExceeded) {
            return RunawayVerdict.RUNAWAY_RISK;
        }
        if (margin < acceptableMarginK) {
            return RunawayVerdict.MARGINAL;
        }
        return RunawayVerdict.ACCEPTABLE_MARGIN;
    }
}
