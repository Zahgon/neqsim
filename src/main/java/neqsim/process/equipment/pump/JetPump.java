package neqsim.process.equipment.pump;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.StreamInterface;

/**
 * Hydraulic jet pump (eductor) artificial-lift model.
 *
 * <p>
 * A jet pump has no moving downhole parts: a high-pressure power fluid is accelerated through a nozzle, entrains the
 * produced (suction) fluid in a throat, and the combined stream recovers pressure in a diffuser. This class implements
 * the classic dimensionless performance relationship (Cunningham / Gosline-O'Brien) used by PROSPER and Pipesim to size
 * jet pumps.
 * </p>
 *
 * <p>
 * With area ratio R = A_nozzle / A_throat and operating flow ratio M = q_suction / q_nozzle, the dimensionless head
 * ratio H = (p_d - p_s) / (p_n - p_d) follows
 * </p>
 *
 * <p>
 * H = [2R + (1-2R)(RM/(1-R))&sup2; - (1+K_td)R&sup2;(1+M)&sup2;] / [(1+K_n) - 2R - (1-2R)(RM/(1-R))&sup2; +
 * (1+K_td)R&sup2;(1+M)&sup2;]
 * </p>
 *
 * <p>
 * from which the discharge pressure p_d = (p_s + H&middot;p_n) / (1 + H) and the pump efficiency &eta; = M&middot;H are
 * obtained. The model treats the device as a pressure booster: in {@link #run(UUID)} the inlet stream is boosted to the
 * computed discharge pressure.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see Pump
 */
public class JetPump extends Pump {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(JetPump.class);

    // R = A_nozzle / A_throat
    private double areaRatio = 0.25;

    // bara
    private double powerFluidPressure = 200.0;

    // m2
    private double nozzleArea = 1.0e-4;

    private double nozzleDischargeCoeff = 0.97;

    // K_n
    private double nozzleLossCoeff = 0.03;

    // K_td
    private double throatDiffuserLossCoeff = 0.20;

    // M = q_suction / q_nozzle
    private double operatingFlowRatio = 1.0;

    // kg/m3
    private double powerFluidDensity = 1000.0;

    // Operating state
    private double headRatio = 0.0;

    private double dischargePressure = 0.0;

    private double efficiency = 0.0;

    // m3/s
    private double producedRate = 0.0;

    /**
     * Constructor for JetPump.
     *
     * @param name name of jet pump
     */
    public JetPump(String name) {
        super(name);
    }

    /**
     * Constructor for JetPump.
     *
     * @param name name of jet pump
     * @param inletStream suction (produced fluid) inlet stream
     */
    public JetPump(String name, StreamInterface inletStream) {
        super(name, inletStream);
    }

    public void setAreaRatio(double areaRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPowerFluidPressure(double powerFluidPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNozzleArea(double nozzleAreaM2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOperatingFlowRatio(double operatingFlowRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPowerFluidDensity(double densityKgPerM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double headRatioAt(double m) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeadRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDischargePressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProducedRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
