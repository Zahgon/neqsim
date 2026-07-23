package neqsim.process.controllerdevice;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import neqsim.process.measurementdevice.MeasurementDeviceInterface;
import neqsim.util.NamedBaseClass;

/**
 * General-purpose model predictive controller (MPC) for NeqSim process equipment.
 * <p>
 * The controller supports both single-input operation and multivariable configurations with linear quality constraints.
 * A first-order discrete process model is used internally to predict the future trajectory of the controlled variable
 * across a configurable prediction horizon. The controller minimises a quadratic objective consisting of tracking
 * error, absolute control effort and control movement. The optimal actuation is calculated analytically which keeps the
 * implementation dependency free while still representing a full MPC formulation.
 * <p>
 * In addition to the control formulation the implementation exposes a receding horizon (moving horizon) estimation
 * routine. The estimator reuses the same first-order model to identify the process gain, time constant and bias from
 * historical measurement and actuation data. This allows automatic tuning of the internal model parameters when
 * operating on real process data without requiring external optimisation packages.
 * </p>
 */
public class ModelPredictiveController extends NamedBaseClass implements ControllerDeviceInterface {

    private static final long serialVersionUID = 1000L;

    private static final int MIN_ESTIMATION_SAMPLES = 5;

    private MeasurementDeviceInterface transmitter;

    private double controllerSetPoint = 0.0;

    private String unit = "[?]";

    private boolean reverseActing = false;

    private boolean isActive = true;

    private double response = 0.0;

    private double minResponse = Double.NEGATIVE_INFINITY;

    private double maxResponse = Double.POSITIVE_INFINITY;

    private double minMove = Double.NEGATIVE_INFINITY;

    private double maxMove = Double.POSITIVE_INFINITY;

    private double processGain = 1.0;

    private double timeConstant = 10.0;

    private double processBias = 0.0;

    private int predictionHorizon = 10;

    private double outputWeight = 1.0;

    private double controlWeight = 0.0;

    private double moveWeight = 0.0;

    private double preferredControlValue = 0.0;

    private UUID calcIdentifier;

    private double lastSampledValue = Double.NaN;

    private double lastSampleTime = 1.0;

    private double lastAppliedControl = Double.NaN;

    private final List<String> controlNames = new ArrayList<>();

    private double[] controlVector = new double[0];

    private double[] lastControlVector = new double[0];

    private double[] minControlVector = new double[0];

    private double[] maxControlVector = new double[0];

    private double[] minControlMoveVector = new double[0];

    private double[] maxControlMoveVector = new double[0];

    private double[] preferredControlVector = new double[0];

    private double[] controlWeightsVector = new double[0];

    private double[] moveWeightsVector = new double[0];

    private int primaryControlIndex = 0;

    private final transient List<QualityConstraint> qualityConstraints = new ArrayList<>();

    private Map<String, Double> lastFeedComposition = new LinkedHashMap<>();

    private Map<String, Double> pendingFeedComposition = new LinkedHashMap<>();

    private double lastFeedRate = 0.0;

    private double pendingFeedRate = 0.0;

    private boolean feedInitialised = false;

    private final Map<String, Double> predictedQualityValues = new HashMap<>();

    private boolean movingHorizonEstimationEnabled = false;

    private int movingHorizonWindow = 25;

    private final List<Double> estimationMeasurements = new ArrayList<>();

    private final List<Double> estimationControls = new ArrayList<>();

    private final List<Double> estimationSampleTimes = new ArrayList<>();

    private transient MovingHorizonEstimate lastMovingHorizonEstimate;

    /**
     * Representation of a quality constraint handled by the MPC. Each constraint links a measurement device with linear
     * sensitivities describing how the quality responds to control actions, feed composition shifts and feed rate
     * changes. Inequality limits are enforced softly by the quadratic program to keep the process within specification
     * while still penalising unnecessary control effort.
     */
    public static final class QualityConstraint {

        private final String name;

        private final MeasurementDeviceInterface measurement;

        private final String unit;

        private final double limit;

        private final double margin;

        private final double[] controlSensitivity;

        private final Map<String, Double> compositionSensitivity;

        private final double rateSensitivity;

        private double lastMeasurement = Double.NaN;

        private double predictedValue = Double.NaN;

        private QualityConstraint(Builder builder) {
            this.name = builder.name;
            this.measurement = builder.measurement;
            this.unit = builder.unit != null ? builder.unit : measurement != null ? measurement.getUnit() : "[?]";
            this.limit = builder.limit;
            this.margin = Math.max(0.0, builder.margin);
            this.controlSensitivity = Arrays.copyOf(builder.controlSensitivity, builder.controlSensitivity.length);
            this.compositionSensitivity = Collections.unmodifiableMap(new LinkedHashMap<>(builder.compositionSensitivity));
            this.rateSensitivity = builder.rateSensitivity;
        }

