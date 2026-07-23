package neqsim.process.fielddevelopment.economics;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Full-lifecycle cash flow engine for field development economics.
 *
 * <p>
 * This class generates year-by-year cash flow projections for oil and gas field developments, incorporating:
 * </p>
 * <ul>
 * <li><b>Revenue</b>: From oil, gas, and NGL sales</li>
 * <li><b>CAPEX</b>: Capital expenditures with depreciation schedules</li>
 * <li><b>OPEX</b>: Operating expenditures (fixed and variable)</li>
 * <li><b>Taxes</b>: Country-specific tax models via {@link TaxModel} interface</li>
 * <li><b>Tariffs</b>: Transport and processing tariffs</li>
 * </ul>
 *
 * <h2>Key Metrics</h2>
 * <p>
 * The engine calculates standard project economics:
 * </p>
 * <ul>
 * <li><b>NPV</b>: Net Present Value at specified discount rate</li>
 * <li><b>IRR</b>: Internal Rate of Return</li>
 * <li><b>Payback</b>: Time to recover initial investment</li>
 * <li><b>Breakeven</b>: Oil/gas price for zero NPV</li>
 * </ul>
 *
 * <h2>Tax Model Support</h2>
 * <p>
 * The engine supports any country's fiscal regime via the {@link TaxModel} interface:
 * </p>
 *
 * <pre>{@code
 * // Use Norwegian tax model (default)
 * CashFlowEngine engine = new CashFlowEngine();
 *
 * // Use any country from the registry
 * engine.setTaxModel(TaxModelRegistry.createModel("BR-PSA")); // Brazil Pre-Salt
 * engine.setTaxModel(TaxModelRegistry.createModel("UK")); // UK Continental Shelf
 * engine.setTaxModel(TaxModelRegistry.createModel("US-GOM")); // Gulf of Mexico
 * }</pre>
 *
 * <h2>Example Usage</h2>
 *
 * <pre>{@code
 * // Create engine with Brazilian tax model
 * CashFlowEngine engine = new CashFlowEngine("BR");
 *
 * // Set project parameters
 * engine.setCapex(800, 2025); // 800 MUSD in 2025
 * engine.setOpexPercentOfCapex(0.04); // 4% of CAPEX per year
 *
 * // Set price assumptions
 * engine.setOilPrice(75.0); // USD/bbl
 * engine.setGasPrice(0.25); // USD/Sm3
 *
 * // Add production profile
 * engine.addAnnualProduction(2026, 0, 5.0e6, 0); // 5 MSm3 gas in 2026
 * engine.addAnnualProduction(2027, 0, 10.0e6, 0); // 10 MSm3 gas in 2027
 * // ... more years
 *
 * // Calculate cash flow
 * CashFlowResult result = engine.calculate(0.08); // 8% discount rate
 *
 * // Results
 * System.out.println("NPV: " + result.getNpv() + " MUSD");
 * System.out.println("IRR: " + result.getIrr() * 100 + "%");
 * System.out.println("Payback: " + result.getPaybackYears() + " years");
 * }</pre>
 *
 * @author ESOL
 * @version 1.1
 * @see TaxModel
 * @see TaxModelRegistry
 * @see GenericTaxModel
 * @see NorwegianTaxModel
 */
public class CashFlowEngine implements Serializable {

    private static final long serialVersionUID = 1001L;

    // ============================================================================
    // DEFAULT CONSTANTS
    // ============================================================================
    /**
     * Default discount rate (8%).
     */
    public static final double DEFAULT_DISCOUNT_RATE = 0.08;

    /**
     * Default OPEX as percentage of CAPEX (4%).
     */
    public static final double DEFAULT_OPEX_PERCENT = 0.04;

    /**
     * Days per year for conversions.
     */
    private static final double DAYS_PER_YEAR = 365.25;

    // ============================================================================
    // INSTANCE VARIABLES - TAX MODEL
    // ============================================================================
    /**
     * Tax model for calculating country-specific taxes.
     */
    private TaxModel taxModel;

    // ============================================================================
    // INSTANCE VARIABLES - PRICES
    // ============================================================================
    /**
     * Oil price in USD per barrel.
     */
    private double oilPriceUsdPerBbl = 75.0;

    /**
     * Gas price in USD per Sm3.
     */
    private double gasPriceUsdPerSm3 = 0.25;

    /**
     * NGL price in USD per barrel.
     */
    private double nglPriceUsdPerBbl = 40.0;

