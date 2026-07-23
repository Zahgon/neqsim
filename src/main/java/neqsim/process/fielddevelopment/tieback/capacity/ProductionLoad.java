package neqsim.process.fielddevelopment.tieback.capacity;

import java.io.Serializable;

/**
 * Immutable production load for one planning period in a host tie-in study.
 *
 * <p>
 * Rates are average daily rates for the period. Volumes are calculated by multiplying rates by the period length in
 * days. Oil is reported in stock-tank barrels per day, while liquid capacity checks use cubic metres per day; if an
 * explicit total-liquid rate is not provided, oil is converted to cubic metres and added to water.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class ProductionLoad implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Conversion factor from stock-tank barrel to cubic metre.
     */
    public static final double BARREL_TO_M3 = 0.158987294928;

    /**
     * Period label used in reports.
     */
    private final String periodName;

    /**
     * Calendar year for discounting and profile alignment.
     */
    private final int year;

    /**
     * Average gas rate in million standard cubic metres per day.
     */
    private final double gasRateMSm3d;

    /**
     * Average oil rate in stock-tank barrels per day.
     */
    private final double oilRateBopd;

    /**
     * Average produced-water rate in cubic metres per day.
     */
    private final double waterRateM3d;

    /**
     * Explicit total-liquid rate in cubic metres per day, or zero to infer from oil and water.
     */
    private final double liquidRateM3d;

    /**
     * Length of the planning period in days.
     */
    private final double periodLengthDays;

    /**
     * Gas value in USD per million standard cubic metre.
     */
    private final double gasValueUsdPerMSm3;

    /**
     * Oil value in USD per stock-tank barrel.
     */
    private final double oilValueUsdPerBbl;

    /**
     * Water value in USD per cubic metre, often negative for handling cost.
     */
    private final double waterValueUsdPerM3;

    /**
     * Liquid value in USD per cubic metre for explicit total-liquid streams.
     */
    private final double liquidValueUsdPerM3;

    /**
     * Creates a production load with a default period name and one-year length.
     *
     * @param year calendar year for the period
     * @param gasRateMSm3d average gas rate in MSm3/d
     * @param oilRateBopd average oil rate in bbl/d
     * @param waterRateM3d average water rate in m3/d
     * @param liquidRateM3d explicit total-liquid rate in m3/d, or zero to infer from oil and water
     */
    public ProductionLoad(int year, double gasRateMSm3d, double oilRateBopd, double waterRateM3d, double liquidRateM3d) {
        this("Y" + year, year, gasRateMSm3d, oilRateBopd, waterRateM3d, liquidRateM3d, 365.0, 0.0, 0.0, 0.0, 0.0);
    }

    /**
     * Creates a production load with a named period and one-year length.
     *
     * @param periodName display name for the period
     * @param year calendar year for the period
     * @param gasRateMSm3d average gas rate in MSm3/d
     * @param oilRateBopd average oil rate in bbl/d
     * @param waterRateM3d average water rate in m3/d
     * @param liquidRateM3d explicit total-liquid rate in m3/d, or zero to infer from oil and water
     */
    public ProductionLoad(String periodName, int year, double gasRateMSm3d, double oilRateBopd, double waterRateM3d, double liquidRateM3d) {
        this(periodName, year, gasRateMSm3d, oilRateBopd, waterRateM3d, liquidRateM3d, 365.0, 0.0, 0.0, 0.0, 0.0);
    }

    /**
     * Creates a fully specified production load.
     *
     * @param periodName display name for the period
     * @param year calendar year for the period
     * @param gasRateMSm3d average gas rate in MSm3/d
     * @param oilRateBopd average oil rate in bbl/d
     * @param waterRateM3d average water rate in m3/d
     * @param liquidRateM3d explicit total-liquid rate in m3/d, or zero to infer from oil and water
     * @param periodLengthDays number of days represented by the period
     * @param gasValueUsdPerMSm3 gas value in USD/MSm3
     * @param oilValueUsdPerBbl oil value in USD/bbl
     * @param waterValueUsdPerM3 water value in USD/m3
     * @param liquidValueUsdPerM3 liquid value in USD/m3
     */
    public ProductionLoad(String periodName, int year, double gasRateMSm3d, double oilRateBopd, double waterRateM3d, double liquidRateM3d, double periodLengthDays, double gasValueUsdPerMSm3, double oilValueUsdPerBbl, double waterValueUsdPerM3, double liquidValueUsdPerM3) {
        this.periodName = periodName == null || periodName.trim().isEmpty() ? "Y" + year : periodName;
        this.year = year;
        this.gasRateMSm3d = Math.max(0.0, gasRateMSm3d);
        this.oilRateBopd = Math.max(0.0, oilRateBopd);
        this.waterRateM3d = Math.max(0.0, waterRateM3d);
        this.liquidRateM3d = Math.max(0.0, liquidRateM3d);
        this.periodLengthDays = Math.max(0.0, periodLengthDays);
        this.gasValueUsdPerMSm3 = gasValueUsdPerMSm3;
        this.oilValueUsdPerBbl = oilValueUsdPerBbl;
        this.waterValueUsdPerM3 = waterValueUsdPerM3;
        this.liquidValueUsdPerM3 = liquidValueUsdPerM3;
    }

    public static ProductionLoad zero(int year, String periodName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPeriodName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getYear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasRateMSm3d() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilRateBopd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterRateM3d() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidRateM3d() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalLiquidRateM3d() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeriodLengthDays() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasValueUsdPerMSm3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilValueUsdPerBbl() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterValueUsdPerM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidValueUsdPerM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasVolumeMSm3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilVolumeBbl() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterVolumeM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidVolumeM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDailyValueUsd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeriodValueUsd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isZero() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad withPeriod(String newPeriodName, int newYear) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad withCommodityValues(double gasUsdPerMSm3, double oilUsdPerBbl, double waterUsdPerM3, double liquidUsdPerM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad withPeriodLengthDays(double newPeriodLengthDays) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad scale(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad plus(ProductionLoad other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad subtractNonNegative(ProductionLoad other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Combines explicit liquid rates when either load uses them.
     *
     * @param first first load
     * @param second second load
     * @return combined explicit total-liquid rate or zero when both loads infer liquid rate
     */
    private static double combineLiquidRates(ProductionLoad first, ProductionLoad second) {
        if (first.liquidRateM3d > 0.0 || second.liquidRateM3d > 0.0) {
            return first.getTotalLiquidRateM3d() + second.getTotalLiquidRateM3d();
        }
        return 0.0;
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
