package neqsim.statistics.parameterfitting;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Abstract BaseFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public abstract class BaseFunction implements FunctionInterface {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(BaseFunction.class);

    public double[] params = null;

    public double[][] bounds = null;

    public SystemInterface system;

    public ThermodynamicOperations thermoOps;

    /**
     * Constructor for BaseFunction.
     */
    public BaseFunction() {
    }

    @Override
    public BaseFunction clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setThermodynamicSystem(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getFittingParams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFittingParams(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfFittingParams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInitialGuess(double[] guess) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public abstract double calcValue(double[] dependentValues);

    @Override
    public double calcTrueValue(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public abstract void setFittingParams(int i, double value);

    @Override
    public void setDatabaseParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLowerBound(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getUpperBound(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getBounds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setBounds(double[][] bounds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
