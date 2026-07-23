package neqsim.process.util.monitor;

/**
 * Key Performance Indicators for scenario execution.
 *
 * <p>
 * Captures critical metrics across safety, process, environmental, and economic dimensions to enable comprehensive
 * scenario comparison and analysis.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class ScenarioKPI {

    // Safety Performance Metrics
    // seconds (-1 = not activated)
    private double timeToESDActivation = -1.0;

    // bara
    private double peakPressure = 0.0;

    // °C
    private double peakTemperature = 0.0;

    // bara
    private double safetyMarginToMAWP = 0.0;

    private int safetySystemActuations = 0;

    private boolean psvActivated = false;

    private boolean hippsTripped = false;

    // Process Performance Metrics
    // kg
    private double productionLoss = 0.0;

    // seconds
    private double recoveryTime = 0.0;

    // %
    private double steadyStateDeviation = 0.0;

    // kg/hr
    private double averageFlowRate = 0.0;

    // Environmental Impact Metrics
    // Nm³
    private double flareGasVolume = 0.0;

    // kg
    private double co2Emissions = 0.0;

    // seconds
    private double flaringDuration = 0.0;

    // kg
    private double ventedMass = 0.0;

    // Economic Impact Metrics
    // USD
    private double lostProductionValue = 0.0;

    // USD
    private double operatingCost = 0.0;

    // kWh
    private double energyConsumption = 0.0;

    // Operational Metrics
    // seconds
    private double simulationDuration = 0.0;

    private int errorCount = 0;

    private int warningCount = 0;

    private String finalStatus = "UNKNOWN";

    /**
     * Builder for ScenarioKPI.
     */
    public static class Builder {

        private final ScenarioKPI kpi = new ScenarioKPI();

        public Builder timeToESDActivation(double time) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder peakPressure(double pressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder peakTemperature(double temperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder safetyMarginToMAWP(double margin) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder safetySystemActuations(int count) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder psvActivated(boolean activated) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder hippsTripped(boolean tripped) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder productionLoss(double loss) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder recoveryTime(double time) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder steadyStateDeviation(double deviation) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder averageFlowRate(double flowRate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder flareGasVolume(double volume) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder co2Emissions(double emissions) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder flaringDuration(double duration) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder ventedMass(double mass) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder lostProductionValue(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder operatingCost(double cost) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder energyConsumption(double energy) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder simulationDuration(double duration) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder errorCount(int count) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder warningCount(int count) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder finalStatus(String status) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ScenarioKPI build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Getters
    public double getTimeToESDActivation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeakPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeakTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSafetyMarginToMAWP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getSafetySystemActuations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPsvActivated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isHippsTripped() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductionLoss() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecoveryTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSteadyStateDeviation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAverageFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlareGasVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCo2Emissions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlaringDuration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVentedMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLostProductionValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOperatingCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEnergyConsumption() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSimulationDuration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getErrorCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getWarningCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFinalStatus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateSafetyScore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateEnvironmentalScore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateProcessScore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateOverallScore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
