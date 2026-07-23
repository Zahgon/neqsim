package neqsim.fluidmechanics.flowsystem.twophaseflowsystem.shipsystem;

import java.text.DecimalFormat;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.standards.StandardInterface;
import neqsim.standards.gasquality.Standard_ISO6578;
import neqsim.standards.gasquality.Standard_ISO6976;
import neqsim.standards.gasquality.Standard_ISO6976_2016;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * LNGship class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class LNGship extends neqsim.fluidmechanics.flowsystem.twophaseflowsystem.TwoPhaseFlowSystem {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(LNGship.class);

    double[] temperature = null;

    double dailyBoilOffRatio = 0.005;

    public double totalTankVolume = 140000;

    private double liquidDensity = 0.7;

    public int numberOffTimeSteps = 100;

    private double initialTemperature = 111.0;

    private boolean setInitialTemperature = false;

    private neqsim.thermo.system.SystemInterface thermoSystem = null;

    public double initialNumberOffMoles;

    double molarBoilOffRate = 0.0;

    public double dailyBoilOffVolume = 0.0;

    // 24.0 * 10;
    private double endTime = 960;

    private Standard_ISO6976 standardISO6976 = null;

    StandardInterface standardDensity = null;

    double[] WI = null;

    double[] density = null;

    public double[] volume = null;

    double[] xmethane;

    double[] xethane;

    double[] xpropane;

    double[] xiC4;

    double[] xnC4;

    double[] xiC5;

    double[] xnC5;

    double[] xnC6;

    double[] xnitrogen;

    double[] ymethane;

    double[] yethane;

    double[] ypropane;

    double[] yiC4;

    double[] ynC4;

    double[] yiC5;

    double[] ynC5;

    double[] ynC6;

    double[] ynitrogen;

    double[] GCV;

    double[] GCVmass;

    double[] totalEnergy;

    double[] time;

    public double[] tankTemperature = null;

    double timeStep = 0;

    private String[][] resultTable = null;

    private boolean backCalculate = false;

    public double endVolume = 0.0;

    /**
     * Constructor for LNGship.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @param totalTankVolume a double
     * @param dailyBoilOffRatio a double
     */
    public LNGship(neqsim.thermo.system.SystemInterface thermoSystem, double totalTankVolume, double dailyBoilOffRatio) {
        this.thermoSystem = thermoSystem;
        this.totalTankVolume = totalTankVolume;
        this.dailyBoilOffRatio = dailyBoilOffRatio;
        setStandardISO6976(new Standard_ISO6976_2016(thermoSystem, 0, 25, "volume"));
    }

    public void useStandardVersion(String isoName, String version) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void createSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void solveSteadyState(int type, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void solveTransient(int type, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[][] getResults(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setResultTable(String[][] resultTable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidDensity(double liquidDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEndTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEndTime(double endTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Standard_ISO6976 getStandardISO6976() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStandardISO6976(Standard_ISO6976 standardISO6976) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isBackCalculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBackCalculate(boolean backCalculate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.thermo.system.SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThermoSystem(neqsim.thermo.system.SystemInterface thermoSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSetInitialTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInitialTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInitialTemperature(double initialTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInitialTemperature(boolean setInitialTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
