package neqsim.process.costestimation.electrolyzer;

import neqsim.process.costestimation.UnitCostEstimateBaseClass;
import neqsim.process.mechanicaldesign.electrolyzer.ElectrolyzerMechanicalDesign;

/**
 * CAPEX estimation for water electrolyzers.
 *
 * <p>
 * Uses a stack-power-based correlation calibrated to public benchmarks (IRENA Hydrogen Decarbonisation Pathways 2022;
 * IEA Global Hydrogen Review 2023; Buttler &amp; Spliethoff, Renewable and Sustainable Energy Reviews 82 (2018)
 * 2440-2454). Specific installed CAPEX values used as the 2024-2025 base:
 * </p>
 *
 * <table>
 * <caption>Specific installed CAPEX, USD/kW (system, including BOP)</caption>
 * <tr>
 * <th>Technology</th>
 * <th>Specific CAPEX</th>
 * </tr>
 * <tr>
 * <td>PEM</td>
 * <td>1250 USD/kW</td>
 * </tr>
 * <tr>
 * <td>Alkaline</td>
 * <td>800 USD/kW</td>
 * </tr>
 * <tr>
 * <td>SOEC</td>
 * <td>2500 USD/kW (early commercial)</td>
 * </tr>
 * <tr>
 * <td>AEM</td>
 * <td>1500 USD/kW (emerging)</td>
 * </tr>
 * </table>
 *
 * <p>
 * A scale exponent of 0.85 is applied to capture the economies of scale typical of modular electrochemical equipment.
 * </p>
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class ElectrolyzerCostEstimate extends UnitCostEstimateBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Reference stack power for the scale-exponent correlation (kW).
     */
    private static final double P_REFERENCE_KW = 1000.0;

    /**
     * Scale exponent (six-tenths rule, somewhat closer to 1 for modular stacks).
     */
    private static final double SCALE_EXPONENT = 0.85;

    /**
     * Specific CAPEX, USD/kW for the PEM technology, 2024-2025 basis.
     */
    private static final double SPECIFIC_CAPEX_PEM = 1250.0;

    /**
     * Specific CAPEX, USD/kW for the alkaline technology, 2024-2025 basis.
     */
    private static final double SPECIFIC_CAPEX_ALKALINE = 800.0;

    /**
     * Specific CAPEX, USD/kW for the SOEC technology, 2024-2025 basis.
     */
    private static final double SPECIFIC_CAPEX_SOEC = 2500.0;

    /**
     * Specific CAPEX, USD/kW for the AEM technology, 2024-2025 basis.
     */
    private static final double SPECIFIC_CAPEX_AEM = 1500.0;

    /**
     * Reference CEPCI used to calibrate the specific-CAPEX values (2024 annual average).
     */
    private static final double REFERENCE_CEPCI = 800.0;

    /**
     * Electrolyzer technology: "PEM", "ALKALINE", "SOEC", or "AEM".
     */
    private String technology = "PEM";

    /**
     * Whether the cost includes balance-of-plant (rectifier, water treatment, gas drying).
     */
    private boolean includeBalanceOfPlant = true;

    /**
     * Construct an electrolyzer cost estimate from a mechanical design.
     *
     * @param mechanicalEquipment the electrolyzer mechanical design
     */
    public ElectrolyzerCostEstimate(ElectrolyzerMechanicalDesign mechanicalEquipment) {
        super(mechanicalEquipment);
        setEquipmentType("electrolyzer");
    }

    public void setTechnology(String technology) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTechnology() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncludeBalanceOfPlant(boolean include) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpecificCapexUsdPerKw() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected double calcPurchasedEquipmentCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
