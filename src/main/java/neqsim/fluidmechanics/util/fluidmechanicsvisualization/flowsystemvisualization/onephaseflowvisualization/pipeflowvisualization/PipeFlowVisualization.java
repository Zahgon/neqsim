/*
 * PipeFlowVisualization.java
 *
 * Created on 26. oktober 2000, 20:09
 */
package neqsim.fluidmechanics.util.fluidmechanicsvisualization.flowsystemvisualization.onephaseflowvisualization.pipeflowvisualization;

import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * PipeFlowVisualization class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class PipeFlowVisualization extends neqsim.fluidmechanics.util.fluidmechanicsvisualization.flowsystemvisualization.onephaseflowvisualization.OnePhaseFlowVisualization {

    double[][] pressurePoint = new double[10][10];

    double[][] velocityPoint = new double[10][10];

    double[][] temperaturePoint = new double[10][10];

    public double[][][] bulkComposition;

    double[] xPlace = new double[10];

    double[] timeArray = new double[10];

    /**
     * Constructor for PipeFlowVisualization.
     */
    public PipeFlowVisualization() {
    }

    /**
     * Constructor for PipeFlowVisualization.
     *
     * @param nodes a int
     * @param timeSteps a int
     */
    public PipeFlowVisualization(int nodes, int timeSteps) {
        flowSystem = new neqsim.fluidmechanics.flowsystem.FlowSystemInterface[timeSteps];
        flowNodes = new neqsim.fluidmechanics.util.fluidmechanicsvisualization.flownodevisualization.onephaseflownodevisualization.onephasepipeflownodevisualization.OnePhasePipeFlowNodeVisualization[timeSteps][nodes];
        absTime = new double[timeSteps];
        for (int i = 0; i < timeSteps; i++) {
            for (int j = 0; j < nodes; j++) {
                flowNodes[i][j] = new neqsim.fluidmechanics.util.fluidmechanicsvisualization.flownodevisualization.onephaseflownodevisualization.onephasepipeflownodevisualization.OnePhasePipeFlowNodeVisualization();
            }
        }
        // System.out.println("nodes " + nodes);
        // System.out.println("times " + time);
    }

    @Override
    public void setPoints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPoints(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
    /*
   * public void createNetCdfFile(String name) { calcPoints(name);
   * neqsim.dataPresentation.filehandling.createNetCDF.netCDF3D.NetCdf3D file = new
   * neqsim.dataPresentation.filehandling.createNetCDF.netCDF3D.NetCdf3D(); file.setOutputFileName(name);
   * file.setXvalues(timeArray, "time", "sec"); file.setYvalues(xPlace, "length", "meter");
   * file.setZvalues(temperaturePoint, "temperature [K]", "sec"); file.setZvalues(pressurePoint, "pressure [bar]",
   * "sec"); file.setZvalues(velocityPoint, "velocity [m/sec]", "sec"); if (absTime.length > 1) { for (int p = 0; p <
   * flowNodes[0][0].getNumberOfComponents(); p++) { file.setZvalues(bulkComposition[p], ("comp " + p), "sec"); } }
   * file.createFile(); }
   */
}
