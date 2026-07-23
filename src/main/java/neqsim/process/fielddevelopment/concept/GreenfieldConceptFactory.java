package neqsim.process.fielddevelopment.concept;

import java.util.Map;
import neqsim.process.fielddevelopment.economics.CashFlowEngine;
import neqsim.process.fielddevelopment.economics.ProductionProfileGenerator;
import neqsim.process.fielddevelopment.facility.FacilityBuilder;
import neqsim.process.fielddevelopment.facility.FacilityConfig;
import neqsim.process.fielddevelopment.screening.EconomicsEstimator;
import neqsim.process.fielddevelopment.screening.EconomicsEstimator.EconomicsReport;
import neqsim.process.fielddevelopment.screening.EmissionsTracker;
import neqsim.process.fielddevelopment.screening.EmissionsTracker.EmissionsReport;
import neqsim.process.fielddevelopment.screening.LifecycleEmissionsProfile;

/**
 * Factory for standardized field-development concept templates.
 *
 * <p>
 * The templates give comparable starting assumptions for subsea tiebacks, standalone greenfield facilities,
 * subsea-to-shore developments, onshore terminals, and phased brownfield expansion. They are intended for screening and
 * teaching workflows rather than project sanction estimates.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class GreenfieldConceptFactory {

    /**
     * Default first production year for template economics.
     */
    private static final int DEFAULT_FIRST_PRODUCTION_YEAR = 2028;

    /**
     * Default discount rate used for template economics.
     */
    private static final double DEFAULT_DISCOUNT_RATE = 0.08;

    private GreenfieldConceptFactory() {
    }

    public static DevelopmentCaseTemplate subseaTieback(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DevelopmentCaseTemplate standaloneFpso(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DevelopmentCaseTemplate fixedPlatform(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DevelopmentCaseTemplate subseaToShore(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DevelopmentCaseTemplate onshoreTerminal(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DevelopmentCaseTemplate phasedBrownfieldExpansion(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builds the full comparable template object.
     *
     * @param concept field concept
     * @param caseType case type label
     * @param firstProductionYear first production year
     * @param developmentDurationMonths development duration in months
     * @return development case template
     */
    private static DevelopmentCaseTemplate buildTemplate(FieldConcept concept, String caseType, int firstProductionYear, int developmentDurationMonths) {
        FacilityBuilder facilityBuilder = FacilityBuilder.autoGenerate(concept).includePowerGeneration(usesLocalPowerGeneration(concept));
        FacilityConfig facilityConfig = facilityBuilder.build();
        EconomicsEstimator economicsEstimator = new EconomicsEstimator();
        EconomicsReport economicsReport = economicsEstimator.estimate(concept, facilityConfig);
        EmissionsTracker emissionsTracker = new EmissionsTracker();
        EmissionsReport emissionsReport = emissionsTracker.estimate(concept, facilityConfig);
        boolean gasConcept = isGasConcept(concept);
        Map<Integer, Double> productionProfile = createProductionProfile(concept, gasConcept, firstProductionYear);
        CashFlowEngine engine = new CashFlowEngine("NO");
        engine.setCapex(economicsReport.getTotalCapexMUSD(), firstProductionYear - 1);
        engine.setFixedOpexPerYear(economicsReport.getAnnualOpexMUSD());
        engine.setOpexPercentOfCapex(0.0);
        if (gasConcept) {
            engine.setProductionProfile(null, productionProfile, null);
        } else {
            engine.setProductionProfile(productionProfile, null, null);
        }
        CashFlowEngine.CashFlowResult economics = engine.calculate(DEFAULT_DISCOUNT_RATE);
        String assumptions = String.format("%s template, first production %d, development duration %d months, %d process blocks", caseType, firstProductionYear, developmentDurationMonths, facilityConfig.getBlocks().size());
        DevelopmentCaseUncertainty uncertainty = createDefaultUncertainty(concept, gasConcept, economicsReport.getTotalCapexMUSD(), developmentDurationMonths);
        LifecycleEmissionsProfile lifecycleEmissions = emissionsTracker.estimateLifecycle(concept, facilityConfig, productionProfile);
        return new DevelopmentCaseTemplate(concept.getName(), caseType, concept, facilityConfig, economicsReport.getCapexBreakdown(), productionProfile, economicsReport.getAnnualOpexMUSD(), emissionsReport.getTotalPowerMW(), emissionsReport.getTotalEmissionsTonnesPerYear(), firstProductionYear, developmentDurationMonths, economics, assumptions, uncertainty, lifecycleEmissions);
    }

    /**
     * Creates default probabilistic assumptions for a template.
     *
     * @param concept field concept
     * @param gasConcept true for gas concepts
     * @param totalCapexMusd total CAPEX in MUSD
     * @param developmentDurationMonths development duration in months
     * @return uncertainty bundle
     */
    private static DevelopmentCaseUncertainty createDefaultUncertainty(FieldConcept concept, boolean gasConcept, double totalCapexMusd, int developmentDurationMonths) {
        ReservoirInput reservoir = concept.getReservoir();
        double resourceP50 = reservoir.getResourceEstimate();
        String resourceUnit = reservoir.getResourceUnit();
        UncertaintyRange resource = reservoir.hasResourceUncertainty() ? new UncertaintyRange("Resource", resourceUnit, reservoir.getResourceP10(), reservoir.getResourceP50(), reservoir.getResourceP90()) : new UncertaintyRange("Resource", resourceUnit, resourceP50 * 0.75, resourceP50, resourceP50 * 1.25);
        UncertaintyRange capex = new UncertaintyRange("CAPEX", "MUSD", totalCapexMusd * 0.85, totalCapexMusd, totalCapexMusd * 1.30);
        UncertaintyRange schedule = new UncertaintyRange("Schedule", "months", developmentDurationMonths * 0.85, developmentDurationMonths, developmentDurationMonths * 1.25);
        UncertaintyRange price = gasConcept ? new UncertaintyRange("Gas price", "USD/Sm3", 0.15, 0.25, 0.40) : new UncertaintyRange("Oil price", "USD/bbl", 55.0, 75.0, 100.0);
        UncertaintyRange production = new UncertaintyRange("Production factor", "-", 0.85, 1.0, 1.15);
        return DevelopmentCaseUncertainty.builder().resource(resource).capex(capex).scheduleMonths(schedule).price(price).productionFactor(production).build();
    }

    /**
     * Checks whether local power generation should be included.
     *
     * @param concept field concept
     * @return true if the concept uses local power generation
     */
    private static boolean usesLocalPowerGeneration(FieldConcept concept) {
        InfrastructureInput.PowerSupply powerSupply = concept.getInfrastructure().getPowerSupply();
        return powerSupply == InfrastructureInput.PowerSupply.GAS_TURBINE || powerSupply == InfrastructureInput.PowerSupply.COMBINED_CYCLE || powerSupply == InfrastructureInput.PowerSupply.DIESEL;
    }

    /**
     * Checks whether the concept is gas-dominated.
     *
     * @param concept field concept
     * @return true for gas and gas-condensate concepts
     */
    private static boolean isGasConcept(FieldConcept concept) {
        ReservoirInput.FluidType fluidType = concept.getReservoir().getFluidType();
        return fluidType == ReservoirInput.FluidType.LEAN_GAS || fluidType == ReservoirInput.FluidType.RICH_GAS || fluidType == ReservoirInput.FluidType.GAS_CONDENSATE;
    }

    /**
     * Creates a production profile for template economics.
     *
     * @param concept field concept
     * @param gasConcept true for gas concepts
     * @param firstProductionYear first production year
     * @return annual production profile in Sm3/year for gas or bbl/year for oil
     */
    private static Map<Integer, Double> createProductionProfile(FieldConcept concept, boolean gasConcept, int firstProductionYear) {
        double peakRatePerDay = gasConcept ? concept.getWells().getRatePerWellSm3d() * concept.getWells().getProducerCount() : getOilRateBopd(concept);
        ProductionProfileGenerator generator = new ProductionProfileGenerator();
        return generator.generateFromReservoirInput(concept.getReservoir(), peakRatePerDay, gasConcept, firstProductionYear, 30);
    }

    /**
     * Gets oil production rate in bbl/d.
     *
     * @param concept field concept
     * @return oil production rate in bbl/d
     */
    private static double getOilRateBopd(FieldConcept concept) {
        double totalRate = concept.getWells().getRatePerWell() * concept.getWells().getProducerCount();
        String unit = concept.getWells().getRateUnit();
        if (unit != null && (unit.toLowerCase().contains("bbl") || unit.toLowerCase().contains("bopd"))) {
            return totalRate;
        }
        return totalRate / 0.158987;
    }
}