    /**
     * Gas transport tariff in USD per Sm3.
     */
    private double gasTariffUsdPerSm3 = 0.02;

    /**
     * Oil transport tariff in USD per barrel.
     */
    private double oilTariffUsdPerBbl = 2.0;

    // ============================================================================
    // INSTANCE VARIABLES - CAPEX
    // ============================================================================
    /**
     * CAPEX by year (year to amount in MUSD).
     */
    private Map<Integer, Double> capexByYear = new LinkedHashMap<Integer, Double>();

    /**
     * Total CAPEX for depreciation calculation.
     */
    private double totalCapex = 0.0;

    // ============================================================================
    // INSTANCE VARIABLES - OPEX
    // ============================================================================
    /**
     * OPEX as percentage of total CAPEX per year.
     */
    private double opexPercentOfCapex = DEFAULT_OPEX_PERCENT;

    /**
     * Fixed OPEX per year (MUSD).
     */
    private double fixedOpexPerYear = 0.0;

    /**
     * Variable OPEX per barrel of oil equivalent (USD/boe).
     */
    private double variableOpexPerBoe = 0.0;

    // ============================================================================
    // INSTANCE VARIABLES - PRODUCTION
    // ============================================================================
    /**
     * Annual oil production by year (year to barrels).
     */
    private Map<Integer, Double> oilProductionByYear = new LinkedHashMap<Integer, Double>();

    /**
     * Annual gas production by year (year to Sm3).
     */
    private Map<Integer, Double> gasProductionByYear = new LinkedHashMap<Integer, Double>();

    /**
     * Annual NGL production by year (year to barrels).
     */
    private Map<Integer, Double> nglProductionByYear = new LinkedHashMap<Integer, Double>();

    // ============================================================================
    // INSTANCE VARIABLES - PROJECT TIMING
    // ============================================================================
    /**
     * First year of project (for analysis purposes).
     */
    private int firstYear = 0;

    /**
     * Last year of project.
     */
    private int lastYear = 0;

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    /**
     * Creates a new cash flow engine with default Norwegian tax model.
     */
    public CashFlowEngine() {
        this.taxModel = TaxModelRegistry.createModel("NO");
    }

    /**
     * Creates a new cash flow engine with specified country code.
     *
     * @param countryCode country code (e.g., "NO", "UK", "BR", "US-GOM")
     * @throws IllegalArgumentException if country code is not registered
     */
    public CashFlowEngine(String countryCode) {
        this.taxModel = TaxModelRegistry.createModel(countryCode);
    }

    /**
     * Creates a new cash flow engine with specified tax model.
     *
     * @param taxModel tax model to use for calculations
     */
    public CashFlowEngine(TaxModel taxModel) {
        this.taxModel = taxModel != null ? taxModel : TaxModelRegistry.createModel("NO");
    }

    /**
     * Creates a new cash flow engine with legacy Norwegian tax model.
     *
     * @param taxModel Norwegian tax model to use for calculations
     * @deprecated Use {@link #CashFlowEngine(TaxModel)} or {@link #CashFlowEngine(String)} instead
     */
    @Deprecated
    public CashFlowEngine(NorwegianTaxModel taxModel) {
        this.taxModel = taxModel != null ? taxModel : TaxModelRegistry.createModel("NO");
    }

