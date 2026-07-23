package neqsim.process.equipment.powergeneration.gasturbine;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Late-life retrofit study: compares the operating cost and CO2 emissions of a baseline gas turbine fleet against a
 * proposed replacement fleet over a multi-year operating profile, and computes net present value (NPV), cumulative CO2
 * avoided, and simple payback.
 *
 * <p>
 * Typical use: a platform currently operates two large aero-derivative turbines (e.g. 40+ MW) that are running far
 * below their design load because production has declined. This study quantifies the savings from replacing them with
 * smaller industrial turbines that match the actual load profile, including CO2 tax escalation.
 * </p>
 *
 * <p>
 * Inputs are deliberately framed in generic engineering terms — no operator, asset, or vendor names appear in this
 * class.
 * </p>
 *
 * @author neqsim
 * @version $Id: $Id
 */
public class LateLifeRetrofitStudy implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(LateLifeRetrofitStudy.class);

    private final List<GasTurbineUnit> baselineFleet;

    private final List<GasTurbineUnit> retrofitFleet;

    private final double[] demandProfileMW;

    private final int startYear;

    private final CO2TaxSchedule co2TaxSchedule;

    private double fuelPriceNOKPerKg;

    private double discountRate = 0.08;

    private double retrofitCapexMNOK = 0.0;

    private double annualOperatingHours = 8000.0;

    /**
     * Construct a study.
     *
     * @param baselineFleet existing turbines (each with spec/ambient/degradation)
     * @param retrofitFleet replacement turbines
     * @param demandProfileMW year-by-year average demanded power [MW]
     * @param startYear calendar year of the first demand entry
     * @param co2TaxSchedule CO2 cost schedule
     * @param fuelPriceNOKPerKg fuel price [NOK/kg]
     */
    public LateLifeRetrofitStudy(List<GasTurbineUnit> baselineFleet, List<GasTurbineUnit> retrofitFleet, double[] demandProfileMW, int startYear, CO2TaxSchedule co2TaxSchedule, double fuelPriceNOKPerKg) {
        this.baselineFleet = new ArrayList<GasTurbineUnit>(baselineFleet);
        this.retrofitFleet = new ArrayList<GasTurbineUnit>(retrofitFleet);
        this.demandProfileMW = demandProfileMW.clone();
        this.startYear = startYear;
        this.co2TaxSchedule = co2TaxSchedule;
        this.fuelPriceNOKPerKg = fuelPriceNOKPerKg;
    }

    public void setDiscountRate(double discountRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRetrofitCapexMNOK(double retrofitCapexMNOK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAnnualOperatingHours(double annualOperatingHours) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RetrofitResult run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Per-year result.
     */
    public static class YearResult implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Calendar year.
         */
        public int year;

        /**
         * Demanded power [MW].
         */
        public double demandedPowerMW;

        /**
         * Effective CO2 cost [NOK/tonne].
         */
        public double co2CostNOKPerTonne;

        /**
         * Baseline dispatch feasibility.
         */
        public boolean baselineFeasible;

        /**
         * Retrofit dispatch feasibility.
         */
        public boolean retrofitFeasible;

        /**
         * Baseline annual fuel [kg/yr].
         */
        public double baselineFuelKgPerYr;

        /**
         * Baseline annual CO2 [tonne/yr].
         */
        public double baselineCO2TonneYr;

        /**
         * Baseline annual operating cost [MNOK/yr].
         */
        public double baselineCostMNOK;

        /**
         * Retrofit annual fuel [kg/yr].
         */
        public double retrofitFuelKgPerYr;

        /**
         * Retrofit annual CO2 [tonne/yr].
         */
        public double retrofitCO2TonneYr;

        /**
         * Retrofit annual operating cost [MNOK/yr].
         */
        public double retrofitCostMNOK;

        /**
         * Annual savings [MNOK/yr].
         */
        public double savingsMNOK;

        /**
         * Annual CO2 avoided [tonne/yr].
         */
        public double co2AvoidedTonne;
    }

    /**
     * Overall retrofit result.
     */
    public static class RetrofitResult implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * First year of the profile.
         */
        public int startYear;

        /**
         * Discount rate used.
         */
        public double discountRate;

        /**
         * Retrofit CAPEX [MNOK].
         */
        public double retrofitCapexMNOK;

        /**
         * Year-by-year results.
         */
        public List<YearResult> years = new ArrayList<YearResult>();

        /**
         * Total CO2 avoided over the profile [tonne].
         */
        public double totalCO2AvoidedTonne;

        /**
         * Undiscounted lifetime savings [MNOK].
         */
        public double totalUndiscountedSavingsMNOK;

        /**
         * NPV of (savings − capex) [MNOK].
         */
        public double npvMNOK;

        /**
         * First year with cumulative cash flow ≥ 0; −1 if no payback.
         */
        public int simplePaybackYear;

        public Map<String, Object> toSummary() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
