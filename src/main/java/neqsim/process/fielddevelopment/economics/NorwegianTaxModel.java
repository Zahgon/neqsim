package neqsim.process.fielddevelopment.economics;

import java.io.Serializable;

/**
 * Norwegian Continental Shelf petroleum tax model.
 *
 * <p>
 * This class implements the Norwegian petroleum tax regime as of 2024, including:
 * </p>
 * <ul>
 * <li><b>Corporate tax (22%)</b>: Standard Norwegian corporate income tax applied to all net income</li>
 * <li><b>Special petroleum tax (56%)</b>: Additional tax on petroleum extraction income</li>
 * <li><b>Uplift deduction</b>: Special deduction against the petroleum tax base (5.5% per year for 4 years = 22%
 * total)</li>
 * <li><b>Loss carry-forward</b>: Ability to carry forward losses with interest</li>
 * </ul>
 *
 * <h2>Tax Calculation</h2>
 * <p>
 * The total marginal tax rate is 78% (22% + 56%), but the effective rate varies based on:
 * </p>
 * <ul>
 * <li>Timing of investments (uplift deductions)</li>
 * <li>Financing structure</li>
 * <li>Depreciation schedules</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 *
 * <pre>{@code
 * NorwegianTaxModel taxModel = new NorwegianTaxModel();
 *
 * // Calculate tax for a single year
 * TaxResult result = taxModel.calculateTax(500.0, // Gross revenue (MUSD)
 *     100.0, // OPEX (MUSD)
 *     80.0, // Depreciation (MUSD)
 *     44.0 // Uplift deduction (MUSD)
 * );
 *
 * System.out.println("Corporate tax: " + result.getCorporateTax());
 * System.out.println("Petroleum tax: " + result.getPetroleumTax());
 * System.out.println("Total tax: " + result.getTotalTax());
 * System.out.println("After-tax income: " + result.getAfterTaxIncome());
 * }</pre>
 *
 * <h2>References</h2>
 * <ul>
 * <li>Norwegian Petroleum Tax Act (Petroleumsskatteloven)</li>
 * <li>Ministry of Finance circulars</li>
 * </ul>
 *
 * <p>
 * <b>Note:</b> This class is maintained for backward compatibility. For new code, consider using
 * {@link GenericTaxModel} with {@link TaxModelRegistry#getParameters(String)} for "NO".
 * </p>
 *
 * @author ESOL
 * @version 1.0
 * @see CashFlowEngine
 * @see TaxModel
 * @see GenericTaxModel
 */
public class NorwegianTaxModel implements TaxModel {

    private static final long serialVersionUID = 1000L;

    // ============================================================================
    // TAX RATE CONSTANTS
    // ============================================================================
    /**
     * Corporate income tax rate (2024). This is the standard Norwegian corporate tax rate applied to all companies.
     */
    public static final double DEFAULT_CORPORATE_TAX_RATE = 0.22;

    /**
     * Special petroleum tax rate (2024). This additional tax applies only to petroleum extraction activities on the
     * Norwegian Continental Shelf.
     */
    public static final double DEFAULT_PETROLEUM_TAX_RATE = 0.56;

    /**
     * Total marginal tax rate. Sum of corporate and petroleum tax rates.
     */
    public static final double TOTAL_MARGINAL_RATE = 0.78;

    // ============================================================================
    // UPLIFT CONSTANTS
    // ============================================================================
    /**
     * Annual uplift rate. The uplift is a special deduction against the petroleum tax base to compensate for the high
     * marginal tax rate and encourage investment.
     */
    public static final double DEFAULT_UPLIFT_RATE = 0.055;

    /**
     * Number of years for uplift deduction. Uplift can be claimed for 4 years from the year of investment.
     */
    public static final int DEFAULT_UPLIFT_YEARS = 4;

    /**
     * Total uplift percentage (5.5% x 4 years = 22%).
     */
    public static final double TOTAL_UPLIFT_PERCENTAGE = 0.22;

    // ============================================================================
    // DEPRECIATION CONSTANTS
    // ============================================================================
    /**
     * Standard depreciation period for offshore installations (years). Straight-line depreciation over 6 years.
     */
    public static final int DEFAULT_DEPRECIATION_YEARS = 6;

    // ============================================================================
    // INSTANCE VARIABLES
    // ============================================================================
    private double corporateTaxRate;

    private double petroleumTaxRate;

    private double upliftRate;

    private int upliftYears;

    private int depreciationYears;

    // Loss carry-forward
    private double corporateTaxLossCarryForward;

