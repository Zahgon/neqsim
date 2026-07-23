package neqsim.physicalproperties.util.parameterfitting.purecomponentparameterfitting.purecompinterfacetension;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtFunction;

/**
 * ParachorFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ParachorFunction extends LevenbergMarquardtFunction {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ParachorFunction.class);

    /**
     * Constructor for ParachorFunction.
     */
    public ParachorFunction() {
        params = new double[1];
    }

    @Override
    public double calcValue(double[] dependentValues) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFittingParams(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
