package neqsim.process.equipment.absorber;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.util.amines.AmineHeatOfAbsorption;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Simple amine regenerator (stripper) model for solvent regeneration.
 *
 * <p>
 * Models the thermal regeneration of a rich amine solvent that has picked up acid gas (CO2 and H2S) in an absorber.
 * This is the counterpart of {@link SimpleAmineAbsorber}: it takes a rich amine inlet stream and produces a lean amine
 * outlet stream (returned to the absorber) and an acid gas overhead stream (CO2/H2S sent to compression or vent).
 * </p>
 *
 * <p>
 * The model uses a robust lumped acid-gas mass balance rather than a rigorous rate-based stripping calculation. The
 * amount of acid gas stripped is governed by a target lean loading and a regeneration efficiency. The reboiler duty is
 * estimated from three physically meaningful contributions:
 * </p>
 * <ul>
 * <li><b>Heat of desorption</b> of CO2 from the amine (from {@link AmineHeatOfAbsorption});</li>
 * <li><b>Sensible heat</b> to raise the rich amine from its inlet temperature to the reboiler temperature;</li>
 * <li><b>Stripping steam</b> latent heat needed to generate the stripping vapour.</li>
 * </ul>
 *
 * <h2>Design Parameters</h2>
 * <ul>
 * <li><b>Lean loading target:</b> residual mol acid gas per mol amine after regeneration (typically 0.01-0.20)</li>
 * <li><b>Reboiler temperature:</b> typically 110-125 degC for MDEA, limited by amine degradation</li>
 * <li><b>Regeneration efficiency:</b> fraction of the strippable acid gas actually removed</li>
 * </ul>
 *
 * @author NeqSim
 * @version 1.0
 */
