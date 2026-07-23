package neqsim.process.fielddevelopment.economics;

import java.io.Serializable;

/**
 * Data class holding all fiscal parameters for a specific country or region.
 *
 * <p>
 * This class encapsulates all the tax and fiscal parameters that vary by jurisdiction, including:
 * </p>
 * <ul>
 * <li>Tax rates (corporate, petroleum/resource, royalty)</li>
 * <li>Depreciation rules</li>
 * <li>Investment incentives (uplift, accelerated depreciation)</li>
 * <li>Loss carry-forward rules</li>
 * <li>Cost recovery limits</li>
 * </ul>
 *
 * <h2>Supported Fiscal System Types</h2>
 * <ul>
 * <li><b>Concessionary</b>: Company owns resources, pays taxes/royalties (e.g., Norway, UK, US)</li>
 * <li><b>Production Sharing Contract (PSC)</b>: State owns resources, company recovers costs and shares profit (e.g.,
 * Indonesia, Angola)</li>
 * <li><b>Service Contract</b>: Company provides services for fee (e.g., Iraq, Iran)</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 *
 * <pre>{@code
 * // Create custom parameters
 * FiscalParameters params = FiscalParameters.builder("CustomCountry").corporateTaxRate(0.25).resourceTaxRate(0.40)
 *     .royaltyRate(0.10).depreciationYears(5).build();
 *
 * // Or use predefined country
 * FiscalParameters norway = FiscalRegimeRegistry.getParameters("Norway");
 * }</pre>
 *
 * @author ESOL
 * @version 1.0
 * @see TaxModel
 * @see TaxModelRegistry
 */
public final class FiscalParameters implements Serializable {

    private static final long serialVersionUID = 1000L;

    // ============================================================================
    // IDENTIFICATION
    // ============================================================================
    /**
     * Country or region code (e.g., "NO", "UK", "US-GOM").
     */
    private final String countryCode;

    /**
     * Full country or region name.
     */
    private final String countryName;

    /**
     * Description of the fiscal regime.
     */
    private final String description;

    /**
     * Year the parameters are valid from.
     */
    private final int validFromYear;

    // ============================================================================
    // FISCAL SYSTEM TYPE
    // ============================================================================
    /**
     * Type of fiscal system.
     */
    public enum FiscalSystemType {

        /**
         * Concessionary system - company owns resources.
         */
        CONCESSIONARY,
        /**
         * Production Sharing Contract - state owns resources.
         */
        PSC,
        /**
         * Service Contract - fee-based.
         */
        SERVICE_CONTRACT,
        /**
         * Risk Service Contract - cost recovery plus fee.
         */
        RISK_SERVICE_CONTRACT
    }

    private final FiscalSystemType fiscalSystemType;

    // ============================================================================
    // TAX RATES
    // ============================================================================
    /**
     * Corporate income tax rate (0-1).
     */
    private final double corporateTaxRate;

    /**
     * Resource/petroleum/mineral tax rate (0-1).
     */
    private final double resourceTaxRate;

    /**
     * Royalty rate on gross production (0-1).
     */
    private final double royaltyRate;

    /**
     * Windfall/excess profit tax rate (0-1).
     */
    private final double windfallTaxRate;

    /**
     * Windfall tax threshold (price above which windfall tax applies).
     */
    private final double windfallTaxThreshold;

    /**
     * State participation percentage (0-1).
     */
    private final double stateParticipation;

    // ============================================================================
    // DEPRECIATION
    // ============================================================================
    /**
     * Depreciation method.
     */
    public enum DepreciationMethod {

        /**
         * Straight-line depreciation.
         */
        STRAIGHT_LINE,
        /**
         * Declining balance depreciation.
         */
        DECLINING_BALANCE,
        /**
         * Unit of production depreciation.
         */
        UNIT_OF_PRODUCTION,
        /**
         * Immediate expensing.
         */
        IMMEDIATE
    }

    private final DepreciationMethod depreciationMethod;

    /**
     * Depreciation period in years (for straight-line).
     */
    private final int depreciationYears;

