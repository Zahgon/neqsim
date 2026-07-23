/*
 * BaseOperation.java
 *
 * Created on 11. august 2001, 20:32
 */
package neqsim.thermodynamicoperations;

import neqsim.thermo.system.SystemInterface;

/**
 * Abstract BaseOperation class.
 *
 * @author esol
 * @version $Id: $Id
 */
public abstract class BaseOperation implements OperationInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    SystemInterface systemThermo = null;

    /**
     * Constructor for BaseOperation.
     */
    public BaseOperation() {
    }

    @Override
    public double[] get(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] get(String name, double[] defaultValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getPoints(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addData(String name, double[][] data) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
