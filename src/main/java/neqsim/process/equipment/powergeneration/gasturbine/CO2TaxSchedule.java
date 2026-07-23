package neqsim.process.equipment.powergeneration.gasturbine;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.TreeMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Year-by-year schedule of effective CO2 cost on offshore fuel gas combustion (combined national CO2 tax + emission
 * trading scheme allowance).
 *
 * <p>
 * Values are loaded from {@code resources/data/powergeneration/co2_tax_norway.csv} and exposed as NOK per tonne CO2.
 * Linear interpolation is used between supplied years and the schedule is held constant before / after the supported
 * range.
 * </p>
 *
 * @author neqsim
 * @version $Id: $Id
 */
public final class CO2TaxSchedule implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(CO2TaxSchedule.class);

    private final java.util.NavigableMap<Integer, Double> totalNOKPerTonne;

    /**
     * Construct from a pre-loaded sorted map.
     *
     * @param totalNOKPerTonne year → total CO2 cost [NOK/tonne]
     */
    public CO2TaxSchedule(java.util.NavigableMap<Integer, Double> totalNOKPerTonne) {
        this.totalNOKPerTonne = Collections.unmodifiableNavigableMap(new TreeMap<Integer, Double>(totalNOKPerTonne));
    }

    public static CO2TaxSchedule loadDefault() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static CO2TaxSchedule loadFromResource(String resourcePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalNOKPerTonne(int year) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.NavigableMap<Integer, Double> asMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static int indexOf(String[] headers, String name) {
        for (int i = 0; i < headers.length; i++) {
            if (headers[i].trim().equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }
}
