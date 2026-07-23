package neqsim.process.costestimation;

import java.util.ArrayList;
import java.util.Objects;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.mechanicaldesign.SystemMechanicalDesign;

/**
 * CostEstimateBaseClass class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class CostEstimateBaseClass implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(CostEstimateBaseClass.class);

    private SystemMechanicalDesign processdesign;

    // KNOK/tones
    private double CAPEXperWeight = 1000.0;

    /**
     * Constructor for CostEstimateBaseClass.
     *
     * @param processdesign a {@link neqsim.process.mechanicaldesign.SystemMechanicalDesign} object
     */
    public CostEstimateBaseClass(SystemMechanicalDesign processdesign) {
        this.processdesign = processdesign;
    }

    /**
     * Constructor for CostEstimateBaseClass.
     *
     * @param processdesign a {@link neqsim.process.mechanicaldesign.SystemMechanicalDesign}
     * @param costFactor cost factor
     */
    public CostEstimateBaseClass(SystemMechanicalDesign processdesign, double costFactor) {
        this(processdesign);
        this.CAPEXperWeight = costFactor;
    }

    public double getWeightBasedCAPEXEstimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCAPEXestimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
