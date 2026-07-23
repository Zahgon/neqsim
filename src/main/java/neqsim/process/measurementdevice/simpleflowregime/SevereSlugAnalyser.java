package neqsim.process.measurementdevice.simpleflowregime;

import java.util.Arrays;
import java.util.Collections;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.measurementdevice.MeasurementDeviceBaseClass;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SevereSlugAnalyser class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class SevereSlugAnalyser extends MeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SevereSlugAnalyser.class);

    transient FluidSevereSlug fluidSevereS;

    transient Pipe pipe;

    SevereSlugAnalyser severeSlug;

    Stream streamS;

    final double gravAcc = neqsim.thermo.ThermodynamicConstantsInterface.gravity;

    // Severe slug problem
    private double simulationTime = 200;

    private double usl = 3.0;

    private double usg = 0.5;

    private double outletPressure = 100000.0;

    private double temperature = 20.0;

    private int numberOfTimeSteps = 20000;

    // These variables should not be changed by the user I guess.
    // But this can be done if the user has advanced knowledge about the problem.
    // gas fraction in the riser
    double alfaRiser = 0.0;

    // some initial value to start the calculation
    double z = 0.0001;

    double lambdaStagnant = 0.0;

    // some initial value to start the calculation
    double uLevel = 0.0;

    double valveConstant = 0.0;

    double normalPressure = 100000.0;

    final double pi = neqsim.thermo.ThermodynamicConstantsInterface.pi;

    double[] resPres;

    double[] resTime;

    double[] resLiqHoldUpRiser;

    double[] resLiqHeight;

    double[] resMixVelocity;

    double[] usgMap;

    double[] uslMap;

    double slugValue;

    // Simulation variables (calculated variables)
    double deltaT;

    double driftVel;

    double flowDistCoeff;

    double mixDensity;

    double pressure;

    double slugLength;

    double transVel;

    double Um;

    double UmOld;

    double UsgL;

    double UslL;

    double UsgR;

    double UslR;

    double U;

    double Re;

    double lambda;

    double friction;

    double frictionStagnant;

    double frictionValve;

    double frictionTot;

    double gravL;

    double gravR;

    double gravity;

    double alfaRiserOld;

    double zOld;

    double Lg;

    double pressureOld;

    double alfaLeft;

    double gasDensity;

    double n;

    double gamma1;

    double gamma2;

    double gamma;

    double holdUp1;

    double holdUp2;

    double holdUp;

    double function2;

    double function1;

    double iter;

    String flowPattern;

    /**
     * Constructor for class SevereSlugAnalyser.
     *
     * @param name Name of object
     */
    public SevereSlugAnalyser(String name) {
        super(name, "m3/sec");
    }

    /**
     * Constructor for class SevereSlugAnalyser.
     *
     * @param name Name of object
     * @param usl Superficial liquid velocity
     * @param usg Superficial gas velocity
     */
    public SevereSlugAnalyser(String name, double usl, double usg) {
        this(name);
        this.setSuperficialLiquidVelocity(usl);
        this.setSuperficialGasVelocity(usg);
    }

    /**
     * Constructor for class SevereSlugAnalyser.
     *
     * @param name Name of object
     * @param outletPressure Pipe Outlet Pressure
     * @param temperature Slug temperature.
     * @param simulationTime Simulation time
     * @param numberOfTimeSteps Number of simulation time steps to calculate
     */
    public SevereSlugAnalyser(String name, double outletPressure, double temperature, double simulationTime, int numberOfTimeSteps) {
        this(name);
        this.setOutletPressure(outletPressure);
        this.setTemperature(temperature);
        this.setSimulationTime(simulationTime);
        this.setNumberOfTimeSteps(numberOfTimeSteps);
    }

    /**
     * Constructor for class SevereSlugAnalyser.
     *
     * @param name Name of object
     * @param usl Superficial liquid velocity
     * @param usg Superficial gas velocity
     * @param outletPressure Pipe Outlet Pressure in Pa
     * @param temperature Slug temperature.
     * @param simulationTime Simulation time
     * @param numberOfTimeSteps Number of simulation time steps to calculate
     */
    SevereSlugAnalyser(String name, double usl, double usg, double outletPressure, double temperature, double simulationTime, int numberOfTimeSteps) {
        this(name, usl, usg);
        this.setOutletPressure(outletPressure);
        this.setTemperature(temperature);
        this.setSimulationTime(simulationTime);
        this.setNumberOfTimeSteps(numberOfTimeSteps);
    }

    /**
     * Constructor for class SevereSlugAnalyser.
     *
     * @param name Name of object
     * @param fluid Fluid object. Used to calculate usl and usg
     * @param pipe Pipe object
     * @param outletPressure Pipe Outlet Pressure
     * @param temperature Slug temperature.
     * @param simulationTime Simulation time
     * @param numberOfTimeSteps Number of simulation time steps to calculate
     */
    public SevereSlugAnalyser(String name, SystemInterface fluid, Pipe pipe, double outletPressure, double temperature, double simulationTime, int numberOfTimeSteps) {
        this(name, outletPressure, temperature, simulationTime, numberOfTimeSteps);
        ThermodynamicOperations ops = new ThermodynamicOperations(fluid);
        ops.TPflash();
        fluid.initProperties();
        if (fluid.getNumberOfPhases() == 2) {
            usl = fluid.getPhase(1).getFlowRate("m3/sec") / pipe.getArea();
        } else {
            usl = fluid.getPhase(1).getFlowRate("m3/sec") / pipe.getArea() + fluid.getPhase(2).getFlowRate("m3/sec") / pipe.getArea();
        }
        usg = fluid.getPhase(0).getFlowRate("m3/sec") / pipe.getArea();
    }

    /**
     * Constructor for class SevereSlugAnalyser.
     *
     * @param name Name of object
     * @param stream Stream object
     * @param internalDiameter pipe internal diameter
     * @param leftLength pipe left length
     * @param rightLength pipe right length
     * @param angle pipe angle
     */
    public SevereSlugAnalyser(String name, Stream stream, double internalDiameter, double leftLength, double rightLength, double angle) {
        this(name, stream, internalDiameter, leftLength, rightLength, angle, stream.getPressure("Pa"), stream.getTemperature("C"), 500.0, 50000);
    }

    /**
     * Constructor for class SevereSlugAnalyser.
     *
     * @param name Name of object
     * @param stream Stream object
     * @param internalDiameter pipe internal diameter
     * @param leftLength pipe left length
     * @param rightLength pipe right length
     * @param angle pipe angle
     * @param simulationTime Simulation time
     * @param numberOfTimeSteps Number of simulation time steps to calculate
     */
    public SevereSlugAnalyser(String name, Stream stream, double internalDiameter, double leftLength, double rightLength, double angle, double simulationTime, int numberOfTimeSteps) {
        this(name, stream, internalDiameter, leftLength, rightLength, angle, stream.getPressure("Pa"), stream.getTemperature("C"), simulationTime, numberOfTimeSteps);
    }

    /**
     * Constructor for class SevereSlugAnalyser.
     *
     * @param name Name of object
     * @param stream Stream object
     * @param internalDiameter Pipe internal diameter
     * @param leftLength Pipe left length
     * @param rightLength Pipe right length
     * @param angle Pipe angle
     * @param outletPressure Pipe Outlet Pressure in Pa
     * @param temperature Slug temperature.
     * @param simulationTime Simulation time
     * @param numberOfTimeSteps Number of simulation time steps to calculate
     */
    public SevereSlugAnalyser(String name, Stream stream, double internalDiameter, double leftLength, double rightLength, double angle, double outletPressure, double temperature, double simulationTime, int numberOfTimeSteps) {
        this(name);
        pipe = new Pipe("slugpipe", internalDiameter, leftLength, rightLength, angle);
        streamS = stream;
        SystemInterface fluid = stream.getThermoSystem();
        ThermodynamicOperations ops = new ThermodynamicOperations(fluid);
        ops.TPflash();
        fluid.initProperties();
        if (fluid.getNumberOfPhases() == 2) {
            usl = fluid.getPhase(1).getFlowRate("m3/sec") / pipe.getArea();
        } else {
            usl = fluid.getPhase(1).getFlowRate("m3/sec") / pipe.getArea() + fluid.getPhase(2).getFlowRate("m3/sec") / pipe.getArea();
        }
        fluidSevereS = new FluidSevereSlug(fluid);
        usg = fluid.getPhase(0).getFlowRate("m3/sec") / pipe.getArea();
        severeSlug = new SevereSlugAnalyser(name, usl, usg, outletPressure, temperature, simulationTime, numberOfTimeSteps);
    }

    public void setSuperficialLiquidVelocity(double usl) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSuperficialLiquidVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSuperficialGasVelocity(double usg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSuperficialGasVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFlowPattern() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSlugValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // 3. Pipe Outlet Pressure Encapsulation
    public void setOutletPressure(double outletPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfTimeSteps(int numberOfTimeSteps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfTimeSteps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSimulationTime(double simulationTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSimulationTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double gasConst(FluidSevereSlug fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Declare the variables for results after creating an object Severe slug with required number of
    // steps.
    public double slugHoldUp(Pipe pipe, SevereSlugAnalyser severeSlug) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double stratifiedHoldUp(FluidSevereSlug fluid, Pipe pipe, SevereSlugAnalyser severeSlug) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Passing 3 objects as input parameters (fluid, pipe, severeSlug)
    public void runSevereSlug(FluidSevereSlug fluid, Pipe pipe, SevereSlugAnalyser severeSlug) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String checkFlowRegime(FluidSevereSlug fluid, Pipe pipe, SevereSlugAnalyser severeSlug) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeasuredValue(FluidSevereSlug fluid, Pipe pipe, SevereSlugAnalyser severeSlug) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPredictedFlowRegime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPredictedFlowRegime(FluidSevereSlug fluid, Pipe pipe, SevereSlugAnalyser severeSlug) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
    // To be implemented
    // public void buildFlowMap(double ugmax, double ulmax, int numberOfStepsMap, FluidSevereSlug
    // fluid, Pipe pipe, SevereSlug severeSlug){
    // String stability1;
    // String stability2;
    // for (double usl = 0.01; usl < ulmax; usl = usl + ulmax/numberOfStepsMap) {
    // severeSlug.setSuperficialLiquidVelocity(usl);
    // double usg1 = 0.01;
    // double usg2 = ugmax;
    // double usg_sol;
    // iter = 0;
    // while(Math.abs(usg1 - usg2) > 1e-5 && iter < 200){
    // severeSlug.setSuperficialGasVelocity(usg1);
    // severeSlug.checkFlowRegime(fluid, pipe, severeSlug);
    // function1 = severeSlug.slugValue - 0.05;
    // severeSlug.setSuperficialGasVelocity(usg2);
    // checkFlowRegime(fluid, pipe, severeSlug);
    // function2 = severeSlug.slugValue - 0.05;
    // usg_sol = usg2 - function2*(usg2 - usg1)/(function2 - function1);
    // if (usg_sol < 0){
    // if (usg2 != 0.01)
    // {
    // usg2 = 0.01;
    // }
    // else{
    // usg2 = ugmax/2;
    // }
    // }
    // if (usg_sol > ugmax){
    // if (usg_sol != ugmax-0.01)
    // {
    // usg2 = ugmax-0.01;
    // }
    // else{
    // usg2 = 0.02;
    // }
    // }
    // usg1 = usg2;
    // usg2 = usg;
    // iter = iter + 1;
    // }
    // if (iter == 199){
    // System.out.println("Could not find the border");
    // }
    // else{
    // }
    // severeSlug.setSuperficialLiquidVelocity(usl);
    // severeSlug.setSuperficialGasVelocity(0.01);
    // String flowPattern1 = severeSlug.checkFlowRegime(fluid, pipe, severeSlug);
    // severeSlug.setSuperficialGasVelocity(ugmax);
    // String flowPattern2 = severeSlug.checkFlowRegime(fluid, pipe, severeSlug);
    // if (flowPattern1 == "Severe Slug" || flowPattern1 == "Severe Slug 2. Small pressure
    // variations"){
    // stability1 = "Not stable";
    // }
    // else{
    // stability1 = "Stable";
    // }
    // if (flowPattern2 == "Severe Slug" || flowPattern2 == "Severe Slug 2. Small pressure
    // variations"){
    // stability2 = "Not stable";
    // }
    // else{
    // stability2 = "Stable";
    // }
    // if (flowPattern1 != flowPattern2){
    // }
    // }
    // }
}
