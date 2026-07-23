package neqsim.process.costestimation;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Source and quality basis for a NeqSim cost estimate.
 *
 * <p>
 * This object travels with unit and process estimates so reports can state the estimate class, method, currency, cost
 * year, location factor, and data source instead of only reporting a single CAPEX number.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public class CostEstimateBasis implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    private EstimateClass estimateClass = EstimateClass.CLASS_4;

    private String estimatingMethod = EstimateClass.CLASS_4.getDefaultMethod();

    private String dataSource = "correlation";

    private String currencyCode = "USD";

    private int costYear = 2025;

    private double locationFactor = 1.0;

    private String locationBasis = "US Gulf Coast";

    private String notes = "Equipment-factored NeqSim screening/study estimate.";

    public EstimateClass getEstimateClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateBasis setEstimateClass(EstimateClass estimateClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEstimatingMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateBasis setEstimatingMethod(String estimatingMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDataSource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateBasis setDataSource(String dataSource) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCurrencyCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateBasis setCurrencyCode(String currencyCode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getCostYear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateBasis setCostYear(int costYear) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLocationFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateBasis setLocationFactor(double locationFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getLocationBasis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateBasis setLocationBasis(String locationBasis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getNotes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateBasis setNotes(String notes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
