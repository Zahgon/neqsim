package neqsim.standards.gasquality;

import java.text.DecimalFormat;
import java.text.FieldPosition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemGERG2004Eos;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Draft_GERG2004 class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class Draft_GERG2004 extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Draft_GERG2004.class);

    double specPressure = 70.0;

    double initTemperature = 273.15;

    /**
     * Constructor for Draft_GERG2004.
     *
     * @param thermoSystemMet a {@link neqsim.thermo.system.SystemInterface} object
     */
    public Draft_GERG2004(SystemInterface thermoSystemMet) {
        super("Draft_GERG2004", "reference properties of natural gas");
        if (thermoSystemMet.getModelName().equals("GERG2004-EOS")) {
            this.thermoSystem = thermoSystemMet;
        } else {
            // System.out.println("setting model GERG2004 EOS...");
            this.thermoSystem = new SystemGERG2004Eos(thermoSystemMet.getTemperature(), thermoSystemMet.getPressure());
            for (int i = 0; i < thermoSystemMet.getPhase(0).getNumberOfComponents(); i++) {
                this.thermoSystem.addComponent(thermoSystemMet.getPhase(0).getComponent(i).getName(), thermoSystemMet.getPhase(0).getComponent(i).getNumberOfmoles());
            }
        }
        this.thermoSystem.setMixingRule(1);
        thermoSystem.init(0);
        thermoSystem.init(1);
        this.thermoOps = new ThermodynamicOperations(this.thermoSystem);
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getUnit(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isOnSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] createTable(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