    /**
     * Declining balance rate (for declining balance method).
     */
    private final double decliningBalanceRate;

    // ============================================================================
    // INVESTMENT INCENTIVES
    // ============================================================================
    /**
     * Investment uplift rate per year (0-1).
     */
    private final double upliftRate;

    /**
     * Number of years for uplift.
     */
    private final int upliftYears;

    /**
     * Investment tax credit rate (0-1).
     */
    private final double investmentTaxCredit;

    /**
     * Whether R&amp;D expenses are deductible at enhanced rate.
     */
    private final boolean enhancedRdDeduction;

    /**
     * R&amp;D enhancement factor (e.g., 1.5 for 150% deduction).
     */
    private final double rdEnhancementFactor;

    // ============================================================================
    // COST RECOVERY (for PSC)
    // ============================================================================
    /**
     * Maximum cost recovery per period as fraction of revenue (0-1).
     */
    private final double costRecoveryLimit;

    /**
     * Profit oil/gas government share (0-1).
     */
    private final double profitShareGovernment;

    /**
     * Profit oil/gas contractor share (0-1).
     */
    private final double profitShareContractor;

    // ============================================================================
    // LOSS HANDLING
    // ============================================================================
    /**
     * Whether losses can be carried forward.
     */
    private final boolean lossCarryForward;

    /**
     * Maximum years for loss carry-forward (0 = unlimited).
     */
    private final int lossCarryForwardYears;

    /**
     * Interest rate on carried-forward losses (0-1).
     */
    private final double lossCarryForwardInterest;

    /**
     * Whether losses can be carried back.
     */
    private final boolean lossCarryBack;

    /**
     * Maximum years for loss carry-back.
     */
    private final int lossCarryBackYears;

    // ============================================================================
    // RING-FENCING
    // ============================================================================
    /**
     * Whether ring-fencing applies (losses cannot offset other fields).
     */
    private final boolean ringFenced;

    /**
     * Ring-fence level (FIELD, LICENSE, COMPANY).
     */
    public enum RingFenceLevel {

        /**
         * Each field is separate for tax purposes.
         */
        FIELD,
        /**
         * Each license is separate.
         */
        LICENSE,
        /**
         * Company-wide consolidation allowed.
         */
        COMPANY
    }

    private final RingFenceLevel ringFenceLevel;

    // ============================================================================
    // DECOMMISSIONING
    // ============================================================================
    /**
     * Whether decommissioning costs are tax deductible.
     */
    private final boolean decommissioningDeductible;

    /**
     * Whether decommissioning fund contributions are tax deductible.
     */
    private final boolean decommissioningFundDeductible;

    // ============================================================================
    // CONSTRUCTOR (via Builder)
    // ============================================================================
    private FiscalParameters(Builder builder) {
        this.countryCode = builder.countryCode;
        this.countryName = builder.countryName;
        this.description = builder.description;
        this.validFromYear = builder.validFromYear;
        this.fiscalSystemType = builder.fiscalSystemType;
        this.corporateTaxRate = builder.corporateTaxRate;
        this.resourceTaxRate = builder.resourceTaxRate;
        this.royaltyRate = builder.royaltyRate;
        this.windfallTaxRate = builder.windfallTaxRate;
        this.windfallTaxThreshold = builder.windfallTaxThreshold;
        this.stateParticipation = builder.stateParticipation;
        this.depreciationMethod = builder.depreciationMethod;
        this.depreciationYears = builder.depreciationYears;
        this.decliningBalanceRate = builder.decliningBalanceRate;
        this.upliftRate = builder.upliftRate;
        this.upliftYears = builder.upliftYears;
        this.investmentTaxCredit = builder.investmentTaxCredit;
        this.enhancedRdDeduction = builder.enhancedRdDeduction;
        this.rdEnhancementFactor = builder.rdEnhancementFactor;
        this.costRecoveryLimit = builder.costRecoveryLimit;
        this.profitShareGovernment = builder.profitShareGovernment;
        this.profitShareContractor = builder.profitShareContractor;
        this.lossCarryForward = builder.lossCarryForward;
        this.lossCarryForwardYears = builder.lossCarryForwardYears;
        this.lossCarryForwardInterest = builder.lossCarryForwardInterest;
        this.lossCarryBack = builder.lossCarryBack;
        this.lossCarryBackYears = builder.lossCarryBackYears;
        this.ringFenced = builder.ringFenced;
        this.ringFenceLevel = builder.ringFenceLevel;
        this.decommissioningDeductible = builder.decommissioningDeductible;
        this.decommissioningFundDeductible = builder.decommissioningFundDeductible;
    }

