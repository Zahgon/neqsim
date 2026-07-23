package neqsim.process.equipment.expander;

import java.util.UUID;
import neqsim.process.equipment.capacity.CapacityConstraint;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.expander.ExpanderMechanicalDesign;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Expander class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class Expander extends Compressor implements ExpanderInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Mechanical design for the expander.
     */
    private ExpanderMechanicalDesign expanderMechanicalDesign;

    /**
     * Rated recovered shaft power of the expander in kW. A value of {@code 0} (the default) means no recovered-power
     * capacity limit is defined, so no {@code recoveredPower} constraint is created.
     */
    private double ratedRecoveredPower = 0.0;

    /**
     * Current inlet guide vane or nozzle opening fraction.
     */
    private double nozzleOpening = 1.0;

    /**
     * Target inlet guide vane or nozzle opening fraction.
     */
    private double targetNozzleOpening = 1.0;

    /**
     * Minimum allowed inlet guide vane or nozzle opening fraction.
     */
    private double minimumNozzleOpening = 0.05;

    /**
     * Maximum allowed inlet guide vane or nozzle opening fraction.
     */
    private double maximumNozzleOpening = 1.0;

    /**
     * Maximum absolute inlet guide vane or nozzle stroke rate in fraction per second.
     */
    private double nozzleOpeningRate = 0.1;

    /**
     * Dynamic recovered shaft power used for ramped load coupling in kW.
     */
    private double dynamicRecoveredPowerKW = 0.0;

    /**
     * Maximum ramp rate for recovered shaft power in kW/s.
     */
    private double recoveredPowerRampRateKWperSec = 1000.0;

    /**
     * External shaft load attached to the expander in kW.
     */
    private double externalShaftLoadKW = 0.0;

    /**
     * Compressor or rotating load mechanically coupled to the expander shaft.
     */
    private Compressor coupledCompressorLoad = null;

    /**
     * Speed multiplier from expander shaft speed to the coupled compressor speed.
     */
    private double coupledCompressorSpeedRatio = 1.0;

    /**
     * Constructor for Expander.
     *
     * @param name name of unit operation
     */
    public Expander(String name) {
        super(name);
        initExpanderMechanicalDesign();
    }

    /**
     * Constructor for Expander.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public Expander(String name, StreamInterface inletStream) {
        super(name, inletStream);
        initExpanderMechanicalDesign();
    }

    public ExpanderMechanicalDesign getExpanderMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Initialize the expander mechanical design.
     */
    private void initExpanderMechanicalDesign() {
        expanderMechanicalDesign = new ExpanderMechanicalDesign(this);
    }

    public double getRatedRecoveredPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedRecoveredPower(double ratedRecoveredPowerKW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNozzleOpening() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNozzleOpening(double opening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTargetNozzleOpening() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetNozzleOpening(double opening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNozzleOpeningLimits(double minimumOpening, double maximumOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNozzleOpeningRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNozzleOpeningRate(double nozzleOpeningRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDynamicRecoveredPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDynamicRecoveredPower(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRecoveredPowerRampRate(double recoveredPowerRampRateKWperSec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecoveredPowerRampRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExternalShaftLoad(double externalShaftLoadKW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExternalShaftLoad() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoupledCompressorLoad(Compressor coupledCompressorLoad) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Compressor getCoupledCompressorLoad() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoupledCompressorSpeedRatio(double coupledCompressorSpeedRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoupledCompressorSpeedRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected void initializeCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isSimulationValid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Applies the attached controller to the nozzle-opening target when active.
     *
     * @param dt transient time step in seconds
     * @param id calculation identifier
     */
    private void applyNozzleController(double dt, UUID id) {
        if (hasController && getController().isActive()) {
            getController().runTransient(nozzleOpening, dt, id);
            setTargetNozzleOpening(getController().getResponse());
        }
    }

    /**
     * Updates the actual nozzle opening with the configured stroke-rate limit.
     *
     * @param dt transient time step in seconds
     */
    private void updateNozzleOpening(double dt) {
        double delta = targetNozzleOpening - nozzleOpening;
        double maxDelta = nozzleOpeningRate * Math.max(0.0, dt);
        if (Math.abs(delta) <= maxDelta) {
            nozzleOpening = targetNozzleOpening;
        } else if (delta > 0.0) {
            nozzleOpening += maxDelta;
        } else {
            nozzleOpening -= maxDelta;
        }
        nozzleOpening = clampOpening(nozzleOpening);
    }

    /**
     * Updates the dynamic recovered-power state with a ramp-rate limit.
     *
     * @param targetRecoveredKW target recovered power in kW
     * @param dt transient time step in seconds
     */
    private void updateRecoveredPower(double targetRecoveredKW, double dt) {
        double delta = targetRecoveredKW - dynamicRecoveredPowerKW;
        double maxDelta = recoveredPowerRampRateKWperSec * Math.max(0.0, dt);
        if (Math.abs(delta) <= maxDelta) {
            dynamicRecoveredPowerKW = targetRecoveredKW;
        } else if (delta > 0.0) {
            dynamicRecoveredPowerKW += maxDelta;
        } else {
            dynamicRecoveredPowerKW -= maxDelta;
        }
        if (dynamicRecoveredPowerKW < 0.0) {
            dynamicRecoveredPowerKW = 0.0;
        }
    }

    /**
     * Updates shaft speed from recovered power, external load, coupled compressor load and rotor inertia.
     *
     * @param dt transient time step in seconds
     */
    private void updateShaftSpeed(double dt) {
        double loadKW = externalShaftLoadKW + getCoupledCompressorLoadKW();
        double netPowerW = (dynamicRecoveredPowerKW - loadKW) * 1000.0;
        double speedRPM = Math.max(0.0, getSpeed());
        double omega = speedRPM * 2.0 * Math.PI / 60.0;
        double inertia = Math.max(1.0e-12, getRotationalInertia());
        double newSpeedRPM;
        if (omega < 1.0e-9) {
            newSpeedRPM = speedRPM + Math.signum(netPowerW) * getMaxAccelerationRate() * Math.max(0.0, dt);
        } else {
            double newOmega = omega + netPowerW / (inertia * omega) * Math.max(0.0, dt);
            newSpeedRPM = Math.max(0.0, newOmega * 60.0 / (2.0 * Math.PI));
        }
        setSpeed(limitSpeedChange(speedRPM, newSpeedRPM, dt));
    }

    /**
     * Gets the current coupled compressor shaft load.
     *
     * @return coupled compressor load in kW
     */
    private double getCoupledCompressorLoadKW() {
        if (coupledCompressorLoad == null || coupledCompressorLoad.getThermoSystem() == null) {
            return 0.0;
        }
        return Math.max(0.0, coupledCompressorLoad.getPower("kW"));
    }

    /**
     * Limits the shaft speed change using the inherited acceleration and deceleration rates.
     *
     * @param currentSpeedRPM current shaft speed in rpm
     * @param targetSpeedRPM target shaft speed in rpm from the inertia equation
     * @param dt transient time step in seconds
     * @return limited shaft speed in rpm
     */
    private double limitSpeedChange(double currentSpeedRPM, double targetSpeedRPM, double dt) {
        double delta = targetSpeedRPM - currentSpeedRPM;
        if (delta > 0.0) {
            return currentSpeedRPM + Math.min(delta, getMaxAccelerationRate() * Math.max(0.0, dt));
        }
        return currentSpeedRPM + Math.max(delta, -getMaxDecelerationRate() * Math.max(0.0, dt));
    }

    /**
     * Updates a mechanically coupled compressor load with the current expander shaft speed.
     *
     * @param id calculation identifier
     */
    private void updateCoupledCompressor(UUID id) {
        if (coupledCompressorLoad != null) {
            coupledCompressorLoad.setSpeed(getSpeed() * coupledCompressorSpeedRatio);
            coupledCompressorLoad.run(id);
        }
    }

    /**
     * Clamps a nozzle opening to the configured physical limits.
     *
     * @param opening requested nozzle opening fraction
     * @return clamped nozzle opening fraction
     */
    private double clampOpening(double opening) {
        double finiteOpening = Double.isNaN(opening) ? minimumNozzleOpening : opening;
        return Math.max(minimumNozzleOpening, Math.min(maximumNozzleOpening, finiteOpening));
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
