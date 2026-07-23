package neqsim.process.fielddevelopment.concept;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import neqsim.process.fielddevelopment.economics.CashFlowEngine;
import neqsim.process.fielddevelopment.facility.FacilityConfig;
import neqsim.process.fielddevelopment.screening.LifecycleEmissionsProfile;

/**
 * Standardized field-development case template for concept comparison.
 *
 * <p>
 * The template bundles the concept definition, generated facility configuration, CAPEX breakdown, production profile,
 * emissions, schedule, and screening economics into one comparable object.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class DevelopmentCaseTemplate implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final String name;

    private final String caseType;

    private final FieldConcept concept;

    private final FacilityConfig facilityConfig;

    private final Map<String, Double> capexBreakdownMusd;

    private final Map<Integer, Double> productionProfile;

    private final double annualOpexMusd;

    private final double powerMw;

    private final double annualEmissionsTonnes;

    private final int firstProductionYear;

    private final int developmentDurationMonths;

    private final CashFlowEngine.CashFlowResult economics;

    private final String assumptionsSummary;

    private final DevelopmentCaseUncertainty uncertainty;

    private final LifecycleEmissionsProfile lifecycleEmissionsProfile;

    /**
     * Creates a development case template.
     *
     * @param name case name
     * @param caseType case type label
     * @param concept field concept
     * @param facilityConfig facility configuration or null if not generated
     * @param capexBreakdownMusd CAPEX breakdown in MUSD
     * @param productionProfile annual production profile in Sm3/year for gas or bbl/year for oil
     * @param annualOpexMusd annual OPEX in MUSD/year
     * @param powerMw estimated power demand in MW
     * @param annualEmissionsTonnes annual emissions in tonnes CO2e/year
     * @param firstProductionYear first production year
     * @param developmentDurationMonths development duration in months
     * @param economics cash-flow result
     * @param assumptionsSummary concise assumptions summary
     */
    public DevelopmentCaseTemplate(String name, String caseType, FieldConcept concept, FacilityConfig facilityConfig, Map<String, Double> capexBreakdownMusd, Map<Integer, Double> productionProfile, double annualOpexMusd, double powerMw, double annualEmissionsTonnes, int firstProductionYear, int developmentDurationMonths, CashFlowEngine.CashFlowResult economics, String assumptionsSummary) {
        this(name, caseType, concept, facilityConfig, capexBreakdownMusd, productionProfile, annualOpexMusd, powerMw, annualEmissionsTonnes, firstProductionYear, developmentDurationMonths, economics, assumptionsSummary, DevelopmentCaseUncertainty.empty(), LifecycleEmissionsProfile.empty());
    }

    /**
     * Creates a development case template with uncertainty and lifecycle emissions.
     *
     * @param name case name
     * @param caseType case type label
     * @param concept field concept
     * @param facilityConfig facility configuration or null if not generated
     * @param capexBreakdownMusd CAPEX breakdown in MUSD
     * @param productionProfile annual production profile in Sm3/year for gas or bbl/year for oil
     * @param annualOpexMusd annual OPEX in MUSD/year
     * @param powerMw estimated power demand in MW
     * @param annualEmissionsTonnes annual emissions in tonnes CO2e/year
     * @param firstProductionYear first production year
     * @param developmentDurationMonths development duration in months
     * @param economics cash-flow result
     * @param assumptionsSummary concise assumptions summary
     * @param uncertainty probabilistic assumption bundle
     * @param lifecycleEmissionsProfile lifecycle emissions time series
     */
    public DevelopmentCaseTemplate(String name, String caseType, FieldConcept concept, FacilityConfig facilityConfig, Map<String, Double> capexBreakdownMusd, Map<Integer, Double> productionProfile, double annualOpexMusd, double powerMw, double annualEmissionsTonnes, int firstProductionYear, int developmentDurationMonths, CashFlowEngine.CashFlowResult economics, String assumptionsSummary, DevelopmentCaseUncertainty uncertainty, LifecycleEmissionsProfile lifecycleEmissionsProfile) {
        this.name = name;
        this.caseType = caseType;
        this.concept = concept;
        this.facilityConfig = facilityConfig;
        this.capexBreakdownMusd = new LinkedHashMap<String, Double>(capexBreakdownMusd);
        this.productionProfile = new LinkedHashMap<Integer, Double>(productionProfile);
        this.annualOpexMusd = annualOpexMusd;
        this.powerMw = powerMw;
        this.annualEmissionsTonnes = annualEmissionsTonnes;
        this.firstProductionYear = firstProductionYear;
        this.developmentDurationMonths = developmentDurationMonths;
        this.economics = economics;
        this.assumptionsSummary = assumptionsSummary;
        this.uncertainty = uncertainty == null ? DevelopmentCaseUncertainty.empty() : uncertainty;
        this.lifecycleEmissionsProfile = lifecycleEmissionsProfile == null ? LifecycleEmissionsProfile.empty() : lifecycleEmissionsProfile;
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCaseName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCaseType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FieldConcept getConcept() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FacilityConfig getFacilityConfig() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getCapexBreakdownMusd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> getProductionProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalCapexMusd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAnnualOpexMusd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPowerMw() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAnnualEmissionsTonnes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getFirstProductionYear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getDevelopmentDurationMonths() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CashFlowEngine.CashFlowResult getEconomics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getAssumptionsSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DevelopmentCaseUncertainty getUncertainty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LifecycleEmissionsProfile getLifecycleEmissionsProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
