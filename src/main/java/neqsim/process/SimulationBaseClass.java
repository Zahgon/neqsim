package neqsim.process;

import java.util.UUID;
import neqsim.util.NamedBaseClass;
import neqsim.util.exception.InvalidInputException;

/**
 * Base class for process simulation objects.
 *
 * @author ASMF
 * @version $Id: $Id
 */
public abstract class SimulationBaseClass extends NamedBaseClass implements SimulationInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Unique identifier of which solve/run call was last called successfully.
     */
    protected UUID calcIdentifier;

    protected boolean calculateSteadyState = true;

    protected double time = 0;

    private boolean runInSteps = false;

    /**
     * Constructor for SimulationBaseClass.
     *
     * @param name a {@link java.lang.String} object
     */
    public SimulationBaseClass(String name) {
        super(name);
    }

    @Override
    public UUID getCalculationIdentifier() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCalculationIdentifier(UUID value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean getCalculateSteadyState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCalculateSteadyState(boolean steady) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTime(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void increaseTime(double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setRunInSteps(boolean setRunSteps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isRunInSteps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
