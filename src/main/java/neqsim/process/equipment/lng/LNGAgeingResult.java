package neqsim.process.equipment.lng;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Snapshot of LNG ageing KPIs at a single time step.
 *
 * <p>
 * Captures all quality metrics, thermodynamic state, and operational parameters for the LNG cargo at one point in time.
 * A list of these snapshots forms the complete ageing trajectory.
 * </p>
 *
 * <p>
 * Quality metrics tracked:
 * </p>
 * <ul>
 * <li>Wobbe Index (WI) — combustion interchangeability, MJ/Sm3</li>
 * <li>Gross Calorific Value (GCV) — energy content, MJ/Sm3 and MJ/kg</li>
 * <li>Methane Number (MN) — knock resistance for gas engines</li>
 * <li>Density — LNG liquid density per ISO 6578, kg/m3</li>
 * <li>Boil-off rate — daily mass loss percentage</li>
 * </ul>
 *
 * @author NeqSim
 * @version 1.0
 */
public class LNGAgeingResult implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001L;

    /**
     * Time elapsed since start of scenario (hours).
     */
    private double timeHours;

    /**
     * LNG bulk temperature (K).
     */
    private double temperature;

    /**
     * Tank pressure (bara).
     */
    private double pressure;

    /**
     * LNG liquid volume remaining (m3).
     */
    private double liquidVolume;

    /**
     * LNG liquid mass remaining (kg).
     */
    private double liquidMass;

    /**
     * Moles of LNG remaining (mol).
     */
    private double liquidMoles;

    /**
     * LNG liquid density per ISO 6578 (kg/m3).
     */
    private double density;

    /**
     * Wobbe Index of the boil-off gas (MJ/Sm3).
     */
    private double wobbeIndex;

    /**
     * Gross Calorific Value — volumetric (MJ/Sm3).
     */
    private double gcvVolumetric;

    /**
     * Gross Calorific Value — mass basis (MJ/kg).
     */
    private double gcvMass;

    /**
     * Methane Number of the BOG.
     */
    private double methaneNumber;

    /**
     * Boil-off rate (%/day of LNG mass).
     */
    private double boilOffRatePctPerDay;

    /**
     * BOG mass flow rate (kg/hr).
     */
    private double bogMassFlowRate;

    /**
     * Heat ingress into the tank (kW).
     */
    private double heatIngressKW;

    /**
     * Liquid composition — mole fractions keyed by component name.
     */
    private Map<String, Double> liquidComposition;

    /**
     * Vapor composition — mole fractions keyed by component name.
     */
    private Map<String, Double> vaporComposition;

    /**
     * Number of liquid layers (1 = well-mixed, &gt;1 = stratified).
     */
    private int numberOfLayers;

    /**
     * Maximum density difference between layers (kg/m3). Zero if single layer.
     */
    private double maxLayerDensityDifference;

    /**
     * Rollover risk flag.
     */
    private boolean rolloverRisk;

    /**
     * Ambient temperature at this time step (K).
     */
    private double ambientTemperature;

    /**
     * Operational mode description (e.g., "LOADED_VOYAGE", "UNLOADING").
     */
    private String operationalMode;

    /**
     * Default constructor.
     */
    public LNGAgeingResult() {
        this.liquidComposition = new LinkedHashMap<String, Double>();
        this.vaporComposition = new LinkedHashMap<String, Double>();
        this.operationalMode = "LOADED_VOYAGE";
    }

    /**
     * Constructor with time stamp.
     *
     * @param timeHours time elapsed since start (hours)
     */
    public LNGAgeingResult(double timeHours) {
        this();
        this.timeHours = timeHours;
    }

    public double getTimeHours() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTimeHours(double timeHours) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidVolume(double liquidVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidMass(double liquidMass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidMoles(double liquidMoles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDensity(double density) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWobbeIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWobbeIndex(double wobbeIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGcvVolumetric() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGcvVolumetric(double gcvVolumetric) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGcvMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGcvMass(double gcvMass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMethaneNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMethaneNumber(double methaneNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBoilOffRatePctPerDay() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBoilOffRatePctPerDay(double boilOffRatePctPerDay) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBogMassFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBogMassFlowRate(double bogMassFlowRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatIngressKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatIngressKW(double heatIngressKW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getLiquidComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidComposition(Map<String, Double> liquidComposition) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getVaporComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVaporComposition(Map<String, Double> vaporComposition) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfLayers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfLayers(int numberOfLayers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxLayerDensityDifference() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxLayerDensityDifference(double maxLayerDensityDifference) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRolloverRisk() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRolloverRisk(boolean rolloverRisk) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAmbientTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAmbientTemperature(double ambientTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getOperationalMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOperationalMode(String operationalMode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTimeDays() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperatureCelsius() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toSummaryString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Map<String, double[]> toTimeSeries(List<LNGAgeingResult> results) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