    // ============================================================================
    // CAPEX METHODS
    // ============================================================================
    public void setCapex(double capexMusd, int year) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addCapex(double capexMusd, int year) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCapexSchedule(Map<Integer, Double> capexSchedule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // OPEX METHODS
    // ============================================================================
    public void setOpexPercentOfCapex(double percentage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFixedOpexPerYear(double fixedOpexMusd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVariableOpexPerBoe(double opexPerBoe) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // PRICE METHODS
    // ============================================================================
    public void setOilPrice(double priceUsdPerBbl) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasPrice(double priceUsdPerSm3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNglPrice(double priceUsdPerBbl) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasTariff(double tariffUsdPerSm3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilTariff(double tariffUsdPerBbl) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // PRODUCTION METHODS
    // ============================================================================
    public void addAnnualProduction(int year, double oilBbl, double gasSm3, double nglBbl) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProductionProfile(Map<Integer, Double> oilByYear, Map<Integer, Double> gasByYear, Map<Integer, Double> nglByYear) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // CALCULATION METHODS
    // ============================================================================
    public CashFlowResult calculate(double discountRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateNPV(double discountRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateBreakevenOilPrice(double discountRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateBreakevenGasPrice(double discountRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // PRIVATE HELPER METHODS
    // ============================================================================
    private void updateProjectYears() {
        int minYear = Integer.MAX_VALUE;
        int maxYear = Integer.MIN_VALUE;
        for (Integer year : capexByYear.keySet()) {
            minYear = Math.min(minYear, year);
            maxYear = Math.max(maxYear, year);
        }
        for (Integer year : oilProductionByYear.keySet()) {
            minYear = Math.min(minYear, year);
            maxYear = Math.max(maxYear, year);
        }
        for (Integer year : gasProductionByYear.keySet()) {
            minYear = Math.min(minYear, year);
            maxYear = Math.max(maxYear, year);
        }
        for (Integer year : nglProductionByYear.keySet()) {
            minYear = Math.min(minYear, year);
            maxYear = Math.max(maxYear, year);
        }
        if (minYear != Integer.MAX_VALUE) {
            firstYear = minYear;
        }
        if (maxYear != Integer.MIN_VALUE) {
            lastYear = maxYear;
        }
    }

    private double getOrDefault(Map<Integer, Double> map, Integer key, double defaultValue) {
        Double value = map.get(key);
        return value != null ? value : defaultValue;
    }

    private double calculateDepreciation(int year) {
        double totalDepreciation = 0.0;
        int depreciationYears = taxModel.getParameters().getDepreciationYears();
        for (Map.Entry<Integer, Double> entry : capexByYear.entrySet()) {
            int capexYear = entry.getKey();
            double capex = entry.getValue();
            int depYear = year - capexYear + 1;
            if (depYear >= 1 && depYear <= depreciationYears) {
                totalDepreciation += taxModel.calculateDepreciation(capex, depYear);
            }
        }
        return totalDepreciation;
    }

    private double calculateUplift(int year) {
        double totalUplift = 0.0;
        int upliftYears = taxModel.getParameters().getUpliftYears();
        for (Map.Entry<Integer, Double> entry : capexByYear.entrySet()) {
            int capexYear = entry.getKey();
            double capex = entry.getValue();
            int upliftYear = year - capexYear + 1;
            if (upliftYear >= 1 && upliftYear <= upliftYears) {
                totalUplift += taxModel.calculateUplift(capex, upliftYear);
            }
        }
        return totalUplift;
    }

    private double calculateIRR(List<AnnualCashFlow> cashFlows) {
        // Newton-Raphson method for IRR
        // Initial guess
        double irr = 0.1;
        double tolerance = 0.0001;
        int maxIterations = 100;
        for (int i = 0; i < maxIterations; i++) {
            double npv = 0.0;
            double npvDerivative = 0.0;
            for (int j = 0; j < cashFlows.size(); j++) {
                double cf = cashFlows.get(j).getAfterTaxCashFlow();
                int year = j + 1;
                double factor = Math.pow(1.0 + irr, year);
                npv += cf / factor;
                npvDerivative -= year * cf / (factor * (1.0 + irr));
            }
            if (Math.abs(npvDerivative) < 1e-10) {
                break;
            }
            double newIrr = irr - npv / npvDerivative;
            if (Math.abs(newIrr - irr) < tolerance) {
                return newIrr;
            }
            irr = newIrr;
            // Bound the IRR
            if (irr < -0.99) {
                irr = -0.99;
            }
            if (irr > 10.0) {
                irr = 10.0;
            }
        }
        return irr;
    }

    // ============================================================================
    // GETTERS AND SETTERS
    // ============================================================================
    public TaxModel getTaxModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTaxModel(TaxModel taxModel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTaxModel(String countryCode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCountryCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCountryName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalCapex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilPrice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasPrice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNglPrice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasTariff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilTariff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOpexPercentOfCapex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFixedOpexPerYear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVariableOpexPerBoe() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> getCapexSchedule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> getOilProductionProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> getGasProductionProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> getNglProductionProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getFirstYear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getLastYear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CashFlowEngine copy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Copies a tax model configuration while resetting accumulated calculation state.
     *
     * @param source tax model to copy
     * @return copied tax model
     */
    private TaxModel copyTaxModel(TaxModel source) {
        if (source instanceof NorwegianTaxModel) {
            NorwegianTaxModel norwegian = (NorwegianTaxModel) source;
            NorwegianTaxModel copy = new NorwegianTaxModel(norwegian.getCorporateTaxRate(), norwegian.getPetroleumTaxRate());
            copy.setUpliftRate(norwegian.getUpliftRate());
            copy.setUpliftYears(norwegian.getUpliftYears());
            copy.setDepreciationYears(norwegian.getDepreciationYears());
            return copy;
        }
        return TaxModelRegistry.createModel(source.getCountryCode());
    }

    // ============================================================================
    // INNER CLASS - ANNUAL CASH FLOW
    // ============================================================================
    /**
     * Represents cash flow for a single year.
     */
    public static final class AnnualCashFlow implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final int year;

        private final double grossRevenue;

        private final double tariff;

        private final double netRevenue;

        private final double capex;

        private final double opex;

        private final double depreciation;

        private final double uplift;

        private final double corporateTax;

        private final double petroleumTax;

        private final double totalTax;

        private final double preTaxCashFlow;

        private final double afterTaxCashFlow;

        private final double cumulativeCashFlow;

        private final double discountedCashFlow;

        /**
         * Creates a new annual cash flow record.
         *
         * @param year the year
         * @param grossRevenue gross revenue (MUSD)
         * @param tariff tariff costs (MUSD)
         * @param netRevenue net revenue after tariff (MUSD)
         * @param capex capital expenditure (MUSD)
         * @param opex operating expenditure (MUSD)
         * @param depreciation depreciation deduction (MUSD)
         * @param uplift uplift deduction (MUSD)
         * @param corporateTax corporate tax (MUSD)
         * @param petroleumTax petroleum tax (MUSD)
         * @param totalTax total tax (MUSD)
         * @param preTaxCashFlow pre-tax cash flow (MUSD)
         * @param afterTaxCashFlow after-tax cash flow (MUSD)
         * @param cumulativeCashFlow cumulative cash flow (MUSD)
         * @param discountedCashFlow discounted cash flow (MUSD)
         */
        public AnnualCashFlow(int year, double grossRevenue, double tariff, double netRevenue, double capex, double opex, double depreciation, double uplift, double corporateTax, double petroleumTax, double totalTax, double preTaxCashFlow, double afterTaxCashFlow, double cumulativeCashFlow, double discountedCashFlow) {
            this.year = year;
            this.grossRevenue = grossRevenue;
            this.tariff = tariff;
            this.netRevenue = netRevenue;
            this.capex = capex;
            this.opex = opex;
            this.depreciation = depreciation;
            this.uplift = uplift;
            this.corporateTax = corporateTax;
            this.petroleumTax = petroleumTax;
            this.totalTax = totalTax;
            this.preTaxCashFlow = preTaxCashFlow;
            this.afterTaxCashFlow = afterTaxCashFlow;
            this.cumulativeCashFlow = cumulativeCashFlow;
            this.discountedCashFlow = discountedCashFlow;
        }

        public int getYear() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getGrossRevenue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTariff() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNetRevenue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCapex() {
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

        public double getCorporateTax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPetroleumTax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalTax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPreTaxCashFlow() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getAfterTaxCashFlow() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCumulativeCashFlow() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDiscountedCashFlow() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // ============================================================================
    // INNER CLASS - CASH FLOW RESULT
    // ============================================================================
    /**
     * Complete result of cash flow calculation.
     */
    public static final class CashFlowResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final List<AnnualCashFlow> annualCashFlows;

        private final double npv;

        private final double irr;

        private final double paybackYears;

        private final double discountRate;

        private final double totalCapex;

        private final int firstYear;

        private final int lastYear;

        /**
         * Creates a new cash flow result.
         *
         * @param annualCashFlows list of annual cash flows
         * @param npv net present value (MUSD)
         * @param irr internal rate of return
         * @param paybackYears payback period in years
         * @param discountRate discount rate used
         * @param totalCapex total capital expenditure (MUSD)
         * @param firstYear first year of project
         * @param lastYear last year of project
         */
        public CashFlowResult(List<AnnualCashFlow> annualCashFlows, double npv, double irr, double paybackYears, double discountRate, double totalCapex, int firstYear, int lastYear) {
            this.annualCashFlows = Collections.unmodifiableList(new ArrayList<AnnualCashFlow>(annualCashFlows));
            this.npv = npv;
            this.irr = irr;
            this.paybackYears = paybackYears;
            this.discountRate = discountRate;
            this.totalCapex = totalCapex;
            this.firstYear = firstYear;
            this.lastYear = lastYear;
        }

        public List<AnnualCashFlow> getAnnualCashFlows() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNpv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getIrr() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPaybackYears() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDiscountRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalCapex() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalRevenue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalTax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getProjectDuration() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getSummary() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toMarkdownTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
