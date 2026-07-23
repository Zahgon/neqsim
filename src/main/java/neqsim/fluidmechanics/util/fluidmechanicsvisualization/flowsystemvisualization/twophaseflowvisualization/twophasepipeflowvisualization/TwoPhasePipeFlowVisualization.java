package neqsim.fluidmechanics.util.fluidmechanicsvisualization.flowsystemvisualization.twophaseflowvisualization.twophasepipeflowvisualization;

import neqsim.fluidmechanics.flowsystem.FlowSystem;
import neqsim.fluidmechanics.util.fluidmechanicsvisualization.flownodevisualization.twophaseflownodevisualization.TwoPhaseFlowNodeVisualization;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * TwoPhasePipeFlowVisualization class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class TwoPhasePipeFlowVisualization extends neqsim.fluidmechanics.util.fluidmechanicsvisualization.flowsystemvisualization.twophaseflowvisualization.TwoPhaseFlowVisualization {

    double[][][] pressurePoint = new double[2][10][10];

    double[][][] velocityPoint = new double[2][10][10];

    double[][][] reynoldsNumber = new double[2][10][10];

    double[][][] phaseFraction = new double[2][10][10];

    double[][][] temperaturePoint = new double[2][10][10];

    double[][][] interphaseContactLength = new double[2][10][10];

    double[][][] interfaceTemperaturePoint = new double[2][10][10];

    // phase,
    public double[][][][] bulkComposition, interfaceComposition, effectiveMassTransferCoefficient;

    // time,
    // component,
    // node
    public double[][][][] molarFlux, schmidtNumber;

    public double[][][][] totalMolarMassTransferRate;

    public double[][][][] totalVolumetricMassTransferRate;

    double[] xPlace = new double[10];

    double[] timeArray = new double[10];

    /**
     * Constructor for TwoPhasePipeFlowVisualization.
     */
    public TwoPhasePipeFlowVisualization() {
    }

    /**
     * Constructor for TwoPhasePipeFlowVisualization.
     *
     * @param nodes a int
     * @param timeSteps a int
     */
    public TwoPhasePipeFlowVisualization(int nodes, int timeSteps) {
        flowNodes = new TwoPhaseFlowNodeVisualization[timeSteps][nodes];
        flowSystem = new FlowSystem[timeSteps];
        absTime = new double[timeSteps];
        for (int i = 0; i < timeSteps; i++) {
            for (int j = 0; j < nodes; j++) {
                flowNodes[i][j] = new TwoPhaseFlowNodeVisualization();
            }
        }
        // System.out.println("nodes " + nodes);
        // System.out.println("times " + time);
    }

    @Override
    public void setPoints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
    // public void createNetCdfFile(String name){
    // dataPresentation.filehandling.createNetCDF.NetCdf file = new
    // dataPresentation.filehandling.createNetCDF.NetCdf();
    // file.setOutputFileName(name);
    // file.setXvalues(timeArray,"time","sec");
    // file.setYvalues(xPlace, "length","meter");
    // // file.setZvalues(temperaturePoint, "time","sec");
    // file.createFile();
    // }
    /*
   * public void createNetCdfFile(String name) { setPoints();
   * neqsim.dataPresentation.filehandling.createNetCDF.netCDF2D.NetCdf2D file = new
   * neqsim.dataPresentation.filehandling.createNetCDF.netCDF2D.NetCdf2D(); file.setOutputFileName(name);
   * file.setXvalues(xPlace, "length", "meter"); file.setYvalues(pressurePoint[0][0], "gas pressure", "sec");
   * file.setYvalues(pressurePoint[1][0], "liquid pressure", "sec"); file.setYvalues(velocityPoint[0][0],
   * "gas velocity", "sec"); file.setYvalues(velocityPoint[1][0], "liquid velocity", "sec");
   * file.setYvalues(reynoldsNumber[0][0], "gas reynolds number", "sec"); file.setYvalues(reynoldsNumber[1][0],
   * "liquid reynolds number", "sec"); file.setYvalues(temperaturePoint[0][0], "gas temperature", "sec");
   * file.setYvalues(temperaturePoint[1][0], "liquid temperature", "sec"); file.setYvalues(phaseFraction[0][0],
   * "void fraction", "sec"); file.setYvalues(phaseFraction[1][0], "holdup", "sec");
   * file.setYvalues(interfaceTemperaturePoint[0][0], "gas interface temperature", "sec");
   * file.setYvalues(interfaceTemperaturePoint[1][0], "liquid interface temperature", "sec");
   * file.setYvalues(interphaseContactLength[0][0], "interphase contact length", "sec");
   *
   * for (int p = 0; p < flowNodes[0][0].getNumberOfComponents(); p++) { String comp = "component molefraction " + p;
   * file.setYvalues(bulkComposition[0][p][0], ("gas " + comp + p), "sec"); file.setYvalues(bulkComposition[1][p][0],
   * ("liquid " + comp + p), "sec"); file.setYvalues(interfaceComposition[0][p][0], ("gas (interphase) " + comp),
   * "sec"); file.setYvalues(interfaceComposition[1][p][0], ("liquid (interphase) " + comp), "sec");
   * file.setYvalues(molarFlux[0][p][0], ("gas molar flux " + comp + p), "sec"); file.setYvalues(molarFlux[1][p][0],
   * ("liquid molar flux " + comp + p), "sec"); file.setYvalues(totalVolumetricMassTransferRate[0][p][0],
   * ("total gas Volumetric Mass Transfer " + comp + p), "sec");
   * file.setYvalues(totalVolumetricMassTransferRate[1][p][0], ("total liq Volumetric Mass Transfer " + comp + p),
   * "sec"); file.setYvalues(effectiveMassTransferCoefficient[0][p][0], ("eff. masstransfer coef gas " + comp + p),
   * "sec"); file.setYvalues(effectiveMassTransferCoefficient[1][p][0], ("eff. masstransfer coef liq " + comp + p),
   * "sec"); file.setYvalues(schmidtNumber[0][p][0], ("gas scmidtnumber " + comp + p), "-");
   * file.setYvalues(schmidtNumber[1][p][0], ("liquid scmidtnumber " + comp + p), "-"); } //
   * file.setYvalues(temperaturePoint[0][0], "time","sec"); file.createFile(); }
   */
}
