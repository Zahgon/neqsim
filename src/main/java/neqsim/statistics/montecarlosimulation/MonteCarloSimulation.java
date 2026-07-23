/*
 * MonteCarloSimultion.java
 *
 * Created on 30. januar 2001, 13:06
 */
package neqsim.statistics.montecarlosimulation;

import Jama.Matrix;
import neqsim.statistics.parameterfitting.StatisticsBaseClass;
import neqsim.statistics.parameterfitting.StatisticsInterface;

/**
 * MonteCarloSimulation class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class MonteCarloSimulation {

    StatisticsInterface baseStatClass;

    StatisticsInterface[] statClasses;

    double[][] reportMatrix;

    int numberOfRuns = 50;

    /**
     * Constructor for MonteCarloSimulation.
     */
    public MonteCarloSimulation() {
    }

    /**
     * Constructor for MonteCarloSimulation.
     *
     * @param baseStatClass a {@link neqsim.statistics.parameterfitting.StatisticsInterface} object
     */
    public MonteCarloSimulation(StatisticsInterface baseStatClass) {
        this.baseStatClass = baseStatClass;
    }

    /**
     * Constructor for MonteCarloSimulation.
     *
     * @param baseStatClass a {@link neqsim.statistics.parameterfitting.StatisticsBaseClass} object
     * @param numberOfRuns a int
     */
    public MonteCarloSimulation(StatisticsBaseClass baseStatClass, int numberOfRuns) {
        this.baseStatClass = baseStatClass;
        this.numberOfRuns = numberOfRuns;
    }

    public void setNumberOfRuns(int numberOfRuns) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runSimulation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void createReportMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
