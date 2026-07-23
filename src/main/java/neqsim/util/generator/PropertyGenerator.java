package neqsim.util.generator;

import java.util.HashMap;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * PropertyGenerator class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class PropertyGenerator {

    double[] temperatures, pressures;

    SystemInterface fluid = null;

    HashMap<String, double[]> properties = new HashMap<String, double[]>();

    /**
     * Constructor for PropertyGenerator.
     *
     * @param fluid a {@link neqsim.thermo.system.SystemInterface} object
     * @param temperatures an array of type double
     * @param pressures an array of type double
     */
    public PropertyGenerator(SystemInterface fluid, double[] temperatures, double[] pressures) {
        this.fluid = fluid;
        this.temperatures = temperatures;
        this.pressures = pressures;
    }

    public HashMap<String, double[]> calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public void test(Dataset<Row> teenagersDF){ SparkSession spark = SparkSession .builder()
   * .appName("Java Spark SQL basic example") .config("spark.some.config.option", "some-value") .getOrCreate(); //
   * Dataset<Row> df = spark.read().json("examples/src/main/resources/people.json"); Dataset<Row> df = teenagersDF; //
   * Displays the content of the DataFrame to stdout df.show(); }
   */
    public double getValue(String propertyName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
