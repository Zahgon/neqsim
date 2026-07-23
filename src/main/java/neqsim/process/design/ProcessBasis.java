package neqsim.process.design;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Class representing process basis (design basis) for a process template.
 *
 * <p>
 * ProcessBasis encapsulates all the input data needed to configure a process template, including:
 * </p>
 * <ul>
 * <li>Feed stream conditions (composition, flow rate, P, T)</li>
 * <li>Product specifications (outlet pressures, temperatures)</li>
 * <li>Environmental conditions (ambient temperature, cooling medium)</li>
 * <li>Design constraints and safety factors</li>
 * <li>Company standards and TR documents</li>
 * </ul>
 *
 * <p>
 * Example usage:
 * </p>
 *
 * <pre>
 * ProcessBasis basis = ProcessBasis.builder().setFeedFluid(gasCondensate).setFeedFlowRate(100000.0, "kg/hr")
 *     .setFeedPressure(100.0, "bara").setFeedTemperature(80.0, "C").addStagePressure(1, 70.0, "bara")
 *     .addStagePressure(2, 20.0, "bara").addStagePressure(3, 2.0, "bara").setCompanyStandard("Equinor", "TR2000")
 *     .setSafetyFactor(1.2).build();
 * </pre>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class ProcessBasis {

    private SystemInterface feedFluid;

    private StreamInterface feedStream;

    // kg/hr
    private double feedFlowRate;

    // bara
    private double feedPressure;

    // Kelvin
    private double feedTemperature;

    // Stage -> bara
    private Map<Integer, Double> stagePressures = new HashMap<>();

    // Stage -> K
    private Map<Integer, Double> stageTemperatures = new HashMap<>();

    // 15°C default
    private double ambientTemperature = 288.15;

    // 15°C default
    private double coolingMediumTemperature = 288.15;

    private String companyStandard;

    private String trDocument;

    private double safetyFactor = 1.2;

    private List<ProductSpecification> productSpecs = new ArrayList<>();

    private Map<String, Double> constraints = new HashMap<>();

    private Map<String, Double> parameters = new HashMap<>();

    private Map<String, String> stringParameters = new HashMap<>();

    /**
     * Default constructor - for direct instantiation.
     */
    public ProcessBasis() {
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface getFeedFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getFeedStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFeedFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFeedPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFeedTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getStagePressure(int stage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> getStagePressures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfStages() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAmbientTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoolingMediumTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCompanyStandard() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTRDocument() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSafetyFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProductSpecification> getProductSpecs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getConstraint(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getParameter(String name, double defaultValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setParameter(String name, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getParameterString(String name, String defaultValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setParameterString(String name, String value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFeedFluid(SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFeedPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFeedTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFeedFlowRate(double flowRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Specification for a product stream.
     */
    public static class ProductSpecification {

        private String productName;

        // "gas", "oil", "water", "condensate"
        private String type;

        private Double targetPressure;

        private Double targetTemperature;

        private Double minFlowRate;

        private Double maxFlowRate;

        /**
         * Create a product specification.
         *
         * @param productName name of the product stream
         * @param type type of product
         */
        public ProductSpecification(String productName, String type) {
            this.productName = productName;
            this.type = type;
        }

        public String getProductName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Double getTargetPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTargetPressure(double pressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Double getTargetTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTargetTemperature(double temperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Builder class for ProcessBasis.
     */
    public static class Builder {

        private ProcessBasis basis = new ProcessBasis();

        public Builder setFeedFluid(SystemInterface fluid) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setFeedStream(StreamInterface stream) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setFeedFlowRate(double flowRate, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setFeedPressure(double pressure, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setFeedTemperature(double temperature, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addStagePressure(int stage, double pressure, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setCompanyStandard(String company, String trDoc) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setSafetyFactor(double factor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setAmbientTemperature(double temperature, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addProductSpec(String productName, String type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addConstraint(String name, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessBasis build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
