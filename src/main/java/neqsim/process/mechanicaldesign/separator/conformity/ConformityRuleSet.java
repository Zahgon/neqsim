package neqsim.process.mechanicaldesign.separator.conformity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.mechanicaldesign.separator.GasScrubberMechanicalDesign;

/**
 * Defines conformity rules for a specific design standard.
 *
 * <p>
 * Each rule set defines what checks to perform based on the standard (TR3500, Shell DEP, API 12J, NORSOK P-002) and
 * what internals are installed. The checks are internals-aware: inlet devices trigger momentum checks, demisting
 * cyclones trigger drainage checks, mesh pads trigger mesh K-value checks, etc.
 * </p>
 *
 * <p>
 * Usage:
 * </p>
 *
 * <pre>
 * ConformityRuleSet rules = ConformityRuleSet.create("TR3500");
 * ConformityReport report = rules.evaluate(scrubberMechDesign);
 * </pre>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public abstract class ConformityRuleSet implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    private final String name;

    /**
     * Constructs a ConformityRuleSet.
     *
     * @param name the standard name
     */
    protected ConformityRuleSet(String name) {
        this.name = name;
    }

    public static ConformityRuleSet create(String standardName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Evaluates all applicable conformity checks against the given mechanical design.
     *
     * <p>
     * The checks run depend on what internals are installed. The method reads operating conditions from the scrubber's
     * current fluid state (after the most recent run).
     * </p>
     *
     * @param design the scrubber mechanical design to check
     * @return a conformity report with all check results
     */
    public abstract ConformityReport evaluate(GasScrubberMechanicalDesign design);

    /**
     * Returns the names of CapacityConstraints that this standard defines.
     *
     * <p>
     * These can be used to enable the corresponding constraints on the Separator via
     * {@code separator.enableConstraints(...)}.
     * </p>
     *
     * @param design the mechanical design (to check which internals are installed)
     * @return list of constraint names to enable
     */
    public abstract List<String> getConstraintNames(GasScrubberMechanicalDesign design);

    // =====================================================================
    // TR3500 Implementation
    // =====================================================================
    /**
     * Equinor TR3500 conformity rules for gas scrubbers.
     *
     * <p>
     * Always checks:
     * </p>
     * <ul>
     * <li>K-factor (Souders-Brown) vs limit (depends on internals type)</li>
     * </ul>
     *
     * <p>
     * If inlet vane or inlet cyclones installed:
     * </p>
     * <ul>
     * <li>Inlet nozzle momentum vs limit</li>
     * </ul>
     *
     * <p>
     * If demisting cyclones installed:
     * </p>
     * <ul>
     * <li>Drainage head available vs required</li>
     * <li>Cyclone pressure drop to drain</li>
     * </ul>
     *
     * <p>
     * If mesh pad installed:
     * </p>
     * <ul>
     * <li>Mesh pad gas velocity (K-value through mesh area)</li>
     * </ul>
     */
    private static class TR3500RuleSet extends ConformityRuleSet {

        private static final long serialVersionUID = 1L;

        /**
         * Maximum K-factor for scrubbers [m/s].
         */
        private static final double K_FACTOR_LIMIT = 0.15;

        /**
         * Maximum inlet nozzle momentum [Pa].
         */
        private static final double INLET_MOMENTUM_LIMIT = 15000.0;

        /**
         * Maximum mesh K-value [m/s].
         */
        private static final double MESH_K_VALUE_LIMIT = 0.27;

        /**
         * Constructs a TR3500RuleSet.
         */
        TR3500RuleSet() {
            super("TR3500");
        }

        @Override
        public ConformityReport evaluate(GasScrubberMechanicalDesign design) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public List<String> getConstraintNames(GasScrubberMechanicalDesign design) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // =====================================================================
    // TR1965 Implementation
    // =====================================================================
    /**
     * Equinor TR1965 gas scrubber conformity rules.
     *
     * <p>
     * The rule set covers gas-load K-factor limits by scrubber internals type, documented outlet liquid entrainment,
     * documented liquid design margin, and geometric distance checks when the project has configured the relevant
     * elevations on {@link GasScrubberMechanicalDesign}.
     * </p>
     */
    private static class TR1965RuleSet extends ConformityRuleSet {

        private static final long serialVersionUID = 1000L;

        /**
         * Maximum K-factor for conventional mesh scrubbers [m/s].
         */
        private static final double MESH_K_LIMIT = 0.11;

        /**
         * Maximum K-factor for mesh plus axial-flow cyclone or vane pack scrubbers [m/s].
         */
        private static final double MESH_WITH_AFC_OR_VANE_K_LIMIT = 0.15;

        /**
         * Maximum K-factor for compact axial-flow cyclone scrubbers [m/s].
         */
        private static final double COMPACT_CYCLONE_K_LIMIT = 0.90;

        /**
         * Maximum liquid entrainment to gas outlet [litre/MSm3].
         */
        private static final double MAX_LIQUID_ENTRAINMENT_LITRE_PER_MSM3 = 20.0;

        /**
         * Minimum gas design margin fraction.
         */
        private static final double MIN_GAS_MARGIN_FRACTION = 0.10;

        /**
         * Minimum liquid design margin fraction.
         */
        private static final double MIN_LIQUID_MARGIN_FRACTION = 0.20;

        /**
         * Minimum HHLL to inlet device distance [m].
         */
        private static final double MIN_HHLL_TO_INLET_M = 0.50;

        /**
         * Minimum inlet device to mesh pad distance [m].
         */
        private static final double MIN_INLET_TO_MESH_M = 0.90;

        /**
         * Surface tension reference below which K-factor derating is applied [mN/m].
         */
        private static final double SURFACE_TENSION_DERATING_REFERENCE_MN_PER_M = 10.0;

        /**
         * Constructs a TR1965RuleSet.
         */
        TR1965RuleSet() {
            super("TR1965");
        }

        @Override
        public ConformityReport evaluate(GasScrubberMechanicalDesign design) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public List<String> getConstraintNames(GasScrubberMechanicalDesign design) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Selects the base TR1965 K-factor limit for the configured internals.
         *
         * @param design scrubber mechanical design
         * @return base K-factor limit in m/s before surface-tension derating
         */
        private double selectKFactorLimit(GasScrubberMechanicalDesign design) {
            if (design.hasDemistingCyclones() && !design.hasMeshPad()) {
                return COMPACT_CYCLONE_K_LIMIT;
            }
            if ((design.hasDemistingCyclones() || design.hasVanePack()) && design.hasMeshPad()) {
                return MESH_WITH_AFC_OR_VANE_K_LIMIT;
            }
            if (design.hasVanePack()) {
                return MESH_WITH_AFC_OR_VANE_K_LIMIT;
            }
            return MESH_K_LIMIT;
        }

        /**
         * Adds TR1965 vessel-internal distance checks to a report.
         *
         * @param design scrubber mechanical design
         * @param report report receiving the conformity results
         */
        private void addDistanceChecks(GasScrubberMechanicalDesign design, ConformityReport report) {
            double laHH = design.getLaHHElevationM();
            double inletElevation = design.getInletDeviceElevationM();
            if (laHH > 0.0 && inletElevation > 0.0) {
                double distance = inletElevation - laHH;
                report.addResult(new ConformityResult("tr1965-hhll-to-inlet-distance", getName(), "layout", distance, MIN_HHLL_TO_INLET_M, "m", ConformityResult.LimitDirection.MINIMUM, "Distance from LA(HH) to inlet device centerline"));
            } else {
                report.addResult(ConformityResult.notApplicable("tr1965-hhll-to-inlet-distance", getName(), "LA(HH) and inlet device elevations are required for this check"));
            }
            double meshElevation = design.getMeshPadElevationM();
            if (inletElevation > 0.0 && meshElevation > 0.0) {
                double distance = meshElevation - inletElevation;
                report.addResult(new ConformityResult("tr1965-inlet-to-mesh-distance", getName(), "layout", distance, MIN_INLET_TO_MESH_M, "m", ConformityResult.LimitDirection.MINIMUM, "Distance from inlet device centerline to mesh pad centerline"));
            } else if (design.hasMeshPad()) {
                report.addResult(ConformityResult.notApplicable("tr1965-inlet-to-mesh-distance", getName(), "Inlet device and mesh pad elevations are required for this check"));
            }
        }

        /**
         * Calculates the gas-load K-factor.
         *
         * @param diameterM vessel internal diameter in m
         * @param gasFlowM3s gas volumetric flow rate in m3/s
         * @param gasDensity gas density in kg/m3
         * @param liquidDensity liquid density in kg/m3
         * @return Souders-Brown K-factor in m/s, or NaN when the inputs are invalid
         */
        private double calculateKFactor(double diameterM, double gasFlowM3s, double gasDensity, double liquidDensity) {
            double vesselArea = Math.PI * Math.pow(diameterM / 2.0, 2.0);
            if (vesselArea <= 0.0 || gasFlowM3s <= 0.0 || gasDensity <= 0.0 || liquidDensity <= gasDensity) {
                return Double.NaN;
            }
            double gasVelocity = gasFlowM3s / vesselArea;
            return gasVelocity * Math.sqrt(gasDensity / (liquidDensity - gasDensity));
        }

        /**
         * Gets the gas density from a fluid.
         *
         * @param fluid thermodynamic fluid
         * @return gas density in kg/m3, or NaN when unavailable
         */
        private double getGasDensity(neqsim.thermo.system.SystemInterface fluid) {
            try {
                if (fluid.hasPhaseType("gas")) {
                    return fluid.getPhase("gas").getPhysicalProperties().getDensity();
                }
                return fluid.getPhase(0).getPhysicalProperties().getDensity();
            } catch (RuntimeException ex) {
                return Double.NaN;
            }
        }

        /**
         * Gets the liquid density used in the K-factor denominator.
         *
         * @param fluid thermodynamic fluid
         * @return liquid density in kg/m3, or 1000 kg/m3 for dry gas screening
         */
        private double getLiquidDensity(neqsim.thermo.system.SystemInterface fluid) {
            try {
                if (fluid.hasPhaseType("oil")) {
                    return fluid.getPhase("oil").getPhysicalProperties().getDensity();
                }
                if (fluid.hasPhaseType("aqueous")) {
                    return fluid.getPhase("aqueous").getPhysicalProperties().getDensity();
                }
            } catch (RuntimeException ex) {
                return 1000.0;
            }
            return 1000.0;
        }

        /**
         * Gets gas volumetric flow from a fluid.
         *
         * @param fluid thermodynamic fluid
         * @return gas volumetric flow rate in m3/s, or zero when unavailable
         */
        private double getGasFlowRateM3s(neqsim.thermo.system.SystemInterface fluid) {
            try {
                if (fluid.hasPhaseType("gas")) {
                    return fluid.getPhase("gas").getFlowRate("m3/sec");
                }
                return fluid.getPhase(0).getFlowRate("m3/sec");
            } catch (RuntimeException ex) {
                return 0.0;
            }
        }

        /**
         * Gets gas-liquid surface tension when a liquid phase exists.
         *
         * @param fluid thermodynamic fluid
         * @return surface tension in mN/m, or NaN when unavailable
         */
        private double getSurfaceTensionMNPerM(neqsim.thermo.system.SystemInterface fluid) {
            if (fluid.getNumberOfPhases() < 2) {
                return Double.NaN;
            }
            try {
                return fluid.getInterphaseProperties().getSurfaceTension(0, 1) * 1000.0;
            } catch (RuntimeException ex) {
                return Double.NaN;
            }
        }

        /**
         * Calculates the screening derating factor for low surface tension fluids.
         *
         * @param surfaceTensionMNPerM gas-liquid surface tension in mN/m
         * @return K-factor multiplier in the range 0.0 to 1.0
         */
        private double getSurfaceTensionDeratingFactor(double surfaceTensionMNPerM) {
            if (!Double.isFinite(surfaceTensionMNPerM) || surfaceTensionMNPerM >= SURFACE_TENSION_DERATING_REFERENCE_MN_PER_M) {
                return 1.0;
            }
            double ratio = Math.max(0.0, surfaceTensionMNPerM) / SURFACE_TENSION_DERATING_REFERENCE_MN_PER_M;
            return Math.pow(ratio, 0.25);
        }
    }
}
