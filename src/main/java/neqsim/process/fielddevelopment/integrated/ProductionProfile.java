package neqsim.process.fielddevelopment.integrated;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * A time-marched production profile produced by {@link IntegratedProductionModel#runProfile}.
 *
 * <p>
 * Each profile point captures the field rate, revenue, energy and emission rates, and the average reservoir pressure at
 * a point in time. Aggregate cumulative production and revenue over the horizon are also stored. The profile is the
 * natural input for field-economics (NPV/IRR) and emissions reporting.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see IntegratedProductionModel#runProfile(double, double)
 */
public class ProductionProfile implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * A single point on a production profile.
     *
     * @author NeqSim
     * @version 1.0
     */
    public static class Point implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double timeYears;

        private final double rateSm3PerDay;

        private final double revenuePerDay;

        private final double energyKWhPerDay;

        private final double emissionsKgPerDay;

        private final double reservoirPressureBara;

        /**
         * Creates a profile point.
         *
         * @param timeYears time in years
         * @param rateSm3PerDay field rate in Sm3/day
         * @param revenuePerDay revenue in currency per day
         * @param energyKWhPerDay energy in kWh per day
         * @param emissionsKgPerDay emissions in kg CO2 per day
         * @param reservoirPressureBara average reservoir pressure in bara
         */
        public Point(double timeYears, double rateSm3PerDay, double revenuePerDay, double energyKWhPerDay, double emissionsKgPerDay, double reservoirPressureBara) {
            this.timeYears = timeYears;
            this.rateSm3PerDay = rateSm3PerDay;
            this.revenuePerDay = revenuePerDay;
            this.energyKWhPerDay = energyKWhPerDay;
            this.emissionsKgPerDay = emissionsKgPerDay;
            this.reservoirPressureBara = reservoirPressureBara;
        }

        public double getTimeYears() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRateSm3PerDay() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRevenuePerDay() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEnergyKWhPerDay() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEmissionsKgPerDay() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getReservoirPressureBara() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private final List<Point> points = new ArrayList<Point>();

    // Sm3
    private double cumulativeProduction;

    // currency
    private double cumulativeRevenue;

    public void add(double timeYears, double rateSm3PerDay, double revenuePerDay, double energyKWhPerDay, double emissionsKgPerDay, double reservoirPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Point> getPoints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCumulativeProduction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCumulativeProduction(double cumulativeProduction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCumulativeRevenue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCumulativeRevenue(double cumulativeRevenue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeakRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
