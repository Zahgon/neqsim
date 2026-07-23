/*
 * TPmultiflash.java
 *
 * Created on 2. oktober 2000, 22:26
 */
package neqsim.thermodynamicoperations.flashops;

import static neqsim.thermo.ThermodynamicModelSettings.phaseFractionMinimumLimit;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.ejml.data.DMatrixRMaj;
import org.ejml.dense.row.CommonOps_DDRM;
import org.ejml.simple.SimpleMatrix;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;

/**
 * TPmultiflash class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class TPmultiflash extends TPflash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(TPmultiflash.class);

    // SystemInterface clonedSystem;
    boolean multiPhaseTest = false;

    double[][] dQdbeta;

    double[][] Qmatrix;

    double[] Erow;

    double Q = 0;

    boolean doStabilityAnalysis = true;

    boolean removePhase = false;

    boolean checkOneRemove = false;

    boolean secondTime = false;

    boolean aqueousPhaseSeedAttempted = false;

    boolean postFlashStabilityChecked = false;

    boolean enhancedStabilityChecked = false;

    private int rerunDepth = 0;

    double[] multTerm;

    double[] multTerm2;

    /**
     * Constructor for TPmultiflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public TPmultiflash(SystemInterface system) {
        super(system);
        Erow = new double[system.getPhase(0).getNumberOfComponents()];
    }

    /**
     * Constructor for TPmultiflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public TPmultiflash(SystemInterface system, boolean checkForSolids) {
        super(system, checkForSolids);
        Erow = new double[system.getPhase(0).getNumberOfComponents()];
        multTerm = new double[system.getPhase(0).getNumberOfComponents()];
        multTerm2 = new double[system.getPhase(0).getNumberOfComponents()];
    }

    public void calcMultiPhaseBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDoubleArrays() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setXY() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcE() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcQ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double solveBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Execute a bounded recursive rerun request to avoid unbounded recursion in difficult cases.
     */
    private void requestBoundedRerun() {
        if (rerunDepth >= 4) {
            logger.warn("TPmultiflash rerun depth limit reached, skipping additional rerun");
            return;
        }
        rerunDepth++;
        try {
            run();
        } finally {
            rerunDepth--;
        }
    }

    /**
     * Remove a duplicate phase while conserving its mass by merging its phase fraction into the surviving
     * (near-identical) phase before removal. Two phases flagged as numerical duplicates have essentially identical
     * mole-fraction vectors, so the merged phase fraction is simply the sum of the two betas. Without this merge the
     * removed phase's mass leaks into the remaining phases through {@code normalizeBeta()}, which halves trace liquid
     * dropout (see UMR-PRU trace oil regression).
     *
     * @param keepPhase index of the phase to keep
     * @param removePhase2 index of the duplicate phase to remove
     */
    private void mergeAndRemoveDuplicatePhase(int keepPhase, int removePhase2) {
        double mergedBeta = system.getBeta(keepPhase) + system.getBeta(removePhase2);
        system.removePhaseKeepTotalComposition(removePhase2);
        // After removing removePhase2, indices above it shift down by one.
        int newKeepIndex = keepPhase > removePhase2 ? keepPhase - 1 : keepPhase;
        system.setBeta(newKeepIndex, mergedBeta);
        system.normalizeBeta();
    }

    @Override
    public void stabilityAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void stabilityAnalysisEnhanced() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void stabilityAnalysis3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void stabilityAnalysis2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private boolean seedAdditionalPhaseFromFeed() {
        if (!system.doMultiPhaseCheck()) {
            return false;
        }
        if (system.getNumberOfPhases() >= 3) {
            return false;
        }
        boolean hasAqueous = false;
        for (int phase = 0; phase < system.getNumberOfPhases(); phase++) {
            PhaseType type = system.getPhase(phase).getType();
            if (type == PhaseType.GAS && system.getPhase(phase).getBeta() > 1.0e-6) {
                return false;
            }
            if (type == PhaseType.AQUEOUS) {
                hasAqueous = true;
            }
        }
        if (!hasAqueous) {
            return false;
        }
        double waterZ = 0.0;
        try {
            waterZ = system.getComponent("water").getz();
        } catch (Exception ex) {
            for (int comp = 0; comp < system.getPhase(0).getNumberOfComponents(); comp++) {
                if ("water".equals(system.getPhase(0).getComponent(comp).getComponentName())) {
                    waterZ = system.getPhase(0).getComponent(comp).getz();
                    break;
                }
            }
        }
        if (waterZ < 1.0e-4) {
            return false;
        }
        boolean hasHydrocarbon = false;
        for (int comp = 0; comp < system.getPhase(0).getNumberOfComponents(); comp++) {
            if (system.getPhase(0).getComponent(comp).isHydrocarbon() && system.getPhase(0).getComponent(comp).getz() > 1.0e-4) {
                hasHydrocarbon = true;
                break;
            }
        }
        if (!hasHydrocarbon) {
            return false;
        }
        system.addPhase();
        int phaseIndex = system.getNumberOfPhases() - 1;
        system.setPhaseType(phaseIndex, PhaseType.GAS);
        for (int comp = 0; comp < system.getPhase(0).getNumberOfComponents(); comp++) {
            double z = system.getPhase(0).getComponent(comp).getz();
            system.getPhase(phaseIndex).getComponent(comp).setx(z > 0 ? z : 1.0e-16);
        }
        system.getPhases()[phaseIndex].normalize();
        double initialBeta = Math.max(1.0e-3, 1000.0 * phaseFractionMinimumLimit);
        system.setBeta(phaseIndex, initialBeta);
        system.normalizeBeta();
        try {
            system.init(1);
        } catch (Exception ex) {
            logger.warn("seedGasPhase init failed: " + ex.getMessage());
            return false;
        }
        return true;
    }

    /**
     * Ensures only one aqueous phase exists in the system. The aqueous phase is the one with the highest aqueous
     * component content (water, MEG, TEG, DEG, methanol, ethanol, and ions). Other liquid phases are reclassified as OIL
     * by moving their aqueous components (water, glycols, ions) to the true aqueous phase and keeping hydrocarbons in the
     * oil phase. This method applies to systems with ions (where ions must be confined to the aqueous phase) or chemical
     * systems.
     */
    private void ensureSingleAqueousPhase() {
        // Only needed for systems with ions or chemical systems - skip for simple molecular systems
        if ((!system.isChemicalSystem() && !system.hasIons()) || system.getNumberOfPhases() < 2) {
            return;
        }
        // Count how many non-gas phases are classified as AQUEOUS
        int aqueousCount = 0;
        for (int phase = 0; phase < system.getNumberOfPhases(); phase++) {
            if (system.getPhase(phase).getType() == PhaseType.AQUEOUS) {
                aqueousCount++;
            }
        }
        if (aqueousCount <= 1) {
            // Already have at most one aqueous phase
            return;
        }
        // Find the phase with highest aqueous component content - this will be the true aqueous phase
        int bestAqueousPhase = -1;
        double maxAqueousContent = 0.0;
        for (int phase = 0; phase < system.getNumberOfPhases(); phase++) {
            if (system.getPhase(phase).getType() == PhaseType.GAS) {
                continue;
            }
            double aqueousContent = 0.0;
            for (int comp = 0; comp < system.getPhase(phase).getNumberOfComponents(); comp++) {
                ComponentInterface component = system.getPhase(phase).getComponent(comp);
                String name = component.getComponentName().toLowerCase();
                // Count water, glycols, alcohols, and ions as aqueous components
                if (name.equals("water") || name.equals("meg") || name.equals("teg") || name.equals("deg") || name.equals("methanol") || name.equals("ethanol") || component.getIonicCharge() != 0 || component.isIsIon()) {
                    aqueousContent += component.getx();
                }
            }
            if (aqueousContent > maxAqueousContent) {
                maxAqueousContent = aqueousContent;
                bestAqueousPhase = phase;
            }
        }
        if (bestAqueousPhase < 0) {
            return;
        }
        // For phases that are AQUEOUS but not the best aqueous phase:
        // Move hydrocarbons to dominate, set aqueous components and ions to trace
        // This will cause init() to reclassify them as OIL
        for (int phase = 0; phase < system.getNumberOfPhases(); phase++) {
            if (phase == bestAqueousPhase || system.getPhase(phase).getType() == PhaseType.GAS) {
                continue;
            }
            if (system.getPhase(phase).getType() == PhaseType.AQUEOUS) {
                // This phase should become OIL - adjust compositions
                // Set ions and most aqueous components to trace amounts
                for (int comp = 0; comp < system.getPhase(phase).getNumberOfComponents(); comp++) {
                    ComponentInterface component = system.getPhase(phase).getComponent(comp);
                    String name = component.getComponentName().toLowerCase();
                    if (component.getIonicCharge() != 0 || component.isIsIon()) {
                        // Ions only in aqueous phase
                        component.setx(1e-50);
                    } else if (name.equals("water")) {
                        // Reduce water significantly but keep trace for solubility
                        component.setx(Math.min(component.getx() * 0.01, 1e-4));
                    } else if (name.equals("meg") || name.equals("teg") || name.equals("deg") || name.equals("methanol") || name.equals("ethanol")) {
                        // Reduce glycols/alcohols
                        component.setx(Math.min(component.getx() * 0.1, 1e-3));
                    }
                    // Hydrocarbons keep their current x values
                }
                system.getPhase(phase).normalize();
            }
        }
        // Reinitialize - phase types will be recalculated based on new compositions
        try {
            system.init(1);
        } catch (Exception ex) {
            logger.warn("ensureSingleAqueousPhase init failed: " + ex.getMessage());
        }
    }

    private boolean seedHydrocarbonLiquidFromFeed() {
        if (!system.doMultiPhaseCheck()) {
            return false;
        }
        if (system.getNumberOfPhases() >= 3 || system.hasPhaseType(PhaseType.OIL) || !system.hasPhaseType(PhaseType.AQUEOUS)) {
            return false;
        }
        double waterZ = 0.0;
        try {
            waterZ = system.getComponent("water").getz();
        } catch (Exception ex) {
            for (int comp = 0; comp < system.getPhase(0).getNumberOfComponents(); comp++) {
                if ("water".equals(system.getPhase(0).getComponent(comp).getComponentName())) {
                    waterZ = system.getPhase(0).getComponent(comp).getz();
                    break;
                }
            }
        }
        if (waterZ < 1.0e-6) {
            return false;
        }
        double heavyHydrocarbonTotal = 0.0;
        for (int comp = 0; comp < system.getPhase(0).getNumberOfComponents(); comp++) {
            ComponentInterface component = system.getPhase(0).getComponent(comp);
            if (component.isHydrocarbon() && component.getz() > 1.0e-6 && component.getMolarMass() > 0.045) {
                heavyHydrocarbonTotal += component.getz();
            }
        }
        // Seed oil phase if there's significant heavy hydrocarbon content
        // For electrolyte/chemical systems, allow seeding even when water > hydrocarbons
        // because oil-water separation is physically expected
        boolean shouldSeedOil = heavyHydrocarbonTotal >= 5.0e-3;
        if (!system.isChemicalSystem()) {
            // For non-chemical systems, also require hydrocarbons > water
            shouldSeedOil = shouldSeedOil && heavyHydrocarbonTotal > waterZ;
        }
        if (!shouldSeedOil) {
            return false;
        }
        system.addPhase();
        int phaseIndex = system.getNumberOfPhases() - 1;
        system.setPhaseType(phaseIndex, PhaseType.OIL);
        for (int comp = 0; comp < system.getPhase(0).getNumberOfComponents(); comp++) {
            ComponentInterface component = system.getPhase(0).getComponent(comp);
            double z = component.getz();
            double x = 1.0e-16;
            if (component.getIonicCharge() != 0 || component.isIsIon()) {
                x = 1.0e-16;
            } else if (component.isHydrocarbon()) {
                if (component.getMolarMass() > 0.045) {
                    x = Math.max(z, 1.0e-12);
                } else {
                    x = Math.min(z * 1.0e-2, 1.0e-8);
                }
            } else if ("water".equalsIgnoreCase(component.getComponentName())) {
                x = Math.min(z * 1.0e-2, 1.0e-8);
            }
            system.getPhase(phaseIndex).getComponent(comp).setx(x);
        }
        system.getPhases()[phaseIndex].normalize();
        double initialBeta = Math.max(1.0e-5, 10.0 * phaseFractionMinimumLimit);
        system.setBeta(phaseIndex, initialBeta);
        system.normalizeBeta();
        try {
            system.init(1);
        } catch (Exception ex) {
            logger.warn("seedAqueousPhase init failed: " + ex.getMessage());
            return false;
        }
        return true;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