    // ============================================================================
    // STATIC FACTORY METHODS
    // ============================================================================
    public static Builder builder(String countryCode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // COMPUTED PROPERTIES
    // ============================================================================
    public double getTotalMarginalTaxRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalUpliftPercentage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPscSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasInvestmentIncentives() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // GETTERS
    // ============================================================================
    public String getCountryCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCountryName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getValidFromYear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FiscalSystemType getFiscalSystemType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCorporateTaxRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getResourceTaxRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRoyaltyRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWindfallTaxRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWindfallTaxThreshold() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStateParticipation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DepreciationMethod getDepreciationMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getDepreciationYears() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDecliningBalanceRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUpliftRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getUpliftYears() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInvestmentTaxCredit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEnhancedRdDeduction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRdEnhancementFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCostRecoveryLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProfitShareGovernment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProfitShareContractor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isLossCarryForward() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getLossCarryForwardYears() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLossCarryForwardInterest() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isLossCarryBack() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getLossCarryBackYears() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRingFenced() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RingFenceLevel getRingFenceLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDecommissioningDeductible() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDecommissioningFundDeductible() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // BUILDER
    // ============================================================================
    /**
     * Builder for FiscalParameters.
     */
    public static final class Builder {

        private String countryCode;

        private String countryName;

        private String description = "";

        private int validFromYear = 2024;

        private FiscalSystemType fiscalSystemType = FiscalSystemType.CONCESSIONARY;

        private double corporateTaxRate = 0.25;

        private double resourceTaxRate = 0.0;

        private double royaltyRate = 0.0;

        private double windfallTaxRate = 0.0;

        private double windfallTaxThreshold = 0.0;

        private double stateParticipation = 0.0;

        private DepreciationMethod depreciationMethod = DepreciationMethod.STRAIGHT_LINE;

        private int depreciationYears = 6;

        private double decliningBalanceRate = 0.25;

        private double upliftRate = 0.0;

        private int upliftYears = 0;

        private double investmentTaxCredit = 0.0;

        private boolean enhancedRdDeduction = false;

        private double rdEnhancementFactor = 1.0;

        private double costRecoveryLimit = 1.0;

        private double profitShareGovernment = 0.0;

        private double profitShareContractor = 1.0;

        private boolean lossCarryForward = true;

        // 0 = unlimited
        private int lossCarryForwardYears = 0;

        private double lossCarryForwardInterest = 0.0;

        private boolean lossCarryBack = false;

        private int lossCarryBackYears = 0;

        private boolean ringFenced = false;

        private RingFenceLevel ringFenceLevel = RingFenceLevel.COMPANY;

        private boolean decommissioningDeductible = true;

        private boolean decommissioningFundDeductible = false;

        private Builder(String countryCode) {
            this.countryCode = countryCode;
            this.countryName = countryCode;
        }

        public Builder countryName(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder description(String description) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder validFromYear(int year) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder fiscalSystemType(FiscalSystemType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder corporateTaxRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder resourceTaxRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder royaltyRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder windfallTax(double rate, double threshold) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder stateParticipation(double participation) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder depreciation(DepreciationMethod method, int years) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder depreciationYears(int years) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder decliningBalanceRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder uplift(double rate, int years) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder investmentTaxCredit(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder enhancedRdDeduction(double factor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder costRecoveryLimit(double limit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder profitSharing(double governmentShare, double contractorShare) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder lossCarryForward(int years, double interestRate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder lossCarryBack(int years) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder ringFenced(RingFenceLevel level) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder decommissioning(boolean deductible, boolean fundDeductible) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FiscalParameters build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
