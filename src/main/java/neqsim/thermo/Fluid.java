package neqsim.thermo;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Fluid class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class Fluid {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Fluid.class);

    neqsim.thermo.system.SystemInterface fluid = null;

    private boolean hasWater = false;

    private boolean autoSelectModel = false;

    private String thermoModel = "srk";

    private String thermoMixingRule = "classic";

    /**
     * Constructor for Fluid.
     */
    public Fluid() {
    }

    public neqsim.thermo.system.SystemInterface getFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.thermo.system.SystemInterface create2(String[] componentNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.thermo.system.SystemInterface create2(String[] componentNames, double[] flowrate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.thermo.system.SystemInterface create(String fluidType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.thermo.system.SystemInterface createFluid(String[] componentNames, double[] flowrate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addComponment(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isHasWater() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHasWater(boolean hasWater) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAutoSelectModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAutoSelectModel(boolean autoSelectModel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getThermoModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Init fluid object?.
     */
    private void setThermoModel() {
        if (thermoModel.equals("srk")) {
            fluid = new neqsim.thermo.system.SystemSrkEos();
        } else if (thermoModel.equals("pr")) {
            fluid = new neqsim.thermo.system.SystemPrEos();
        } else if (thermoModel.equals("cpa")) {
            fluid = new neqsim.thermo.system.SystemSrkCPAstatoil();
        } else {
            fluid = new neqsim.thermo.system.SystemSrkEos();
        }
    }

    public void setThermoModel(String thermoModel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getThermoMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThermoMixingRule(String thermoMixingRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
