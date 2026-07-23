package neqsim.process.equipment.distillation;

import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * SimpleTray class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class SimpleTray extends neqsim.process.equipment.mixer.Mixer implements TrayInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SimpleTray.class);

    double heatInput = 0.0;

    private double temperature = Double.NaN;

    /**
     * Tray operating pressure in bara. Negative means use stream pressure.
     */
    protected double trayPressure = -1.0;

    /**
     * When {@code true}, the tray uses reactive flash (Modified RAND, simultaneous chemical + phase equilibrium) instead
     * of standard VLE flash. Set via {@link DistillationColumn#setReactive(boolean)}.
     */
    private boolean useReactiveFlash = false;

    /**
     * When {@code true}, only thermodynamic properties (init level 2: enthalpy, K-values, densities needed for the
     * balances) are initialized after each tray flash and the expensive physical/transport properties (viscosity, thermal
     * conductivity, surface tension) are skipped. The sequential column solver sets this during iteration and calls
     * {@link #finalizeTrayProperties()} once on the converged state. Default {@code false} preserves standard
     * standalone-tray behavior.
     */
    private boolean skipPhysicalPropertiesDuringSolve = false;

    /**
     * Cached gas out stream, invalidated when run() is called.
     */
    private transient StreamInterface cachedGasOutStream = null;

    /**
     * Cached liquid out stream, invalidated when run() is called.
     */
    private transient StreamInterface cachedLiquidOutStream = null;

    /**
     * Cached gas side-draw stream, invalidated when run() is called.
     */
    private transient StreamInterface cachedGasSideDrawStream = null;

    /**
     * Cached liquid side-draw stream, invalidated when run() is called.
     */
    private transient StreamInterface cachedLiquidSideDrawStream = null;

    /**
     * Cached liquid pumparound draw stream, invalidated when run() is called.
     */
    private transient StreamInterface cachedLiquidPumparoundDrawStream = null;

    /**
     * Fraction of tray vapor outlet withdrawn as a side draw.
     */
    private double gasSideDrawFraction = 0.0;

    /**
     * Fraction of tray liquid outlet withdrawn as a side draw.
     */
    private double liquidSideDrawFraction = 0.0;

    /**
     * Fraction of tray liquid outlet withdrawn as a pumparound draw.
     */
    private double liquidPumparoundDrawFraction = 0.0;

    /**
     * Constructor for SimpleTray.
     *
     * @param name name of tray
     */
    public SimpleTray(String name) {
        super(name);
    }

    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void resetInputStreams(List<StreamInterface> externalStreams) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHeatInput(double heatinp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcMixStreamEnthalpy0() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcMixStreamEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void run2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TPflash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseReactiveFlash(boolean useReactiveFlash) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseReactiveFlash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSkipPhysicalPropertiesDuringSolve(boolean skip) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSkipPhysicalPropertiesDuringSolve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Initialize tray outlet properties after a flash. Computes full properties (thermodynamic + physical) unless
     * {@link #skipPhysicalPropertiesDuringSolve} is set, in which case only thermodynamic properties (init level 2, which
     * the mass/energy balances rely on) are computed.
     */
    private void initTrayProperties() {
        if (skipPhysicalPropertiesDuringSolve) {
            mixedStream.getThermoSystem().init(2);
        } else {
            mixedStream.getThermoSystem().initProperties();
        }
    }

    public void finalizeTrayProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void invalidateOutStreamCache() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCachedGasOutStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCachedLiquidOutStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getGasOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getLiquidOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getGasSideDrawStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getLiquidSideDrawStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getLiquidPumparoundDrawStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasSideDrawFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidSideDrawFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidPumparoundDrawFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasSideDrawFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidSideDrawFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidPumparoundDrawFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Create the tray gas outlet from the requested phase type and normalize its inventory.
     *
     * @param phaseTypeName phase type name to prefer
     * @param outletFraction fraction of the selected phase inventory to route to the outlet
     * @return stream containing the selected normalized phase
     */
    private StreamInterface createPhaseOutStream(String phaseTypeName, double outletFraction) {
        SystemInterface traySystem = mixedStream.getThermoSystem();
        int phaseIndex = findPhaseIndex(phaseTypeName);
        if (phaseIndex < 0) {
            return createZeroOutStream(traySystem);
        }
        SystemInterface phaseSystem = createPhaseSystemSafely(traySystem, phaseIndex);
        if (phaseSystem == null) {
            return createZeroOutStream(traySystem);
        }
        scalePhaseSystemByFraction(phaseSystem, outletFraction);
        return new Stream("", phaseSystem);
    }

    /**
     * Create the tray liquid outlet from the liquid or oil phase and normalize its inventory.
     *
     * @param outletFraction fraction of the selected liquid inventory to route to the outlet
     * @return stream containing the selected normalized liquid phase
     */
    private StreamInterface createLiquidOutStream(double outletFraction) {
        SystemInterface traySystem = mixedStream.getThermoSystem();
        int phaseIndex = findLiquidPhaseIndex();
        if (phaseIndex < 0) {
            return createZeroOutStream(traySystem);
        }
        SystemInterface phaseSystem = createPhaseSystemSafely(traySystem, phaseIndex);
        if (phaseSystem == null) {
            return createZeroOutStream(traySystem);
        }
        scalePhaseSystemByFraction(phaseSystem, outletFraction);
        return new Stream("", phaseSystem);
    }

    /**
     * Validate a side-draw fraction.
     *
     * @param fraction fraction to validate
     * @throws IllegalArgumentException if the fraction is not finite or outside zero to one
     */
    private void validateSideDrawFraction(double fraction) {
        if (!Double.isFinite(fraction) || fraction < 0.0 || fraction > 1.0) {
            throw new IllegalArgumentException("Side draw fraction must be between 0 and 1");
        }
    }

    /**
     * Validate that liquid product and pumparound withdrawals leave non-negative tray traffic.
     *
     * @param productFraction liquid product side-draw fraction
     * @param pumparoundFraction liquid pumparound draw fraction
     * @throws IllegalArgumentException if total liquid withdrawal exceeds one
     */
    private void validateLiquidSplitFractions(double productFraction, double pumparoundFraction) {
        if (productFraction + pumparoundFraction > 1.0 + 1.0e-12) {
            throw new IllegalArgumentException("Total liquid side draw and pumparound fractions cannot exceed 1");
        }
    }

    /**
     * Scale a phase outlet system by a split fraction.
     *
     * @param phaseSystem phase outlet system to scale
     * @param outletFraction fraction of phase flow to keep in the stream
     */
    private void scalePhaseSystemByFraction(SystemInterface phaseSystem, double outletFraction) {
        double clampedFraction = Math.max(0.0, Math.min(1.0, outletFraction));
        scalePhaseSystemToNormalizedMoles(phaseSystem, phaseSystem.getTotalNumberOfMoles() * clampedFraction);
    }

    /**
     * Create a zero-flow outlet stream when the requested phase is absent on the tray.
     *
     * @param traySystem tray thermodynamic system used as a composition template
     * @return stream with zero total moles and zero flow
     */
    private StreamInterface createZeroOutStream(SystemInterface traySystem) {
        SystemInterface zeroSystem = traySystem.clone();
        zeroSystem.setNumberOfPhases(1);
        scalePhaseSystemToNormalizedMoles(zeroSystem, 0.0);
        return new Stream("", zeroSystem);
    }

    /**
     * Create a phase system without allowing invalid phase roots to escape the tray solve.
     *
     * @param traySystem tray thermodynamic system
     * @param phaseIndex phase index to extract
     * @return extracted phase system, or {@code null} if phase extraction fails
     */
    private SystemInterface createPhaseSystemSafely(SystemInterface traySystem, int phaseIndex) {
        try {
            return traySystem.phaseToSystem(phaseIndex);
        } catch (RuntimeException ex) {
            logger.debug("Phase extraction failed for tray {} phase {}", getName(), phaseIndex, ex);
            return null;
        }
    }

    /**
     * Find the phase index with the requested type.
     *
     * @param phaseTypeName phase type name to find
     * @return phase index within the tray system, or {@code -1} when absent
     */
    private int findPhaseIndex(String phaseTypeName) {
        SystemInterface traySystem = mixedStream.getThermoSystem();
        int numberOfPhases = Math.max(1, traySystem.getNumberOfPhases());
        for (int phaseIndex = 0; phaseIndex < numberOfPhases; phaseIndex++) {
            if (phaseTypeName.equals(traySystem.getPhase(phaseIndex).getPhaseTypeName())) {
                return phaseIndex;
            }
        }
        return -1;
    }

    /**
     * Find the liquid phase index, accepting both liquid and oil phase names.
     *
     * @return liquid phase index within the tray system, or {@code -1} when absent
     */
    private int findLiquidPhaseIndex() {
        SystemInterface traySystem = mixedStream.getThermoSystem();
        int numberOfPhases = Math.max(1, traySystem.getNumberOfPhases());
        for (int phaseIndex = 0; phaseIndex < numberOfPhases; phaseIndex++) {
            String phaseTypeName = traySystem.getPhase(phaseIndex).getPhaseTypeName();
            if ("liquid".equals(phaseTypeName) || "oil".equals(phaseTypeName)) {
                return phaseIndex;
            }
        }
        for (int phaseIndex = 0; phaseIndex < numberOfPhases; phaseIndex++) {
            if (!"gas".equals(traySystem.getPhase(phaseIndex).getPhaseTypeName())) {
                return phaseIndex;
            }
        }
        return -1;
    }

    /**
     * Scale a single-phase outlet system to the target number of moles.
     *
     * @param phaseSystem single-phase outlet system to scale
     * @param targetMoles target total moles for the outlet system
     */
    private void scalePhaseSystemToNormalizedMoles(SystemInterface phaseSystem, double targetMoles) {
        double currentMoles = phaseSystem.getTotalNumberOfMoles();
        // Capture the extracted phase type before any re-initialisation can reorder phases.
        // SystemThermo.phaseToSystem copies the selected phase into slot 0 and marks it with
        // the correct type (e.g. liquid). A later init(0) re-expands the system to its maximum
        // number of phases and slot 0 reverts to the default (gas) type, which would make
        // getEnthalpy() evaluate the wrong EOS root for a liquid outlet.
        PhaseType extractedPhaseType = phaseSystem.getPhase(0).getType();
        if (!Double.isFinite(currentMoles) || currentMoles <= 0.0 || !Double.isFinite(targetMoles)) {
            phaseSystem.setTotalNumberOfMoles(0.0);
            return;
        }
        if (targetMoles <= 0.0) {
            for (int phaseIndex = 0; phaseIndex < phaseSystem.getMaxNumberOfPhases(); phaseIndex++) {
                for (int componentIndex = 0; componentIndex < phaseSystem.getPhase(phaseIndex).getNumberOfComponents(); componentIndex++) {
                    phaseSystem.getPhase(phaseIndex).getComponent(componentIndex).setNumberOfMolesInPhase(0.0);
                    phaseSystem.getPhase(phaseIndex).getComponent(componentIndex).setNumberOfmoles(0.0);
                }
            }
            phaseSystem.setTotalNumberOfMoles(0.0);
            phaseSystem.init(0);
            return;
        }
        double scaleFactor = Math.max(0.0, targetMoles) / currentMoles;
        for (int phaseIndex = 0; phaseIndex < phaseSystem.getMaxNumberOfPhases(); phaseIndex++) {
            for (int componentIndex = 0; componentIndex < phaseSystem.getPhase(phaseIndex).getNumberOfComponents(); componentIndex++) {
                double moles = phaseSystem.getPhase(phaseIndex).getComponent(componentIndex).getNumberOfMolesInPhase() * scaleFactor;
                phaseSystem.getPhase(phaseIndex).getComponent(componentIndex).setNumberOfMolesInPhase(moles);
                phaseSystem.getPhase(phaseIndex).getComponent(componentIndex).setNumberOfmoles(moles);
            }
        }
        phaseSystem.setTotalNumberOfMoles(Math.max(0.0, targetMoles));
        phaseSystem.init(0);
        // The extracted phase system carries the selected phase's moles in every phase
        // slot and relies on a single-phase designation (see SystemThermo.phaseToSystem).
        // The preceding init(0) re-expands the system to its maximum number of phases, so
        // restore the single-phase state, re-apply the captured phase type so the correct
        // EOS root is used, and initialise residual properties; otherwise getEnthalpy() sums a
        // spurious second phase (or evaluates the wrong root) and returns an inconsistent
        // value that breaks reboiler/condenser duty and column energy balances. init(2) is
        // sufficient here because only the residual thermodynamic properties (enthalpy,
        // entropy, Cp) are read from the out-stream; composition derivatives are not needed.
        phaseSystem.setNumberOfPhases(1);
        phaseSystem.setPhaseType(0, extractedPhaseType);
        phaseSystem.init(2);
    }

    @Override
    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPressure(double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double guessTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVaporFlowRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidFlowRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFeedRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double massBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
