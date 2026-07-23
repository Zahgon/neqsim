package neqsim.process.mechanicaldesign.valve;

import java.io.Serializable;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.SafetyValve;
import neqsim.process.equipment.valve.SafetyValve.FluidService;
import neqsim.process.equipment.valve.SafetyValve.RelievingScenario;
import neqsim.process.equipment.valve.SafetyValve.SizingStandard;
import neqsim.thermo.system.SystemInterface;

/**
 * Mechanical design for safety valves based on API 520 gas sizing.
 *
 * @author esol
 */
public class SafetyValveMechanicalDesign extends ValveMechanicalDesign {

    private static final long serialVersionUID = 1L;

    // m^2
    private double orificeArea = 0.0;

    private double controllingOrificeArea = 0.0;

    private String controllingScenarioName;

    private final Map<FluidService, SafetyValveSizingStrategy> strategies;

    private transient Map<String, SafetyValveScenarioResult> scenarioResults = new LinkedHashMap<>();

    /**
     * Constructor for SafetyValveMechanicalDesign.
     *
     * @param equipment a {@link neqsim.process.equipment.ProcessEquipmentInterface} object
     */
    public SafetyValveMechanicalDesign(ProcessEquipmentInterface equipment) {
        super(equipment);
        strategies = new EnumMap<>(FluidService.class);
        strategies.put(FluidService.GAS, new GasSizingStrategy());
        strategies.put(FluidService.LIQUID, new LiquidSizingStrategy());
        strategies.put(FluidService.MULTIPHASE, new MultiphaseSizingStrategy());
        strategies.put(FluidService.FIRE, new FireCaseSizingStrategy());
    }

    public double calcGasOrificeAreaAPI520(double massFlow, double relievingPressure, double relievingTemperature, double z, double molecularWeight, double k, double kd, double kb, double kw) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double calcGasOrificeAreaISO4126(double massFlow, double relievingPressure, double relievingTemperature, double z, double molecularWeight, double k, double kd, double kb, double kw) {
        // ISO 4126 uses the same base expression as API 520 but typically with a lower discharge
        // coefficient.
        return calcGasOrificeAreaAPI520(massFlow, relievingPressure, relievingTemperature, z, molecularWeight, k, kd, kb, kw);
    }

    private double calcLiquidOrificeArea(double massFlow, double relievingPressure, double backPressure, double density, double kd, double kb, double kw) {
        double deltaP = Math.max(relievingPressure - backPressure, 1.0);
        double denominator = kd * kb * kw * Math.sqrt(2.0 * density * deltaP);
        return massFlow / denominator;
    }

