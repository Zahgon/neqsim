package neqsim.util.exception;

/**
 * TooManyIterationsException class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class TooManyIterationsException extends neqsim.util.exception.ThermoException {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private final long maxIterations;

    /**
     * Constructs a <code>TooManyIterationsException</code> with a standard error message.
     *
     * @param className Class that exception is raised from
     * @param methodName Method that exception is raised from
     * @param maxIterations the maximum number of iterations
     */
    public TooManyIterationsException(String className, String methodName, long maxIterations) {
        super(className, methodName, "Exceeded maximum iterations " + maxIterations);
        this.maxIterations = maxIterations;
    }

    /**
     * Constructs a <code>TooManyIterationsException</code> with a standard error message.
     *
     * @param obj object that exception is raised from
     * @param methodName method that exception is raised from
     * @param maxIterations the maximum number of iterations
     */
    public TooManyIterationsException(Object obj, String methodName, long maxIterations) {
        this(obj.getClass().getSimpleName(), methodName, maxIterations);
    }

    public String getRemediation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