        public static Builder builder(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        double[] getControlSensitivity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        double computeFeedEffect(Map<String, Double> deltaComposition, double deltaRate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        MeasurementDeviceInterface getMeasurement() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        String getUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        double getLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        double getMargin() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        double getLastMeasurement() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void setLastMeasurement(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        double getPredictedValue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void setPredictedValue(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Builder for {@link QualityConstraint} instances.
         */
        public static final class Builder {

            private final String name;

            private MeasurementDeviceInterface measurement;

            private String unit;

            private double limit;

            private double margin;

            private double[] controlSensitivity = new double[0];

            private final Map<String, Double> compositionSensitivity = new LinkedHashMap<>();

            private double rateSensitivity;

            private Builder(String name) {
                if (name == null || name.trim().isEmpty()) {
                    throw new IllegalArgumentException("Constraint name must be provided");
                }
                this.name = name;
            }

            public Builder measurement(MeasurementDeviceInterface device) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder unit(String unit) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder limit(double limit) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder margin(double margin) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder controlSensitivity(double... sensitivity) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder compositionSensitivity(String component, double sensitivity) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder compositionSensitivities(Map<String, Double> sensitivities) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder rateSensitivity(double sensitivity) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public QualityConstraint build() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        }
    }

    /**
     * Result from the moving horizon estimation routine. The estimate captures the identified first-order process
     * parameters together with a mean squared prediction error and the number of samples used.
     */
    public static final class MovingHorizonEstimate {

        private final double processGain;

        private final double timeConstant;

        private final double processBias;

        private final double meanSquaredError;

        private final int sampleCount;

        private MovingHorizonEstimate(double processGain, double timeConstant, double processBias, double meanSquaredError, int sampleCount) {
            this.processGain = processGain;
            this.timeConstant = timeConstant;
            this.processBias = processBias;
            this.meanSquaredError = meanSquaredError;
            this.sampleCount = sampleCount;
        }

        public double getProcessGain() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTimeConstant() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getProcessBias() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMeanSquaredError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getSampleCount() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Configuration options for the MPC auto-tuning routine. The parameters control how aggressive the closed-loop
     * response should be as well as how the quadratic weights are scaled relative to the identified process model.
     */
    public static final class AutoTuneConfiguration {

        private final double closedLoopTimeConstantRatio;

        private final double predictionHorizonMultiple;

        private final double controlWeightFactor;

        private final double moveWeightFactor;

        private final double outputWeight;

        private final int minimumHorizon;

        private final int maximumHorizon;

        private final Double sampleTimeOverride;

        private final boolean applyImmediately;

        private AutoTuneConfiguration(Builder builder) {
            this.closedLoopTimeConstantRatio = builder.closedLoopTimeConstantRatio;
            this.predictionHorizonMultiple = builder.predictionHorizonMultiple;
            this.controlWeightFactor = builder.controlWeightFactor;
            this.moveWeightFactor = builder.moveWeightFactor;
            this.outputWeight = builder.outputWeight;
            this.minimumHorizon = builder.minimumHorizon;
            this.maximumHorizon = builder.maximumHorizon;
            this.sampleTimeOverride = builder.sampleTimeOverride;
            this.applyImmediately = builder.applyImmediately;
        }

        public static Builder builder() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getClosedLoopTimeConstantRatio() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPredictionHorizonMultiple() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getControlWeightFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMoveWeightFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOutputWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getMinimumHorizon() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getMaximumHorizon() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Double getSampleTimeOverride() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isApplyImmediately() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Builder for {@link AutoTuneConfiguration} objects.
         */
        public static final class Builder {

            private double closedLoopTimeConstantRatio = 1.5;

            private double predictionHorizonMultiple = 4.0;

            private double controlWeightFactor = 0.05;

            private double moveWeightFactor = 0.01;

            private double outputWeight = 1.0;

            private int minimumHorizon = 5;

            private int maximumHorizon = 200;

            private Double sampleTimeOverride;

            private boolean applyImmediately = true;

            private Builder() {
            }

            public Builder closedLoopTimeConstantRatio(double ratio) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder predictionHorizonMultiple(double multiple) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder controlWeightFactor(double factor) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder moveWeightFactor(double factor) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder outputWeight(double weight) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder minimumHorizon(int horizon) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder maximumHorizon(int horizon) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder sampleTimeOverride(Double sampleTime) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder applyImmediately(boolean apply) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder defaults() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public AutoTuneConfiguration build() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        }
    }

    /**
     * Result produced by the auto-tuning routine. The result captures the identified model parameters, recommended
     * controller weights and diagnostic information about the estimation data that was used.
     */
    public static final class AutoTuneResult {

        private final double processGain;

        private final double timeConstant;

        private final double processBias;

        private final double outputWeight;

        private final double controlWeight;

        private final double moveWeight;

        private final int predictionHorizon;

        private final double sampleTime;

        private final double closedLoopTimeConstant;

        private final double meanSquaredError;

        private final int sampleCount;

        private final boolean applied;

        private AutoTuneResult(double processGain, double timeConstant, double processBias, double outputWeight, double controlWeight, double moveWeight, int predictionHorizon, double sampleTime, double closedLoopTimeConstant, double meanSquaredError, int sampleCount, boolean applied) {
            this.processGain = processGain;
            this.timeConstant = timeConstant;
            this.processBias = processBias;
            this.outputWeight = outputWeight;
            this.controlWeight = controlWeight;
            this.moveWeight = moveWeight;
            this.predictionHorizon = predictionHorizon;
            this.sampleTime = sampleTime;
            this.closedLoopTimeConstant = closedLoopTimeConstant;
            this.meanSquaredError = meanSquaredError;
            this.sampleCount = sampleCount;
            this.applied = applied;
        }

        public double getProcessGain() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTimeConstant() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getProcessBias() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOutputWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getControlWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMoveWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getPredictionHorizon() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSampleTime() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getClosedLoopTimeConstant() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMeanSquaredError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getSampleCount() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isApplied() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Default constructor assigning a generic name.
     */
    public ModelPredictiveController() {
        this("mpc");
    }

    /**
     * Construct an MPC controller with a specific name.
     *
     * @param name controller name
     */
    public ModelPredictiveController(String name) {
        super(name);
    }

    public final void configureControls(String... names) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void ensureControlLength(int expectedLength) {
        if (controlVector.length != expectedLength) {
            throw new IllegalStateException("Controller configured for " + controlVector.length + " controls but received " + expectedLength);
        }
    }

    private void ensureControlIndex(int index) {
        if (index < 0 || index >= controlVector.length) {
            throw new IllegalArgumentException("Control index out of range: " + index);
        }
    }

    public void setInitialControlValues(double... values) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPrimaryControlIndex(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setControlLimits(int index, double min, double max) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setControlMoveLimits(int index, double minDelta, double maxDelta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setControlMoveLimits(String controlName, double minDelta, double maxDelta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setControlLimits(String controlName, double min, double max) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setControlWeights(double... weights) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMoveWeights(double... weights) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPreferredControlVector(double... references) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @deprecated Use {@link #setPreferredControlVector(double...)} to configure the nominal control point. This method
     * is retained for backwards compatibility with earlier snapshots of the MPC implementation.
     *
     * @param references preferred control levels for the energy terms
     */
    @Deprecated
    public void setEnergyReferenceVector(double... references) {
        setPreferredControlVector(references);
    }

    public List<String> getControlNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getControlValue(String controlName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getControlValue(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getControlVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addQualityConstraint(QualityConstraint constraint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearQualityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean updateQualityMeasurement(String name, double measurement) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void updateQualityMeasurements(Map<String, Double> measurements) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void updateFeedConditions(Map<String, Double> composition, double feedRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPredictedQuality(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void enableMovingHorizonEstimation(int windowSize) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void disableMovingHorizonEstimation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMovingHorizonEstimationEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMovingHorizonEstimationWindow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearMovingHorizonHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MovingHorizonEstimate getLastMovingHorizonEstimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AutoTuneResult autoTune() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AutoTuneResult autoTune(AutoTuneConfiguration configuration) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AutoTuneResult autoTune(List<Double> measurements, List<Double> controls, List<Double> sampleTimes, AutoTuneConfiguration configuration) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private AutoTuneResult autoTuneFromEstimate(MovingHorizonEstimate estimate, AutoTuneConfiguration config) {
        Double override = config.getSampleTimeOverride();
        double sampleTime = override != null ? override : lastSampleTime;
        if (!Double.isFinite(sampleTime) || sampleTime <= 0.0) {
            sampleTime = 1.0;
        }
        double timeConstant = Math.max(estimate.getTimeConstant(), 1.0e-6);
        double gain = estimate.getProcessGain();
        double bias = estimate.getProcessBias();
        double closedLoopTimeConstant = Math.max(sampleTime, config.getClosedLoopTimeConstantRatio() * timeConstant);
        double horizonSeconds = config.getPredictionHorizonMultiple() * timeConstant;
        int horizon = (int) Math.ceil(horizonSeconds / sampleTime);
        horizon = Math.max(config.getMinimumHorizon(), Math.min(config.getMaximumHorizon(), horizon));
        double outputWeight = config.getOutputWeight();
        double gainMagnitude = Math.max(Math.abs(gain), 1.0e-6);
        double controlWeight = config.getControlWeightFactor() * sampleTime / (gainMagnitude * closedLoopTimeConstant);
        double moveWeight = config.getMoveWeightFactor() * sampleTime / closedLoopTimeConstant;
        if (!Double.isFinite(controlWeight) || controlWeight < 0.0) {
            controlWeight = 0.0;
        }
        if (!Double.isFinite(moveWeight) || moveWeight < 0.0) {
            moveWeight = 0.0;
        }
        boolean applied = false;
        if (config.isApplyImmediately()) {
            double tunedGain = reverseActing ? Math.abs(gain) : gain;
            setProcessModel(tunedGain, timeConstant);
            setProcessBias(bias);
            setPredictionHorizon(horizon);
            setWeights(outputWeight, controlWeight, moveWeight);
            applied = true;
        }
        return new AutoTuneResult(gain, timeConstant, bias, outputWeight, controlWeight, moveWeight, horizon, sampleTime, closedLoopTimeConstant, estimate.getMeanSquaredError(), estimate.getSampleCount(), applied);
    }

    public void setProcessModel(double gain, double timeConstant) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProcessModel(double gain, double timeConstant, double deadTimeSeconds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProcessBias(double bias) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWeights(double outputWeight, double controlWeight, double moveWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPreferredControlValue(double reference) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMoveLimits(double minDelta, double maxDelta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @deprecated Use {@link #setPreferredControlValue(double)} when configuring the MPC economic target. This method is
     * kept for compatibility with earlier code samples.
     *
     * @param reference preferred steady-state control value for the single-input controller
     */
    @Deprecated
    public void setEnergyReference(double reference) {
        setPreferredControlValue(reference);
    }

    public void setPredictionHorizon(int horizon) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastSampledValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastAppliedControl() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setControllerSetPoint(double signal) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getControllerSetPoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setUnit(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTransmitter(MeasurementDeviceInterface device) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void ingestPlantSample(double measurement, double appliedControl, double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void ingestPlantSample(double measurement, double appliedControl) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double initResponse, double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void clampControlVector() {
        for (int i = 0; i < controlVector.length; i++) {
            double value = controlVector[i];
            if (!Double.isInfinite(minControlVector[i])) {
                value = Math.max(minControlVector[i], value);
            }
            if (!Double.isInfinite(maxControlVector[i])) {
                value = Math.min(maxControlVector[i], value);
            }
            double minMoveLimit = minControlMoveVector.length > i ? minControlMoveVector[i] : Double.NEGATIVE_INFINITY;
            double maxMoveLimit = maxControlMoveVector.length > i ? maxControlMoveVector[i] : Double.POSITIVE_INFINITY;
            double previous = lastControlVector.length > i ? lastControlVector[i] : 0.0;
            if (!Double.isInfinite(minMoveLimit)) {
                value = Math.max(previous + minMoveLimit, value);
            }
            if (!Double.isInfinite(maxMoveLimit)) {
                value = Math.min(previous + maxMoveLimit, value);
            }
            controlVector[i] = value;
        }
    }

    private void runMultivariable() {
        int controlCount = controlVector.length;
        if (controlCount == 0) {
            return;
        }
        double[] previousControl = Arrays.copyOf(lastControlVector, controlCount);
        Map<String, Double> deltaComposition = new LinkedHashMap<>();
        double deltaRate = 0.0;
        if (feedInitialised) {
            Set<String> keys = new LinkedHashSet<>();
            keys.addAll(lastFeedComposition.keySet());
            keys.addAll(pendingFeedComposition.keySet());
            for (String key : keys) {
                double future = pendingFeedComposition.getOrDefault(key, 0.0);
                double past = lastFeedComposition.getOrDefault(key, 0.0);
                double delta = future - past;
                if (Math.abs(delta) > 1.0e-12) {
                    deltaComposition.put(key, delta);
                }
            }
            deltaRate = pendingFeedRate - lastFeedRate;
        }
        List<double[]> constraintRows = new ArrayList<>();
        List<Double> constraintBounds = new ArrayList<>();
        double[] feedForwardGradient = new double[controlCount];
        for (int idx = 0; idx < qualityConstraints.size(); idx++) {
            QualityConstraint constraint = qualityConstraints.get(idx);
            double measurement = constraint.getLastMeasurement();
            MeasurementDeviceInterface device = constraint.getMeasurement();
            if (device != null) {
                try {
                    double measured = constraint.getUnit() == null ? device.getMeasuredValue() : device.getMeasuredValue(constraint.getUnit());
                    if (Double.isFinite(measured)) {
                        measurement = measured;
                    }
                } catch (Exception ex) {
                    // ignore measurement exceptions and fall back to last value
                }
            }
            if (!Double.isFinite(measurement)) {
                measurement = constraint.getLimit();
            }
            constraint.setLastMeasurement(measurement);
            if (idx == 0) {
                lastSampledValue = measurement;
            }
            double[] sensitivity = constraint.getControlSensitivity();
            double feedEffect = constraint.computeFeedEffect(deltaComposition, deltaRate);
            double futureMeasurement = measurement + feedEffect;
            double target = constraint.getLimit() - constraint.getMargin();
            double deviation = futureMeasurement - target;
            double normSquared = 0.0;
            for (double value : sensitivity) {
                normSquared += value * value;
            }
            if (normSquared > 1.0e-12 && Math.abs(deviation) > 1.0e-9) {
                double scale = deviation / normSquared;
                for (int i = 0; i < controlCount; i++) {
                    double desiredDelta = scale * sensitivity[i];
                    double diagonalWeight = Math.max(controlWeightsVector[i], 0.0) + Math.max(moveWeightsVector[i], 0.0);
                    if (diagonalWeight < 1.0e-9) {
                        diagonalWeight = 1.0e-9;
                    }
                    feedForwardGradient[i] += diagonalWeight * desiredDelta;
                }
            }
            double rhs = constraint.getLimit() - constraint.getMargin() - futureMeasurement;
            double[] row = new double[controlCount];
            double dotPrev = 0.0;
            for (int i = 0; i < controlCount; i++) {
                row[i] = sensitivity[i];
                dotPrev += sensitivity[i] * previousControl[i];
            }
            constraintRows.add(row);
            constraintBounds.add(rhs + dotPrev);
        }
        for (int i = 0; i < controlCount; i++) {
            if (!Double.isInfinite(minControlVector[i])) {
                double[] row = new double[controlCount];
                row[i] = -1.0;
                constraintRows.add(row);
                constraintBounds.add(-minControlVector[i]);
            }
            if (!Double.isInfinite(maxControlVector[i])) {
                double[] row = new double[controlCount];
                row[i] = 1.0;
                constraintRows.add(row);
                constraintBounds.add(maxControlVector[i]);
            }
            double minMoveLimit = minControlMoveVector.length > i ? minControlMoveVector[i] : Double.NEGATIVE_INFINITY;
            double maxMoveLimit = maxControlMoveVector.length > i ? maxControlMoveVector[i] : Double.POSITIVE_INFINITY;
            if (!Double.isInfinite(maxMoveLimit)) {
                double[] row = new double[controlCount];
                row[i] = 1.0;
                constraintRows.add(row);
                constraintBounds.add(previousControl[i] + maxMoveLimit);
            }
            if (!Double.isInfinite(minMoveLimit)) {
                double[] row = new double[controlCount];
                row[i] = -1.0;
                constraintRows.add(row);
                constraintBounds.add(-(previousControl[i] + minMoveLimit));
            }
        }
        double[][] constraintMatrix = constraintRows.toArray(new double[constraintRows.size()][]);
        double[] constraintVector = new double[constraintBounds.size()];
        for (int i = 0; i < constraintBounds.size(); i++) {
            constraintVector[i] = constraintBounds.get(i);
        }
        double[][] hessian = new double[controlCount][controlCount];
        double[] gradient = new double[controlCount];
        for (int i = 0; i < controlCount; i++) {
            double absoluteWeight = Math.max(controlWeightsVector[i], 0.0);
            double moveWeight = Math.max(moveWeightsVector[i], 0.0);
            double diagonal = absoluteWeight + moveWeight;
            if (diagonal < 1.0e-9) {
                diagonal = 1.0e-9;
            }
            hessian[i][i] = diagonal;
            gradient[i] = -absoluteWeight * preferredControlVector[i] - moveWeight * previousControl[i] + feedForwardGradient[i];
        }
        double[] solution = solveQuadraticProgram(hessian, gradient, constraintMatrix, constraintVector);
        if (solution == null) {
            solution = Arrays.copyOf(previousControl, controlCount);
        }
        for (int i = 0; i < controlCount; i++) {
            double value = solution[i];
            if (!Double.isInfinite(minControlVector[i])) {
                value = Math.max(minControlVector[i], value);
            }
            if (!Double.isInfinite(maxControlVector[i])) {
                value = Math.min(maxControlVector[i], value);
            }
            double minMoveLimit = minControlMoveVector.length > i ? minControlMoveVector[i] : Double.NEGATIVE_INFINITY;
            double maxMoveLimit = maxControlMoveVector.length > i ? maxControlMoveVector[i] : Double.POSITIVE_INFINITY;
            if (!Double.isInfinite(minMoveLimit)) {
                value = Math.max(previousControl[i] + minMoveLimit, value);
            }
            if (!Double.isInfinite(maxMoveLimit)) {
                value = Math.min(previousControl[i] + maxMoveLimit, value);
            }
            controlVector[i] = value;
        }
        for (QualityConstraint constraint : qualityConstraints) {
            double[] sensitivity = constraint.getControlSensitivity();
            double measurement = constraint.getLastMeasurement();
            double feedEffect = constraint.computeFeedEffect(deltaComposition, deltaRate);
            double dotNew = 0.0;
            double dotPrev = 0.0;
            for (int i = 0; i < controlCount; i++) {
                dotNew += sensitivity[i] * controlVector[i];
                dotPrev += sensitivity[i] * previousControl[i];
            }
            double predicted = measurement + (dotNew - dotPrev) + feedEffect;
            constraint.setPredictedValue(predicted);
            predictedQualityValues.put(constraint.getName(), predicted);
        }
        System.arraycopy(controlVector, 0, lastControlVector, 0, controlCount);
        response = controlVector[Math.min(primaryControlIndex, controlVector.length - 1)];
        lastAppliedControl = response;
        lastFeedComposition = new LinkedHashMap<>(pendingFeedComposition);
        lastFeedRate = pendingFeedRate;
        feedInitialised = true;
    }

    private void recordEstimationSample(double measurement, double appliedControl, double dt) {
        if (!movingHorizonEstimationEnabled) {
            return;
        }
        if (!Double.isFinite(measurement) || !Double.isFinite(appliedControl) || !Double.isFinite(dt) || dt <= 0.0) {
            return;
        }
        if (estimationMeasurements.isEmpty()) {
            estimationMeasurements.add(measurement);
            return;
        }
        if (estimationMeasurements.size() != estimationControls.size() + 1 || estimationSampleTimes.size() != estimationControls.size()) {
            clearMovingHorizonHistory();
            estimationMeasurements.add(measurement);
            return;
        }
        estimationControls.add(appliedControl);
        estimationMeasurements.add(measurement);
        estimationSampleTimes.add(dt);
        while (estimationControls.size() > movingHorizonWindow) {
            estimationControls.remove(0);
            estimationSampleTimes.remove(0);
            if (!estimationMeasurements.isEmpty()) {
                estimationMeasurements.remove(0);
            }
        }
        if (estimationControls.size() >= MIN_ESTIMATION_SAMPLES) {
            updateMovingHorizonEstimate();
        }
    }

    private void updateMovingHorizonEstimate() {
        MovingHorizonEstimate estimate = estimateFromSamples(estimationMeasurements, estimationControls, estimationSampleTimes);
        if (estimate == null) {
            return;
        }
        double estimatedGain = estimate.getProcessGain();
        double estimatedTimeConstant = Math.max(estimate.getTimeConstant(), 1.0e-6);
        double estimatedBias = estimate.getProcessBias();
        processGain = estimatedGain;
        timeConstant = estimatedTimeConstant;
        processBias = estimatedBias;
        lastMovingHorizonEstimate = new MovingHorizonEstimate(estimatedGain, estimatedTimeConstant, estimatedBias, estimate.getMeanSquaredError(), estimate.getSampleCount());
    }

    private MovingHorizonEstimate estimateFromSamples(List<Double> measurements, List<Double> controls, List<Double> sampleTimes) {
        if (measurements == null || controls == null || sampleTimes == null) {
            return null;
        }
        int sampleCount = controls.size();
        if (sampleCount < MIN_ESTIMATION_SAMPLES) {
            return null;
        }
        if (measurements.size() != sampleCount + 1 || sampleTimes.size() != sampleCount) {
            return null;
        }
        double measurementScale = 0.0;
        double controlScale = 0.0;
        for (int i = 0; i < sampleCount; i++) {
            measurementScale = Math.max(measurementScale, Math.abs(measurements.get(i)));
            controlScale = Math.max(controlScale, Math.abs(controls.get(i)));
        }
        measurementScale = Math.max(measurementScale, 1.0);
        controlScale = Math.max(controlScale, 1.0);
        double[][] normal = new double[3][3];
        double[] rhs = new double[3];
        for (int i = 0; i < sampleCount; i++) {
            double measurement = measurements.get(i);
            double control = controls.get(i);
            double nextMeasurement = measurements.get(i + 1);
            double dt = sampleTimes.get(i);
            if (!Double.isFinite(dt) || dt <= 0.0) {
                return null;
            }
            double rateOfChange = (nextMeasurement - measurement) / dt;
            double[] row = { measurement / measurementScale, control / controlScale, 1.0 };
            for (int rowIndex = 0; rowIndex < 3; rowIndex++) {
                double value = row[rowIndex];
                for (int colIndex = 0; colIndex < 3; colIndex++) {
                    normal[rowIndex][colIndex] += value * row[colIndex];
                }
                rhs[rowIndex] += value * rateOfChange;
            }
        }
        double regularisation = 1.0e-8;
        for (int i = 0; i < 3; i++) {
            normal[i][i] += regularisation;
        }
        double[] theta = solveLinearSystem(normal, rhs);
        if (theta == null) {
            return null;
        }
        double alpha = theta[0] / measurementScale;
        double beta = theta[1] / controlScale;
        double gamma = theta[2];
        if (!Double.isFinite(alpha) || !Double.isFinite(beta) || !Double.isFinite(gamma)) {
            return null;
        }
        if (alpha >= 0.0) {
            return null;
        }
        double timeConstant = -1.0 / alpha;
        if (!Double.isFinite(timeConstant) || timeConstant <= 0.0) {
            return null;
        }
        double gain = -beta / alpha;
        double bias = -gamma / alpha;
        if (!Double.isFinite(gain) || !Double.isFinite(bias)) {
            return null;
        }
        double mse = 0.0;
        for (int i = 0; i < sampleCount; i++) {
            double measurement = measurements.get(i);
            double control = controls.get(i);
            double nextMeasurement = measurements.get(i + 1);
            double dt = sampleTimes.get(i);
            if (!Double.isFinite(dt) || dt <= 0.0) {
                return null;
            }
            double predictedRate = alpha * measurement + beta * control + gamma;
            double predictedNext = measurement + dt * predictedRate;
            double error = nextMeasurement - predictedNext;
            mse += error * error;
        }
        mse /= sampleCount;
        double clampedTimeConstant = Math.max(timeConstant, 1.0e-6);
        return new MovingHorizonEstimate(gain, clampedTimeConstant, bias, mse, sampleCount);
    }

    private MovingHorizonEstimate estimateFromHistory() {
        if (estimationControls.size() < MIN_ESTIMATION_SAMPLES) {
            return null;
        }
        if (estimationMeasurements.size() != estimationControls.size() + 1 || estimationSampleTimes.size() != estimationControls.size()) {
            return null;
        }
        return estimateFromSamples(estimationMeasurements, estimationControls, estimationSampleTimes);
    }

    private double[] solveQuadraticProgram(double[][] hessian, double[] gradient, double[][] constraints, double[] bounds) {
        int n = gradient.length;
        double[] inverseDiagonal = new double[n];
        for (int i = 0; i < n; i++) {
            double value = hessian[i][i];
            if (value < 1.0e-12) {
                value = 1.0e-12;
            }
            inverseDiagonal[i] = 1.0 / value;
        }
        double[] unconstrained = new double[n];
        for (int i = 0; i < n; i++) {
            unconstrained[i] = -inverseDiagonal[i] * gradient[i];
        }
        if (isFeasible(unconstrained, constraints, bounds)) {
            return unconstrained;
        }
        int constraintCount = constraints == null ? 0 : constraints.length;
        double bestObjective = Double.POSITIVE_INFINITY;
        double[] bestSolution = null;
        if (constraintCount > 0) {
            int combinations = 1 << constraintCount;
            for (int mask = 1; mask < combinations; mask++) {
                if (Integer.bitCount(mask) > n) {
                    continue;
                }
                double[][] activeConstraints = buildActiveMatrix(constraints, mask);
                double[] activeBounds = buildActiveVector(bounds, mask);
                double[] candidate = solveEqualityConstrained(inverseDiagonal, gradient, activeConstraints, activeBounds);
                if (candidate == null) {
                    continue;
                }
                if (!isFeasible(candidate, constraints, bounds)) {
                    continue;
                }
                double objective = objectiveValue(hessian, gradient, candidate);
                if (objective < bestObjective) {
                    bestObjective = objective;
                    bestSolution = candidate;
                }
            }
        }
        if (bestSolution != null) {
            return bestSolution;
        }
        double[] fallback = Arrays.copyOf(unconstrained, n);
        if (constraints != null && bounds != null) {
            for (int row = 0; row < constraints.length; row++) {
                double[] constraint = constraints[row];
                double violation = 0.0;
                for (int i = 0; i < n; i++) {
                    violation += constraint[i] * fallback[i];
                }
                violation -= bounds[row];
                if (violation > 0.0) {
                    double norm = 0.0;
                    for (double coefficient : constraint) {
                        norm += coefficient * coefficient;
                    }
                    if (norm > 1.0e-12) {
                        double factor = violation / norm;
                        for (int i = 0; i < n; i++) {
                            fallback[i] -= factor * constraint[i];
                        }
                    }
                }
            }
        }
        if (isFeasible(fallback, constraints, bounds)) {
            return fallback;
        }
        return null;
    }

    private double[][] buildActiveMatrix(double[][] matrix, int mask) {
        if (matrix == null || matrix.length == 0) {
            return new double[0][];
        }
        int rows = Integer.bitCount(mask);
        if (rows == 0) {
            return new double[0][];
        }
        double[][] active = new double[rows][];
        int index = 0;
        for (int row = 0; row < matrix.length; row++) {
            if ((mask & (1 << row)) != 0) {
                active[index++] = Arrays.copyOf(matrix[row], matrix[row].length);
            }
        }
        return active;
    }

    private double[] buildActiveVector(double[] vector, int mask) {
        if (vector == null || vector.length == 0) {
            return new double[0];
        }
        int rows = Integer.bitCount(mask);
        double[] active = new double[rows];
        int index = 0;
        for (int row = 0; row < vector.length; row++) {
            if ((mask & (1 << row)) != 0) {
                active[index++] = vector[row];
            }
        }
        return active;
    }

    private double[] solveEqualityConstrained(double[] inverseDiagonal, double[] gradient, double[][] constraints, double[] bounds) {
        int n = gradient.length;
        int m = constraints.length;
        if (m == 0) {
            double[] solution = new double[n];
            for (int i = 0; i < n; i++) {
                solution[i] = -inverseDiagonal[i] * gradient[i];
            }
            return solution;
        }
        double[][] reduced = new double[m][m];
        for (int row = 0; row < m; row++) {
            for (int col = 0; col < m; col++) {
                double sum = 0.0;
                for (int i = 0; i < n; i++) {
                    sum += constraints[row][i] * inverseDiagonal[i] * constraints[col][i];
                }
                reduced[row][col] = sum;
            }
        }
        double[] rhs = new double[m];
        for (int row = 0; row < m; row++) {
            double sum = 0.0;
            for (int i = 0; i < n; i++) {
                sum += constraints[row][i] * inverseDiagonal[i] * gradient[i];
            }
            rhs[row] = -bounds[row] - sum;
        }
        double[] multipliers = solveLinearSystem(reduced, rhs);
        if (multipliers == null) {
            return null;
        }
        double[] solution = new double[n];
        for (int i = 0; i < n; i++) {
            double sum = gradient[i];
            for (int row = 0; row < m; row++) {
                sum += constraints[row][i] * multipliers[row];
            }
            solution[i] = -inverseDiagonal[i] * sum;
        }
        return solution;
    }

    private double[] solveLinearSystem(double[][] matrix, double[] vector) {
        int n = matrix.length;
        if (n == 0) {
            return new double[0];
        }
        double[][] augmented = new double[n][n + 1];
        for (int i = 0; i < n; i++) {
            System.arraycopy(matrix[i], 0, augmented[i], 0, n);
            augmented[i][n] = vector[i];
        }
        for (int pivot = 0; pivot < n; pivot++) {
            int bestRow = pivot;
            double bestValue = Math.abs(augmented[pivot][pivot]);
            for (int row = pivot + 1; row < n; row++) {
                double value = Math.abs(augmented[row][pivot]);
                if (value > bestValue) {
                    bestValue = value;
                    bestRow = row;
                }
            }
            if (bestValue < 1.0e-12) {
                return null;
            }
            if (bestRow != pivot) {
                double[] tmp = augmented[pivot];
                augmented[pivot] = augmented[bestRow];
                augmented[bestRow] = tmp;
            }
            double diagonal = augmented[pivot][pivot];
            for (int col = pivot; col <= n; col++) {
                augmented[pivot][col] /= diagonal;
            }
            for (int row = 0; row < n; row++) {
                if (row == pivot) {
                    continue;
                }
                double factor = augmented[row][pivot];
                for (int col = pivot; col <= n; col++) {
                    augmented[row][col] -= factor * augmented[pivot][col];
                }
            }
        }
        double[] solution = new double[n];
        for (int i = 0; i < n; i++) {
            solution[i] = augmented[i][n];
        }
        return solution;
    }

    private boolean isFeasible(double[] candidate, double[][] constraints, double[] bounds) {
        if (candidate == null) {
            return false;
        }
        if (constraints == null || bounds == null) {
            return true;
        }
        for (int row = 0; row < constraints.length; row++) {
            double lhs = 0.0;
            for (int i = 0; i < candidate.length; i++) {
                lhs += constraints[row][i] * candidate[i];
            }
            if (lhs > bounds[row] + 1.0e-8) {
                return false;
            }
        }
        return true;
    }

    private double objectiveValue(double[][] hessian, double[] gradient, double[] candidate) {
        double value = 0.0;
        for (int i = 0; i < candidate.length; i++) {
            value += 0.5 * hessian[i][i] * candidate[i] * candidate[i] + gradient[i] * candidate[i];
        }
        return value;
    }

    private double computeOptimalControl(double measurement, double dt, double previousControl) {
        double tau = Math.max(timeConstant, 1.0e-9);
        double a = Math.exp(-Math.abs(dt) / tau);
        double effectiveGain = reverseActing ? -Math.abs(processGain) : processGain;
        double sumBetaSquared = 0.0;
        double sumBetaError = 0.0;
        double alpha = a;
        double delta = measurement - processBias;
        for (int step = 1; step <= predictionHorizon; step++) {
            double beta = effectiveGain * (1.0 - alpha);
            double gamma = processBias + alpha * delta - controllerSetPoint;
            sumBetaSquared += outputWeight * beta * beta;
            sumBetaError += outputWeight * beta * gamma;
            alpha *= a;
        }
        double quadratic = sumBetaSquared + controlWeight + moveWeight;
        double linear = 2.0 * sumBetaError - 2.0 * controlWeight * preferredControlValue - 2.0 * moveWeight * previousControl;
        if (quadratic < 1.0e-12) {
            if (controlWeight + moveWeight > 0.0) {
                double weighted = (controlWeight * preferredControlValue + moveWeight * previousControl) / (controlWeight + moveWeight);
                return clamp(weighted);
            }
            return clamp(previousControl);
        }
        double candidate = -linear / (2.0 * quadratic);
        if (!Double.isFinite(candidate)) {
            candidate = previousControl;
        }
        double minBound = Double.isInfinite(minMove) ? Double.NEGATIVE_INFINITY : previousControl + minMove;
        double maxBound = Double.isInfinite(maxMove) ? Double.POSITIVE_INFINITY : previousControl + maxMove;
        if (!Double.isInfinite(minBound)) {
            candidate = Math.max(minBound, candidate);
        }
        if (!Double.isInfinite(maxBound)) {
            candidate = Math.min(maxBound, candidate);
        }
        return clamp(candidate);
    }

    private double clamp(double value) {
        return Math.max(minResponse, Math.min(maxResponse, value));
    }

    @Override
    public double getResponse() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isReverseActing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setReverseActing(boolean reverseActing) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setControllerParameters(double Kp, double Ti, double Td) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutputLimits(double min, double max) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getPredictedTrajectory(int steps, double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setActive(boolean isActive) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isActive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UUID getCalcIdentifier() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinResponse() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxResponse() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getPredictionHorizon() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastSampleTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutputWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getControlWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMoveWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProcessGain() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTimeConstant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProcessBias() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