    private double petroleumTaxLossCarryForward;

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    /**
     * Creates a tax model with default Norwegian petroleum tax parameters.
     *
     * <p>
     * Default values (2024):
     * </p>
     * <ul>
     * <li>Corporate tax rate: 22%</li>
     * <li>Petroleum tax rate: 56%</li>
     * <li>Uplift rate: 5.5% per year</li>
     * <li>Uplift years: 4</li>
     * <li>Depreciation years: 6</li>
     * </ul>
     */
    public NorwegianTaxModel() {
        this.corporateTaxRate = DEFAULT_CORPORATE_TAX_RATE;
        this.petroleumTaxRate = DEFAULT_PETROLEUM_TAX_RATE;
        this.upliftRate = DEFAULT_UPLIFT_RATE;
        this.upliftYears = DEFAULT_UPLIFT_YEARS;
        this.depreciationYears = DEFAULT_DEPRECIATION_YEARS;
        this.corporateTaxLossCarryForward = 0.0;
        this.petroleumTaxLossCarryForward = 0.0;
    }

    /**
     * Creates a tax model with custom tax rates.
     *
     * @param corporateTaxRate corporate tax rate (0-1)
     * @param petroleumTaxRate petroleum tax rate (0-1)
     */
    public NorwegianTaxModel(double corporateTaxRate, double petroleumTaxRate) {
        this();
        this.corporateTaxRate = corporateTaxRate;
        this.petroleumTaxRate = petroleumTaxRate;
    }

    // ============================================================================
    // TAX CALCULATION METHODS
    // ============================================================================
    @Override
    public TaxModel.TaxResult calculateTax(double grossRevenue, double opex, double depreciation, double uplift) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateDepreciation(double capex, int year) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateUplift(double capex, int year) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateEffectiveTaxRate(double grossRevenue, double opex, double depreciation, double uplift) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateGovernmentTake(double grossRevenue, double opex, double depreciation, double uplift) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    public void resetLossCarryForward() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalMarginalRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // GETTERS AND SETTERS
    // ============================================================================
    public double getCorporateTaxRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCorporateTaxRate(double corporateTaxRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPetroleumTaxRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPetroleumTaxRate(double petroleumTaxRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUpliftRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUpliftRate(double upliftRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getUpliftYears() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUpliftYears(int upliftYears) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getDepreciationYears() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDepreciationYears(int depreciationYears) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCorporateTaxLossCarryForward() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPetroleumTaxLossCarryForward() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // TAX MODEL INTEGRATION
    // ============================================================================
    public static TaxModel createTaxModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static FiscalParameters getFiscalParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FiscalParameters getParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getCountryCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getCountryName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateRoyalty(double grossRevenue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalMarginalTaxRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void reset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLossCarryForward() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // INNER CLASS - TAX RESULT
    // ============================================================================
    /**
     * Immutable result of a tax calculation.
     *
     * <p>
     * Contains all components of the tax calculation including:
     * </p>
     * <ul>
     * <li>Input values (revenue, opex, depreciation, uplift)</li>
     * <li>Tax bases (corporate and petroleum)</li>
     * <li>Calculated taxes</li>
     * <li>After-tax income</li>
     * </ul>
     */
    public static final class TaxResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double grossRevenue;

        private final double opex;

        private final double depreciation;

        private final double uplift;

        private final double corporateTaxBase;

        private final double corporateTax;

        private final double petroleumTaxBase;

        private final double petroleumTax;

        private final double totalTax;

        private final double afterTaxIncome;

        /**
         * Creates a new tax result.
         *
         * @param grossRevenue gross revenue
         * @param opex operating expenditure
         * @param depreciation depreciation deduction
         * @param uplift uplift deduction
         * @param corporateTaxBase corporate tax base after deductions
         * @param corporateTax corporate tax amount
         * @param petroleumTaxBase petroleum tax base after deductions
         * @param petroleumTax petroleum tax amount
         * @param totalTax total tax (corporate + petroleum)
         * @param afterTaxIncome after-tax income
         */
        public TaxResult(double grossRevenue, double opex, double depreciation, double uplift, double corporateTaxBase, double corporateTax, double petroleumTaxBase, double petroleumTax, double totalTax, double afterTaxIncome) {
            this.grossRevenue = grossRevenue;
            this.opex = opex;
            this.depreciation = depreciation;
            this.uplift = uplift;
            this.corporateTaxBase = corporateTaxBase;
            this.corporateTax = corporateTax;
            this.petroleumTaxBase = petroleumTaxBase;
            this.petroleumTax = petroleumTax;
            this.totalTax = totalTax;
            this.afterTaxIncome = afterTaxIncome;
        }

        public double getGrossRevenue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOpex() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDepreciation() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUplift() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCorporateTaxBase() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCorporateTax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPetroleumTaxBase() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPetroleumTax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalTax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getAfterTaxIncome() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEffectiveTaxRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
