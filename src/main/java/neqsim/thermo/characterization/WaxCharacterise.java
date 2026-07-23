package neqsim.thermo.characterization;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * WaxCharacterise class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class WaxCharacterise implements java.io.Serializable, Cloneable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(WaxCharacterise.class);

    SystemInterface thermoSystem = null;

    String name = "";

    protected WaxModelInterface model = new PedersenWaxModel();

    /**
     * Constructor for WaxCharacterise.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public WaxCharacterise(SystemInterface system) {
        thermoSystem = system;
    }

    @Override
    public WaxCharacterise clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public abstract class WaxBaseModel implements WaxModelInterface {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        double[] parameterWax = new double[3];

        double[] parameterWaxHeatOfFusion = new double[1];

        double[] parameterWaxTriplePointTemperature = new double[1];

        @Override
        public WaxBaseModel clone() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void addTBPWax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setWaxParameters(double[] parameters) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setWaxParameter(int i, double parameters) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setParameterWaxHeatOfFusion(int i, double parameters) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setParameterWaxTriplePointTemperature(int i, double parameters) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double[] getWaxParameters() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double[] getParameterWaxHeatOfFusion() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setParameterWaxHeatOfFusion(double[] parameterWaxHeatOfFusion) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double[] getParameterWaxTriplePointTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setParameterWaxTriplePointTemperature(double[] parameterWaxTriplePointTemperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class PedersenWaxModel extends WaxBaseModel {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        public PedersenWaxModel() {
            parameterWax[0] = 1.074;
            parameterWax[1] = 6.584e-6;
            parameterWax[2] = 0.1915;
            parameterWaxHeatOfFusion[0] = 1.0;
            parameterWaxTriplePointTemperature[0] = 1.0;
        }

        public double calcTriplePointTemperature(int componentNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcHeatOfFusion(int componentNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcParaffinDensity(int componentNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcPCwax(int componentNumber, String normalComponent) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void addTBPWax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void removeWax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public WaxModelInterface getModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public WaxModelInterface getModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setModelName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
