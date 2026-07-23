package neqsim.process.controllerdevice.structure;

import neqsim.process.controllerdevice.ControllerDeviceInterface;

/**
 * Override (selector) control structure that selects the output of one of two controllers using a HIGH-select or
 * LOW-select strategy. This is commonly used for safety overrides where a temperature or pressure controller can take
 * over from a flow controller when limits are approached.
 *
 * <p>
 * In {@link SelectionType#HIGH_SELECT} mode, the controller with the highest output wins. In
 * {@link SelectionType#LOW_SELECT} mode, the controller with the lowest output wins.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class OverrideControllerStructure implements ControlStructureInterface {

    private static final long serialVersionUID = 1000;

    /**
     * Selection strategy for the override structure.
     */
    public enum SelectionType {

        /**
         * Select the controller output with the highest value.
         */
        HIGH_SELECT,
        /**
         * Select the controller output with the lowest value.
         */
        LOW_SELECT
    }

    private final ControllerDeviceInterface primaryController;

    private final ControllerDeviceInterface overrideController;

    private final SelectionType selectionType;

    private double output = 0.0;

    private boolean overrideActive = false;

    private boolean isActive = true;

    /**
     * Create an override control structure.
     *
     * @param primaryController the normal-operation controller
     * @param overrideController the safety/override controller
     * @param selectionType HIGH_SELECT or LOW_SELECT
     */
    public OverrideControllerStructure(ControllerDeviceInterface primaryController, ControllerDeviceInterface overrideController, SelectionType selectionType) {
        this.primaryController = primaryController;
        this.overrideController = overrideController;
        this.selectionType = selectionType;
    }

    @Override
    public void runTransient(double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isOverrideActive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SelectionType getSelectionType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOutput() {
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
}
