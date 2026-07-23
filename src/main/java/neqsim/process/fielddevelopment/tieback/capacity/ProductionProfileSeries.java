package neqsim.process.fielddevelopment.tieback.capacity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ordered production profile for host base production or satellite production.
 *
 * <p>
 * The planner aligns profiles by calendar year when possible and otherwise by list index. This keeps screening
 * workflows compact while still allowing explicit year-by-year scheduling.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class ProductionProfileSeries implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Profile name used in reporting.
     */
    private final String name;

    /**
     * Ordered list of production loads.
     */
    private final List<ProductionLoad> loads = new ArrayList<ProductionLoad>();

    /**
     * Creates an empty production profile.
     *
     * @param name profile name used in reports
     */
    public ProductionProfileSeries(String name) {
        this.name = name == null || name.trim().isEmpty() ? "production profile" : name;
    }

    public static ProductionProfileSeries fromGasRates(String name, int startYear, double[] gasRatesMSm3d) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProductionProfileSeries fromOilRates(String name, int startYear, double[] oilRatesBopd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionProfileSeries add(ProductionLoad load) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionProfileSeries addPeriod(int year, double gasRateMSm3d, double oilRateBopd, double waterRateM3d, double liquidRateM3d) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionProfileSeries addPeriod(String periodName, int year, double gasRateMSm3d, double oilRateBopd, double waterRateM3d, double liquidRateM3d) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int size() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEmpty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getLoad(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getLoadByYear(int year) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getLoadByYearOrIndex(int year, int index, String fallbackPeriodName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProductionLoad> getLoads() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
