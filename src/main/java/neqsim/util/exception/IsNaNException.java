package neqsim.util.exception;

/**
 * IsNaNException class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class IsNaNException extends neqsim.util.exception.ThermoException {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private final String paramName;

    /**
     * Constructs an <code>IsNaNException</code> with a detailed message.
     *
     * @param className Class that exception is raised from
     * @param methodName Method that exception is raised from
     * @param msg detailed message
     */
    public IsNaNException(String className, String methodName, String msg) {
        super(className, methodName, msg);
        this.paramName = msg;
    }

    /**
     * Constructs an <code>IsNaNException</code> with a default detail message.
     *
     * @param obj object that exception is raised from
     * @param methodName Method that exception is raised from
     * @param param the parameter that is NaN
     */
    public IsNaNException(Object obj, String methodName, String param) {
        this(obj.getClass().getSimpleName(), methodName, "Variable " + param + " is NaN");
    }

    public String getRemediation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
