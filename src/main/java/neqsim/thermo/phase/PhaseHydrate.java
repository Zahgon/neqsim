/*
 * PhaseHydrate.java
 *
 * Created on 18. august 2001, 12:50
 */
package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentHydrate;
import neqsim.thermo.component.ComponentHydrateGF;
import neqsim.thermo.component.ComponentHydratePVTsim;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;
import neqsim.thermo.mixingrule.MixingRulesInterface;

/**
 * PhaseHydrate class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class PhaseHydrate extends Phase {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    String hydrateModel = "PVTsimHydrateModel";

    /**
     * Constructor for PhaseHydrate.
     */
    public PhaseHydrate() {
        setType(PhaseType.HYDRATE);
    }

    /**
     * Constructor for PhaseHydrate.
     *
     * @param fluidModel a {@link java.lang.String} object
     */
    public PhaseHydrate(String fluidModel) {
        if (fluidModel.isEmpty()) {
            hydrateModel = "PVTsimHydrateModel";
        } else if (fluidModel.equals("CPAs-SRK-EOS-statoil") || fluidModel.equals("CPAs-SRK-EOS") || fluidModel.equals("CPA-SRK-EOS") || fluidModel.equals("Electrolyte-CPA-EOS-statoil")) {
            hydrateModel = "CPAHydrateModel";
        } else {
            hydrateModel = "PVTsimHydrateModel";
        }
    }

    @Override
    public PhaseHydrate clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MixingRulesInterface getMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRuleGEModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void resetMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolidRefFluidPhase(PhaseInterface refPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getStableHydrateStructure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCavityOccupancy(String componentName, int structure, int cavityType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSmallCavityOccupancy(int structure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLargeCavityOccupancy(int structure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHydrationNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSoundSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensity(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getThermalConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCpres() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCvres() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getJouleThomsonCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
