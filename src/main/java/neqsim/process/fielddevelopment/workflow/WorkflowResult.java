package neqsim.process.fielddevelopment.workflow;

import java.io.Serializable;
import java.util.Map;
import neqsim.process.fielddevelopment.economics.CashFlowEngine;
import neqsim.process.fielddevelopment.economics.SensitivityAnalyzer;
import neqsim.process.fielddevelopment.evaluation.ConceptKPIs;
import neqsim.process.fielddevelopment.screening.EconomicsEstimator;
import neqsim.process.fielddevelopment.screening.FlowAssuranceReport;
import neqsim.process.fielddevelopment.subsea.SubseaProductionSystem;
import neqsim.process.fielddevelopment.tieback.TiebackOption;
import neqsim.process.fielddevelopment.tieback.TiebackReport;
import neqsim.process.mechanicaldesign.SystemMechanicalDesign;

/**
 * Result container for field development workflow execution.
 *
 * <p>
 * Contains all outputs from a workflow run including flow assurance screening, economics, cash flow analysis, and (for
 * detailed studies) Monte Carlo results.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 * @see FieldDevelopmentWorkflow
 */
public class WorkflowResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    // Metadata
    /**
     * Project name.
     */
    public String projectName;

    /**
     * Fidelity level used.
     */
    public FieldDevelopmentWorkflow.FidelityLevel fidelityLevel;

    // Flow assurance
    /**
     * Flow assurance screening result.
     */
    public FlowAssuranceReport flowAssuranceResult;

    // Economics
    /**
     * Economics estimation report.
     */
    public EconomicsEstimator.EconomicsReport economicsReport;

    // Production
    /**
     * Gas production profile (year to Sm3/day).
     */
    public Map<Integer, Double> gasProfile;

    /**
     * Oil production profile (year to bbl/day).
     */
    public Map<Integer, Double> oilProfile;

    /**
     * Water production profile (year to Sm3/day).
     */
    public Map<Integer, Double> waterProfile;

    // Cash flow
    /**
     * Cash flow calculation result.
     */
    public CashFlowEngine.CashFlowResult cashFlowResult;

    // Key metrics
    /**
     * Net present value at configured discount rate (MUSD).
     */
    public double npv;

    /**
     * P10 NPV from Monte Carlo (MUSD) - only for DETAILED.
     */
    public double npvP10;

    /**
     * P50 NPV from Monte Carlo (MUSD) - only for DETAILED.
     */
    public double npvP50;

    /**
     * P90 NPV from Monte Carlo (MUSD) - only for DETAILED.
     */
    public double npvP90;

    /**
     * Internal rate of return (0-1).
     */
    public double irr;

    /**
     * Payback period in years.
     */
    public double paybackYears;

    /**
     * Breakeven gas price (USD/Sm3).
     */
    public double breakevenGasPrice;

    /**
     * Breakeven oil price (USD/bbl).
     */
    public double breakevenOilPrice;

    // Detailed analysis
    /**
     * Monte Carlo result - only for DETAILED.
     */
    public SensitivityAnalyzer.MonteCarloResult monteCarloResult;

    /**
     * Tornado analysis result - only for DETAILED.
     */
    public SensitivityAnalyzer.TornadoResult tornadoResult;

    /**
     * Concept KPIs - only for CONCEPTUAL and DETAILED.
     */
    public ConceptKPIs conceptKPIs;

    // ============================================================================
    // MECHANICAL DESIGN, POWER & EMISSIONS - only for DETAILED
    // ============================================================================
    /**
     * System mechanical design results - only for DETAILED.
     */
    public SystemMechanicalDesign mechanicalDesign;

    /**
     * Total equipment weight [tonnes].
     */
    public double totalEquipmentWeightTonnes;

    /**
     * Total module footprint [m2].
     */
    public double totalFootprintM2;

    /**
     * Total power consumption [MW].
     */
    public double totalPowerMW;

    /**
     * Power breakdown by equipment type.
     */
    public Map<String, Double> powerBreakdownMW;

    /**
     * Annual CO2 emissions [ktonnes/year].
     */
    public double annualCO2eKtonnes;

    /**
     * CO2 intensity [kg CO2e/boe].
     */
    public double co2IntensityKgPerBoe;

    /**
     * Emission breakdown by category.
     */
    public Map<String, Double> emissionBreakdown;

    /**
     * Power supply type (used for emission calculation).
     */
    public String powerSupplyType;

    /**
     * Grid emission factor [kg CO2/kWh].
     */
    public double gridEmissionFactor;

    // ============================================================================
    // SUBSEA SYSTEM RESULTS
    // ============================================================================
    /**
     * Subsea production system result.
     */
    public SubseaProductionSystem.SubseaSystemResult subseaSystemResult;

    /**
     * Tieback analysis report (multiple host comparison).
     */
    public TiebackReport tiebackReport;

    /**
     * Selected tieback option (best feasible).
     */
    public TiebackOption selectedTiebackOption;

    /**
     * Total subsea CAPEX [MUSD].
     */
    public double subseaCapexMusd;

    /**
     * Arrival pressure at host facility [bara].
     */
    public double arrivalPressureBara;

    /**
     * Arrival temperature at host facility [°C].
     */
    public double arrivalTemperatureC;

    /**
     * Subsea simulation error message (if simulation failed).
     */
    public String subseaSimulationError;

    /**
     * Creates a new workflow result.
     *
     * @param projectName project name
     * @param fidelityLevel fidelity level used
     */
    public WorkflowResult(String projectName, FieldDevelopmentWorkflow.FidelityLevel fidelityLevel) {
        this.projectName = projectName;
        this.fidelityLevel = fidelityLevel;
    }

    public String getSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getProductionTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCashFlowTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isViable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isViableWithConfidence(double minProbability) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
