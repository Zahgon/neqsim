package neqsim.process.measurementdevice;

import java.util.HashMap;
import java.util.Map;
import neqsim.process.equipment.stream.StreamInterface;

/**
 * CombustionEmissionsCalculator class.
 *
 * @author Even Solbraa
 */
public class CombustionEmissionsCalculator extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    // Composition of natural gas (in mole percent)
    private static final Map<String, Double> NATURAL_GAS_COMPOSITION = new HashMap<>();

    // CO2 emissions factor for each component (in kg CO2 per kg of component
    // burned)
    private static final Map<String, Double> CO2_EMISSIONS_FACTORS = new HashMap<>();

    // Component molar masses (kg/mol)
    private static final Map<String, Double> COMPONENT_MOLAR_MASS = new HashMap<>();

    static {
        // Initialize component molar masses
        COMPONENT_MOLAR_MASS.put("Methane", 0.01604);
        COMPONENT_MOLAR_MASS.put("Ethane", 0.03007);
        COMPONENT_MOLAR_MASS.put("Propane", 0.04410);
        COMPONENT_MOLAR_MASS.put("n-butane", 0.05812);
        COMPONENT_MOLAR_MASS.put("i-butane", 0.05812);
        COMPONENT_MOLAR_MASS.put("n-pentane", 0.07215);
        COMPONENT_MOLAR_MASS.put("i-pentane", 0.07215);
        COMPONENT_MOLAR_MASS.put("hexane", 0.08617);
        COMPONENT_MOLAR_MASS.put("Nitrogen", 0.02802);
        COMPONENT_MOLAR_MASS.put("CO2", 0.04401);
    }

    /**
     * Constructor for CombustionEmissionsCalculator.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public CombustionEmissionsCalculator(StreamInterface stream) {
        this("EmissionCalculator", stream);
    }

    /**
     * Constructor for CombustionEmissionsCalculator.
     *
     * @param name Name of WaterDewPointAnalyser
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public CombustionEmissionsCalculator(String name, StreamInterface stream) {
        super(name, "kg/hr", stream);
    }

    public void setComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calculateCO2Emissions(Map<String, Double> composition, Map<String, Double> emissionsFactors) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