public class SimpleAmineRegenerator extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(SimpleAmineRegenerator.class);

    /**
     * Molar mass of CO2 in kg/mol.
     */
    private static final double CO2_MOLAR_MASS_KG_PER_MOL = 0.04401;

    /**
     * Latent heat of vaporization of water in kJ/mol (approximate, near reboiler conditions).
     */
    private static final double WATER_LATENT_HEAT_KJ_PER_MOL = 40.7;

    /**
     * Representative specific heat capacity of aqueous amine solution in kJ/(kg K).
     */
    private static final double AMINE_CP_KJ_PER_KG_K = 3.8;

    // ============================================================================
    // STREAM REFERENCES
    // ============================================================================
    /**
     * Rich amine inlet stream (acid-gas loaded solvent from the absorber).
     */
    private StreamInterface richAmineInStream;

    /**
     * Lean amine outlet stream (regenerated solvent returned to the absorber).
     */
    private StreamInterface leanAmineOutStream;

    /**
     * Acid gas overhead outlet stream (stripped CO2/H2S).
     */
    private StreamInterface acidGasOutStream;

    // ============================================================================
    // DESIGN PARAMETERS
    // ============================================================================
    /**
     * Amine type: "MDEA", "DEA", "MEA", or "AMDEA".
     */
    private String amineType = "MDEA";

    /**
     * Amine weight percent concentration in the solvent (typically 30-50 wt%).
     */
    private double amineConcentrationWtPct = 50.0;

    /**
     * Target lean amine loading after regeneration (mol acid gas / mol amine).
     */
    private double leanLoadingTarget = 0.01;

    /**
     * Regeneration efficiency (0.0-1.0): fraction of strippable acid gas removed.
     */
    private double regenerationEfficiency = 0.95;

    /**
     * Reboiler temperature (degrees C). Limited by amine thermal degradation.
     */
    private double reboilerTemperatureC = 120.0;

    /**
     * Overhead condenser temperature (degrees C) for the acid gas stream.
     */
    private double condenserTemperatureC = 50.0;

    /**
     * Moles of stripping steam generated per mole of CO2 stripped.
     */
    private double strippingSteamMolRatio = 1.5;

    /**
     * Moles of water vapour carried overhead per mole of CO2 stripped.
     */
    private double overheadWaterMolRatio = 0.10;

    // ============================================================================
    // CALCULATED RESULTS
    // ============================================================================
    /**
     * Calculated rich amine loading (mol acid gas / mol amine).
     */
    private double richLoading = 0.0;

    /**
     * Calculated lean amine loading after regeneration (mol acid gas / mol amine).
     */
    private double leanLoading = 0.0;

    /**
     * Moles of CO2 stripped (system-mole basis).
     */
    private double strippedCO2Moles = 0.0;

    /**
     * Reboiler duty contribution from heat of desorption (kW).
     */
    private double desorptionDutyKW = 0.0;

    /**
     * Reboiler duty contribution from sensible heating (kW).
     */
    private double sensibleDutyKW = 0.0;

    /**
     * Reboiler duty contribution from stripping steam (kW).
     */
    private double strippingDutyKW = 0.0;

    /**
     * Total reboiler duty (kW).
     */
    private double reboilerDutyKW = 0.0;

    /**
     * Specific reboiler duty (MJ per kg CO2 stripped).
     */
    private double specificReboilerDutyMJperKgCO2 = 0.0;

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    /**
     * Creates a simple amine regenerator.
     *
     * @param name equipment name
     */
    public SimpleAmineRegenerator(String name) {
        super(name);
    }

    /**
     * Creates a simple amine regenerator with a rich amine feed stream.
     *
     * @param name equipment name
     * @param richAmineStream rich amine inlet stream
     */
    public SimpleAmineRegenerator(String name, StreamInterface richAmineStream) {
        super(name);
        setRichAmineInStream(richAmineStream);
    }

    // ============================================================================
    // STREAM CONFIGURATION
    // ============================================================================
    public void setRichAmineInStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getRichAmineInStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getLeanAmineOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getAcidGasOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // DESIGN PARAMETERS
    // ============================================================================
    public void setAmineType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getAmineType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAmineConcentrationWtPct(double wtPct) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAmineConcentrationWtPct() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLeanLoadingTarget(double loading) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLeanLoadingTarget() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRegenerationEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRegenerationEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReboilerTemperatureC(double temperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReboilerTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCondenserTemperatureC(double temperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCondenserTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStrippingSteamMolRatio(double ratio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStrippingSteamMolRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // CALCULATED RESULTS
    // ============================================================================
    public double getRichLoading() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLeanLoading() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesorptionDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSensibleDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStrippingDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReboilerDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpecificReboilerDutyMJperKgCO2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // INTERNAL HELPERS
    // ============================================================================
    /**
     * Counts the total moles of molecular amine present in the system.
     *
     * @param system thermodynamic system to inspect
     * @return total moles of amine (MDEA, DEA, MEA, AMDEA, Piperazine)
     */
    private double countAmineMoles(SystemInterface system) {
        String[] amineComps = { "MDEA", "DEA", "MEA", "AMDEA", "Piperazine" };
        double total = 0.0;
        for (int i = 0; i < amineComps.length; i++) {
            if (system.hasComponent(amineComps[i])) {
                total += system.getPhase(0).getComponent(amineComps[i]).getNumberOfmoles();
            }
        }
        return total;
    }

    /**
     * Maps the amine type string to a heat-of-absorption amine type.
     *
     * @return matching {@link AmineHeatOfAbsorption.AmineType}, defaulting to MDEA
     */
    private AmineHeatOfAbsorption.AmineType mapHeatType() {
        if (amineType == null) {
            return AmineHeatOfAbsorption.AmineType.MDEA;
        }
        String upper = amineType.trim().toUpperCase();
        if (upper.startsWith("MEA")) {
            return AmineHeatOfAbsorption.AmineType.MEA;
        }
        if (upper.startsWith("DEA")) {
            return AmineHeatOfAbsorption.AmineType.DEA;
        }
        if (upper.startsWith("AMDEA")) {
            return AmineHeatOfAbsorption.AmineType.AMDEA;
        }
        return AmineHeatOfAbsorption.AmineType.MDEA;
    }

    /**
     * Calculates the reboiler duty from the desorption, sensible and stripping contributions.
     *
     * @param co2StripMolesSystemBasis moles of CO2 stripped on the system-mole basis
     */
    private void calcReboilerDuty(double co2StripMolesSystemBasis) {
        desorptionDutyKW = 0.0;
        sensibleDutyKW = 0.0;
        strippingDutyKW = 0.0;
        reboilerDutyKW = 0.0;
        specificReboilerDutyMJperKgCO2 = 0.0;
        if (richAmineInStream == null || co2StripMolesSystemBasis <= 0.0) {
            return;
        }
        SystemInterface richSystem = richAmineInStream.getThermoSystem();
        double totalSystemMoles = richSystem.getTotalNumberOfMoles();
        if (totalSystemMoles <= 0.0) {
            return;
        }
        // Convert the system-mole stripped quantity to a molar rate (mol/s) using the stream flow rate.
        double molarFlowMolPerSec = richAmineInStream.getFlowRate("mole/sec");
        double co2StripMolPerSec = co2StripMolesSystemBasis * (molarFlowMolPerSec / totalSystemMoles);
        if (co2StripMolPerSec <= 0.0) {
            return;
        }
        // 1) Heat of desorption (endothermic on the reboiler side).
        AmineHeatOfAbsorption hoa = new AmineHeatOfAbsorption(mapHeatType(), amineConcentrationWtPct / 100.0, Math.max(leanLoadingTarget, richLoading), reboilerTemperatureC + 273.15);
        double heatAbsKJperMol = Math.abs(hoa.calcHeatOfAbsorptionCO2());
        desorptionDutyKW = heatAbsKJperMol * co2StripMolPerSec;
        // 2) Sensible heat to raise the rich amine to the reboiler temperature.
        double massFlowKgPerSec = richAmineInStream.getFlowRate("kg/sec");
        double inletTemperatureK = richSystem.getTemperature();
        double deltaTK = (reboilerTemperatureC + 273.15) - inletTemperatureK;
        if (deltaTK > 0.0 && massFlowKgPerSec > 0.0) {
            sensibleDutyKW = massFlowKgPerSec * AMINE_CP_KJ_PER_KG_K * deltaTK;
        }
        // 3) Stripping steam latent heat.
        strippingDutyKW = strippingSteamMolRatio * WATER_LATENT_HEAT_KJ_PER_MOL * co2StripMolPerSec;
        reboilerDutyKW = desorptionDutyKW + sensibleDutyKW + strippingDutyKW;
        double co2MassRateKgPerSec = co2StripMolPerSec * CO2_MOLAR_MASS_KG_PER_MOL;
        if (co2MassRateKgPerSec > 0.0) {
            // kW (kJ/s) divided by kg/s gives kJ/kg; divide by 1000 for MJ/kg.
            specificReboilerDutyMJperKgCO2 = reboilerDutyKW / co2MassRateKgPerSec / 1000.0;
        }
    }

    // ============================================================================
    // STREAM INTROSPECTION
    // ============================================================================
    @Override
    public List<StreamInterface> getInletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // RUN
    // ============================================================================
    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDesignSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
