package neqsim.process.fielddevelopment.screening;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Time-series emissions profile for a development concept.
 *
 * @author ESOL
 * @version 1.0
 */
public final class LifecycleEmissionsProfile implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final List<AnnualEmissions> annualEmissions;

    /**
     * Creates a lifecycle emissions profile.
     *
     * @param annualEmissions annual emissions records
     */
    public LifecycleEmissionsProfile(List<AnnualEmissions> annualEmissions) {
        if (annualEmissions == null) {
            this.annualEmissions = Collections.emptyList();
        } else {
            this.annualEmissions = Collections.unmodifiableList(new ArrayList<AnnualEmissions>(annualEmissions));
        }
    }

    public static LifecycleEmissionsProfile empty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<AnnualEmissions> getAnnualEmissions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalLifecycleEmissionsTonnes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeakAnnualEmissionsTonnes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAverageIntensityKgCO2PerBoe() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasData() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * One annual lifecycle-emissions record.
     */
    public static final class AnnualEmissions implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final int year;

        private final double production;

        private final double productionBoe;

        private final double loadFactor;

        private final double powerMw;

        private final String powerSource;

        private final double powerEmissionsTonnes;

        private final double flaringEmissionsTonnes;

        private final double fugitiveEmissionsTonnes;

        private final double ventedCo2Tonnes;

        private final double totalEmissionsTonnes;

        /**
         * Creates an annual emissions record.
         *
         * @param year calendar year
         * @param production annual production in the source profile unit
         * @param productionBoe annual production in boe
         * @param loadFactor production load factor from zero to one
         * @param powerMw average power demand in MW
         * @param powerSource power source description
         * @param powerEmissionsTonnes power emissions in tonnes CO2e
         * @param flaringEmissionsTonnes flaring emissions in tonnes CO2e
         * @param fugitiveEmissionsTonnes fugitive emissions in tonnes CO2e
         * @param ventedCo2Tonnes vented CO2 in tonnes
         */
        public AnnualEmissions(int year, double production, double productionBoe, double loadFactor, double powerMw, String powerSource, double powerEmissionsTonnes, double flaringEmissionsTonnes, double fugitiveEmissionsTonnes, double ventedCo2Tonnes) {
            this.year = year;
            this.production = production;
            this.productionBoe = productionBoe;
            this.loadFactor = loadFactor;
            this.powerMw = powerMw;
            this.powerSource = powerSource == null ? "UNKNOWN" : powerSource;
            this.powerEmissionsTonnes = powerEmissionsTonnes;
            this.flaringEmissionsTonnes = flaringEmissionsTonnes;
            this.fugitiveEmissionsTonnes = fugitiveEmissionsTonnes;
            this.ventedCo2Tonnes = ventedCo2Tonnes;
            this.totalEmissionsTonnes = powerEmissionsTonnes + flaringEmissionsTonnes + fugitiveEmissionsTonnes + ventedCo2Tonnes;
        }

        public int getYear() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getProduction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getProductionBoe() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLoadFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPowerMw() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getPowerSource() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPowerEmissionsTonnes() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFlaringEmissionsTonnes() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFugitiveEmissionsTonnes() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getVentedCo2Tonnes() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalEmissionsTonnes() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getIntensityKgCO2PerBoe() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
