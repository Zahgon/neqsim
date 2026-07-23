package neqsim.fluidmechanics.util.fluidmechanicsvisualization.flowsystemvisualization;

import neqsim.fluidmechanics.flowsystem.FlowSystemInterface;
import neqsim.fluidmechanics.util.fluidmechanicsvisualization.flownodevisualization.FlowNodeVisualization;
import neqsim.fluidmechanics.util.fluidmechanicsvisualization.flownodevisualization.FlowNodeVisualizationInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * FlowSystemVisualization class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class FlowSystemVisualization implements FlowSystemVisualizationInterface {

    protected FlowNodeVisualizationInterface[][] flowNodes;

    protected FlowSystemInterface[] flowSystem;

    protected int time = 0;

    protected double[] absTime;

    /**
     * Constructor for FlowSystemVisualization.
     */
    public FlowSystemVisualization() {
    }

    /**
     * Constructor for FlowSystemVisualization.
     *
     * @param nodes a int
     * @param timeSteps a int
     */
    public FlowSystemVisualization(int nodes, int timeSteps) {
        flowNodes = new FlowNodeVisualization[timeSteps][nodes];
        flowSystem = new FlowSystemInterface[timeSteps];
        absTime = new double[timeSteps];
        for (int i = 0; i < timeSteps; i++) {
            for (int j = 0; j < nodes; j++) {
                flowNodes[i][j] = new FlowNodeVisualization();
            }
        }
        // System.out.println("nodes " + nodes);
        // System.out.println("times " + time);
    }

    @Override
    public void setNextData(FlowSystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNextData(FlowSystemInterface system, double abstime) {
        throw new UnsupportedOperationException("STUB: not implemented");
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
}