    private double calcHemMultiphaseOrificeArea(double massFlow, double relievingPressure, double backPressure, double density, double kd, double kb, double kw) {
        double deltaP = Math.max(relievingPressure - backPressure, 1.0);
        double denominator = kd * kb * kw * Math.sqrt(density * deltaP);
        return massFlow / denominator;
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOrificeArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getControllingOrificeArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getControllingScenarioName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, SafetyValveScenarioResult> getScenarioResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, SafetyValveScenarioReport> getScenarioReports() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private SizingContext buildContext(SafetyValve valve, RelievingScenario scenario) {
        StreamInterface stream = Optional.ofNullable(scenario.getRelievingStream()).orElse(valve.getInletStream());
        if (stream == null) {
            throw new IllegalStateException("Safety valve requires a stream for sizing calculations");
        }
        SystemInterface system = stream.getThermoSystem();
        double massFlow = system.getFlowRate("kg/sec");
        double relievingTemperature = system.getTemperature();
        double z = system.getZ();
        double mw = system.getMolarMass();
        double k = system.getGamma();
        double density = system.getDensity("kg/m3");
        double setPressureBar = scenario.getSetPressure().orElse(valve.getPressureSpec());
        double setPressurePa = setPressureBar * 1.0e5;
        double relievingPressurePa = setPressurePa * (1.0 + scenario.getOverpressureFraction());
        double overpressureMarginPa = relievingPressurePa - setPressurePa;
        double backPressurePa = scenario.getBackPressure() * 1.0e5;
        double kd = scenario.getDischargeCoefficient().orElseGet(() -> defaultDischargeCoefficient(scenario));
        double kb = scenario.getBackPressureCorrection().orElse(1.0);
        double kw = scenario.getInstallationCorrection().orElse(1.0);
        return new SizingContext(scenario, stream, massFlow, relievingTemperature, z, mw, k, density, setPressurePa, relievingPressurePa, overpressureMarginPa, backPressurePa, kd, kb, kw);
    }

    private double defaultDischargeCoefficient(RelievingScenario scenario) {
        if (scenario.getFluidService() == FluidService.GAS || scenario.getFluidService() == FluidService.FIRE) {
            return scenario.getSizingStandard() == SizingStandard.ISO_4126 ? 0.9 : 0.975;
        }
        if (scenario.getFluidService() == FluidService.MULTIPHASE) {
            return 0.85;
        }
        // Liquid service
        return 0.62;
    }

    /**
     * Container holding data shared with the sizing strategies.
     */
    static final class SizingContext {

        final RelievingScenario scenario;

        final StreamInterface stream;

        final double massFlow;

        final double relievingTemperature;

        final double z;

        final double molecularWeight;

        final double k;

        final double density;

        final double setPressurePa;

        final double relievingPressurePa;

        final double overpressureMarginPa;

        final double backPressurePa;

        final double dischargeCoefficient;

        final double backPressureCorrection;

        final double installationCorrection;

        SizingContext(RelievingScenario scenario, StreamInterface stream, double massFlow, double relievingTemperature, double z, double molecularWeight, double k, double density, double setPressurePa, double relievingPressurePa, double overpressureMarginPa, double backPressurePa, double dischargeCoefficient, double backPressureCorrection, double installationCorrection) {
            this.scenario = scenario;
            this.stream = stream;
            this.massFlow = massFlow;
            this.relievingTemperature = relievingTemperature;
            this.z = z;
            this.molecularWeight = molecularWeight;
            this.k = k;
            this.density = density;
            this.setPressurePa = setPressurePa;
            this.relievingPressurePa = relievingPressurePa;
            this.overpressureMarginPa = overpressureMarginPa;
            this.backPressurePa = backPressurePa;
            this.dischargeCoefficient = dischargeCoefficient;
            this.backPressureCorrection = backPressureCorrection;
            this.installationCorrection = installationCorrection;
        }
    }

    private interface SafetyValveSizingStrategy extends Serializable {

        double calculateOrificeArea(SizingContext context);
    }

    private class GasSizingStrategy implements SafetyValveSizingStrategy {

        private static final long serialVersionUID = 1L;

        @Override
        public double calculateOrificeArea(SizingContext context) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private class LiquidSizingStrategy implements SafetyValveSizingStrategy {

        private static final long serialVersionUID = 1L;

        @Override
        public double calculateOrificeArea(SizingContext context) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private class MultiphaseSizingStrategy implements SafetyValveSizingStrategy {

        private static final long serialVersionUID = 1L;

        @Override
        public double calculateOrificeArea(SizingContext context) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private class FireCaseSizingStrategy extends GasSizingStrategy {

        private static final long serialVersionUID = 1L;

        private static final double FIRE_MARGIN_FACTOR = 1.1;

        @Override
        public double calculateOrificeArea(SizingContext context) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Detailed sizing outcome for a single scenario.
     */
    public static final class SafetyValveScenarioResult {

        private final String scenarioName;

        private final FluidService fluidService;

        private final SizingStandard sizingStandard;

        private final double requiredOrificeArea;

        private final double setPressurePa;

        private final double relievingPressurePa;

        private final double overpressureMarginPa;

        private final double backPressurePa;

        private final boolean activeScenario;

        private final boolean controllingScenario;

        SafetyValveScenarioResult(String scenarioName, FluidService fluidService, SizingStandard sizingStandard, double requiredOrificeArea, double setPressurePa, double relievingPressurePa, double overpressureMarginPa, double backPressurePa, boolean activeScenario, boolean controllingScenario) {
            this.scenarioName = scenarioName;
            this.fluidService = fluidService;
            this.sizingStandard = sizingStandard;
            this.requiredOrificeArea = requiredOrificeArea;
            this.setPressurePa = setPressurePa;
            this.relievingPressurePa = relievingPressurePa;
            this.overpressureMarginPa = overpressureMarginPa;
            this.backPressurePa = backPressurePa;
            this.activeScenario = activeScenario;
            this.controllingScenario = controllingScenario;
        }

        SafetyValveScenarioResult markControlling(boolean controlling) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getScenarioName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FluidService getFluidService() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SizingStandard getSizingStandard() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRequiredOrificeArea() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSetPressurePa() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSetPressureBar() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRelievingPressurePa() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRelievingPressureBar() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOverpressureMarginPa() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOverpressureMarginBar() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBackPressurePa() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBackPressureBar() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isActiveScenario() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isControllingScenario() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Lightweight reporting view for consumption by analysis tools.
     */
    public static final class SafetyValveScenarioReport {

        private final String scenarioName;

        private final FluidService fluidService;

        private final SizingStandard sizingStandard;

        private final double requiredOrificeArea;

        private final double setPressureBar;

        private final double relievingPressureBar;

        private final double overpressureMarginBar;

        private final double backPressureBar;

        private final boolean activeScenario;

        private final boolean controllingScenario;

        SafetyValveScenarioReport(SafetyValveScenarioResult result) {
            this.scenarioName = result.getScenarioName();
            this.fluidService = result.getFluidService();
            this.sizingStandard = result.getSizingStandard();
            this.requiredOrificeArea = result.getRequiredOrificeArea();
            this.setPressureBar = result.getSetPressureBar();
            this.relievingPressureBar = result.getRelievingPressureBar();
            this.overpressureMarginBar = result.getOverpressureMarginBar();
            this.backPressureBar = result.getBackPressureBar();
            this.activeScenario = result.isActiveScenario();
            this.controllingScenario = result.isControllingScenario();
        }

        public String getScenarioName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FluidService getFluidService() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SizingStandard getSizingStandard() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRequiredOrificeArea() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSetPressureBar() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRelievingPressureBar() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOverpressureMarginBar() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBackPressureBar() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isActiveScenario() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isControllingScenario() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
