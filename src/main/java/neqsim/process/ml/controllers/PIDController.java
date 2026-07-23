package neqsim.process.ml.controllers;

/**
 * PID controller for setpoint tracking with integral and derivative action.
 *
 * <p>
 * action = Kp * error + Ki * integral(error) + Kd * d(error)/dt
 *
 * @author ESOL
 * @version 1.0
 */
public class PIDController implements Controller {

    private static final long serialVersionUID = 1000L;

    private final String name;

    private final int errorIndex;

    private final double kp;

    private final double ki;

    private final double kd;

    private final double actionMin;

    private final double actionMax;

    private final double dt;

    // State
    private double integral = 0.0;

    private double previousError = 0.0;

    private boolean firstStep = true;

    /**
     * Create PID controller.
     *
     * @param name controller name
     * @param errorIndex index of error in observation array
     * @param kp proportional gain
     * @param ki integral gain
     * @param kd derivative gain
     * @param actionMin minimum action value
     * @param actionMax maximum action value
     * @param dt time step for integration
     */
    public PIDController(String name, int errorIndex, double kp, double ki, double kd, double actionMin, double actionMax, double dt) {
        this.name = name;
        this.errorIndex = errorIndex;
        this.kp = kp;
        this.ki = ki;
        this.kd = kd;
        this.actionMin = actionMin;
        this.actionMax = actionMax;
        this.dt = dt;
    }

    @Override
    public double[] computeAction(double[] observation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void reset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIntegral() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
