/*
 * OperationInterface.java
 *
 * Created on 2. oktober 2000, 22:14
 */
package neqsim.thermodynamicoperations;

import neqsim.thermo.system.SystemInterface;

/**
 * OperationInterface interface.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public interface OperationInterface extends Runnable, java.io.Serializable {

    /**
     * displayResult.
     */
    public void displayResult();

    /**
     * getPoints.
     *
     * @param i a int
     * @return an array of type double
     */
    public double[][] getPoints(int i);

    /**
     * addData.
     *
     * @param name a {@link java.lang.String} object
     * @param data an array of type double
     */
    public void addData(String name, double[][] data);

    /**
     * getResultTable.
     *
     * @return an array of {@link java.lang.String} objects
     */
    public String[][] getResultTable();

    /**
     * printToFile.
     *
     * @param name a {@link java.lang.String} object
     */
    public void printToFile(String name);

    /**
     * get.
     *
     * @param name a {@link java.lang.String} object
     * @return an array of type double
     */
    public double[] get(String name);

    default double[] get(String name, double[] defaultValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * getJFreeChart.
     *
     * @param name a {@link java.lang.String} object
     * @return a {@link org.jfree.chart.JFreeChart} object
     */
    public org.jfree.chart.JFreeChart getJFreeChart(String name);

    /**
     * getThermoSystem.
     *
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface getThermoSystem();
}
