/*
 * PhysicalPropertyMixingRule.java
 *
 * Created on 2. august 2001, 13:42
 */
package neqsim.physicalproperties.mixingrule;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseInterface;

/**
 * PhysicalPropertyMixingRule class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class PhysicalPropertyMixingRule implements PhysicalPropertyMixingRuleInterface, ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhysicalPropertyMixingRule.class);

    public double[][] Gij;

    /**
     * Constructor for PhysicalPropertyMixingRule.
     */
    public PhysicalPropertyMixingRule() {
    }

    @Override
    public PhysicalPropertyMixingRule clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getViscosityGij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setViscosityGij(double val, int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PhysicalPropertyMixingRuleInterface getPhysicalPropertyMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initMixingRules(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
