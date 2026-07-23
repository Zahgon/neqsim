package neqsim.process.fielddevelopment.concept;

import java.io.Serializable;

/**
 * Probabilistic assumption bundle for a development-case template.
 *
 * <p>
 * The bundle keeps the most common screening uncertainties directly attached to a concept template: resource, CAPEX,
 * schedule, commodity price, and production-factor ranges. These values can be used by notebooks, reports, or a
 * sensitivity engine without recreating assumptions outside the model.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class DevelopmentCaseUncertainty implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final UncertaintyRange resource;

    private final UncertaintyRange capex;

    private final UncertaintyRange scheduleMonths;

    private final UncertaintyRange price;

    private final UncertaintyRange productionFactor;

    /**
     * Creates an uncertainty bundle.
     *
     * @param resource resource range
     * @param capex CAPEX range
     * @param scheduleMonths schedule range in months
     * @param price price range
     * @param productionFactor production-factor range
     */
    private DevelopmentCaseUncertainty(UncertaintyRange resource, UncertaintyRange capex, UncertaintyRange scheduleMonths, UncertaintyRange price, UncertaintyRange productionFactor) {
        this.resource = resource;
        this.capex = capex;
        this.scheduleMonths = scheduleMonths;
        this.price = price;
        this.productionFactor = productionFactor;
    }

    public static DevelopmentCaseUncertainty empty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UncertaintyRange getResource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UncertaintyRange getCapex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UncertaintyRange getScheduleMonths() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UncertaintyRange getPrice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UncertaintyRange getProductionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for uncertainty bundles.
     */
    public static final class Builder {

        private UncertaintyRange resource = UncertaintyRange.deterministic("Resource", "-", 0.0);

        private UncertaintyRange capex = UncertaintyRange.deterministic("CAPEX", "MUSD", 0.0);

        private UncertaintyRange scheduleMonths = UncertaintyRange.deterministic("Schedule", "months", 0.0);

        private UncertaintyRange price = UncertaintyRange.deterministic("Price", "USD/unit", 0.0);

        private UncertaintyRange productionFactor = UncertaintyRange.deterministic("Production factor", "-", 1.0);

        public Builder resource(UncertaintyRange resource) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder capex(UncertaintyRange capex) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder scheduleMonths(UncertaintyRange scheduleMonths) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder price(UncertaintyRange price) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder productionFactor(UncertaintyRange productionFactor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DevelopmentCaseUncertainty build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
