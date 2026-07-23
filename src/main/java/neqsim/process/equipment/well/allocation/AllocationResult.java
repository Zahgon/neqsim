package neqsim.process.equipment.well.allocation;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Result of well production allocation.
 *
 * @author ESOL
 * @version 1.0
 */
public class AllocationResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final Instant timestamp;

    private final Map<String, Double> oilRates;

    private final Map<String, Double> gasRates;

    private final Map<String, Double> waterRates;

    private final Map<String, Double> uncertainties;

    private final double totalOilRate;

    private final double totalGasRate;

    private final double totalWaterRate;

    private final double allocationError;

    private final boolean balanced;

    /**
     * Creates an allocation result.
     *
     * @param oilRates oil rates by well name (Sm3/day)
     * @param gasRates gas rates by well name (Sm3/day)
     * @param waterRates water rates by well name (Sm3/day)
     * @param uncertainties allocation uncertainties by well
     * @param allocationError total allocation error
     */
    public AllocationResult(Map<String, Double> oilRates, Map<String, Double> gasRates, Map<String, Double> waterRates, Map<String, Double> uncertainties, double allocationError) {
        this.timestamp = Instant.now();
        this.oilRates = new HashMap<>(oilRates);
        this.gasRates = new HashMap<>(gasRates);
        this.waterRates = new HashMap<>(waterRates);
        this.uncertainties = new HashMap<>(uncertainties);
        this.allocationError = allocationError;
        this.totalOilRate = oilRates.values().stream().mapToDouble(Double::doubleValue).sum();
        this.totalGasRate = gasRates.values().stream().mapToDouble(Double::doubleValue).sum();
        this.totalWaterRate = waterRates.values().stream().mapToDouble(Double::doubleValue).sum();
        // Consider balanced if allocation error is less than 0.1%
        this.balanced = Math.abs(allocationError) < 0.001;
    }

    public Instant getTimestamp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilRate(String wellName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasRate(String wellName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterRate(String wellName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUncertainty(String wellName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getAllOilRates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getAllGasRates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getAllWaterRates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalOilRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalGasRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalWaterRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAllocationError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isBalanced() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGOR(String wellName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterCut(String wellName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getWellNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getWellAllocation(String wellName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
