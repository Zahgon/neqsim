package neqsim.process.equipment.valve;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.valve.SafetyValveMechanicalDesign;

/**
 * SafetyValve class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class SafetyValve extends ThrottlingValve {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double pressureSpec = 10.0;

    private double fullOpenPressure = 10.0;

    // Pressure at which PSV reseats (closes)
    private double blowdownPressure = 0.0;

    // Track if valve has opened (for hysteresis)
    private boolean isValveOpen = false;

    private final List<RelievingScenario> relievingScenarios = new ArrayList<>();

    private String activeScenarioName;

    /**
     * Constructor for SafetyValve.
     *
     * @param name name of valve
     */
    public SafetyValve(String name) {
        super(name);
    }

    /**
     * Constructor for SafetyValve.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.Stream} object
     */
    public SafetyValve(String name, StreamInterface inletStream) {
        super(name, inletStream);
        valveMechanicalDesign = new SafetyValveMechanicalDesign(this);
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SafetyValve addScenario(RelievingScenario scenario) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRelievingScenarios(List<RelievingScenario> scenarios) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearRelievingScenarios() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<RelievingScenario> getRelievingScenarios() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setActiveScenario(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Optional<String> getActiveScenarioName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Optional<RelievingScenario> getActiveScenario() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void ensureDefaultScenario() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureSpec(double pressureSpec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFullOpenPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFullOpenPressure(double fullOpenPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBlowdownPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBlowdownPressure(double blowdownPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBlowdown(double blowdownPercent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, java.util.UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Supported fluid service categories used for selecting the sizing strategy.
     */
    public enum FluidService {

        GAS, LIQUID, MULTIPHASE, FIRE
    }

    /**
     * Available sizing standards for the relieving calculations.
     */
    public enum SizingStandard {

        API_520, ISO_4126
    }

    /**
     * Immutable description of a relieving scenario.
     */
    public static final class RelievingScenario implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String name;

        private final FluidService fluidService;

        private final StreamInterface relievingStream;

        private final Double setPressure;

        private final double overpressureFraction;

        private final double backPressure;

        private final SizingStandard sizingStandard;

        private final Double dischargeCoefficient;

        private final Double backPressureCorrection;

        private final Double installationCorrection;

        private RelievingScenario(Builder builder) {
            this.name = builder.name;
            this.fluidService = builder.fluidService;
            this.relievingStream = builder.relievingStream;
            this.setPressure = builder.setPressure;
            this.overpressureFraction = builder.overpressureFraction;
            this.backPressure = builder.backPressure;
            this.sizingStandard = builder.sizingStandard;
            this.dischargeCoefficient = builder.dischargeCoefficient;
            this.backPressureCorrection = builder.backPressureCorrection;
            this.installationCorrection = builder.installationCorrection;
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FluidService getFluidService() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public StreamInterface getRelievingStream() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Optional<Double> getSetPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOverpressureFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBackPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SizingStandard getSizingStandard() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Optional<Double> getDischargeCoefficient() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Optional<Double> getBackPressureCorrection() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Optional<Double> getInstallationCorrection() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Builder for {@link RelievingScenario}.
         */
        public static final class Builder {

            private final String name;

            private FluidService fluidService = FluidService.GAS;

            private StreamInterface relievingStream;

            private Double setPressure;

            private double overpressureFraction = 0.1;

            private double backPressure = 0.0;

            private SizingStandard sizingStandard = SizingStandard.API_520;

            private Double dischargeCoefficient;

            private Double backPressureCorrection;

            private Double installationCorrection;

            public Builder(String name) {
                this.name = name;
            }

            public Builder fluidService(FluidService fluidService) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder relievingStream(StreamInterface relievingStream) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder setPressure(double setPressure) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder overpressureFraction(double overpressureFraction) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder backPressure(double backPressure) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder sizingStandard(SizingStandard sizingStandard) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder dischargeCoefficient(double dischargeCoefficient) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder backPressureCorrection(double backPressureCorrection) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder installationCorrection(double installationCorrection) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public RelievingScenario build() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        }
    }
}
