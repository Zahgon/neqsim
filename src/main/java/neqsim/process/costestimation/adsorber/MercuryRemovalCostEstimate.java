package neqsim.process.costestimation.adsorber;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import neqsim.process.costestimation.UnitCostEstimateBaseClass;
import neqsim.process.mechanicaldesign.adsorber.MercuryRemovalMechanicalDesign;

/**
 * Cost estimation for mercury removal guard beds.
 *
 * <p>
 * Provides CAPEX and OPEX estimates for a fixed-bed mercury chemisorption unit, including:
 * </p>
 * <ul>
 * <li>Pressure vessel fabrication cost (weight-based)</li>
 * <li>Sorbent purchase cost (initial + replacement)</li>
 * <li>Installation and commissioning</li>
 * <li>Annual sorbent replacement OPEX</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class MercuryRemovalCostEstimate extends UnitCostEstimateBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1002L;

    // ---- Cost rates (USD) ----
    /**
     * Sorbent unit price (USD / kg of sorbent). Typical PuraSpec ~15-30 USD/kg.
     */
    private double sorbentUnitPrice = 25.0;

    /**
     * Steel fabrication cost factor (USD / kg of fabricated steel).
     */
    private double steelCostPerKg = 8.0;

    /**
     * Installation factor (multiplier on purchased equipment cost).
     */
    private double installationFactor = 1.5;

    /**
     * Annual maintenance factor (fraction of CAPEX).
     */
    private double maintenanceFactor = 0.03;

    /**
     * Constructor for MercuryRemovalCostEstimate.
     *
     * @param mechanicalDesign the mechanical design for the mercury removal bed
     */
    public MercuryRemovalCostEstimate(MercuryRemovalMechanicalDesign mechanicalDesign) {
        super(mechanicalDesign);
        setEquipmentType("vessel");
    }

    @Override
    protected double calcPurchasedEquipmentCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSorbentReplacementCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAnnualSorbentCost(double bedLifetimeYears) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcAnnualOperatingCost(double electricityCostPerKWh, double steamCostPerTonne, double coolingWaterCostPerM3, int operatingHoursPerYear) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ======================================================================
    // Getters / Setters
    // ======================================================================
    public double getSorbentUnitPrice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSorbentUnitPrice(double price) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSteelCostPerKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSteelCostPerKg(double cost) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInstallationFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInstallationFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
