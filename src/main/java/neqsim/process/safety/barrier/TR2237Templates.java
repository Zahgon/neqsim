package neqsim.process.safety.barrier;

import java.util.LinkedHashMap;
import java.util.Map;
import neqsim.process.safety.barrier.PerformanceStandard.DemandMode;
import neqsim.process.safety.barrier.SafetyBarrier.BarrierStatus;
import neqsim.process.safety.barrier.SafetyBarrier.BarrierType;

/**
 * Factory for TR2237-style performance-standard templates.
 *
 * <p>
 * The templates provide a starting register for agent-assisted standards reviews. They deliberately contain acceptance
 * criteria and barrier links, but no project evidence; agents that read technical documentation should attach
 * {@link DocumentEvidence} items before crediting the barriers.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public final class TR2237Templates {

    /**
     * Utility class constructor.
     */
    private TR2237Templates() {
    }

    public static BarrierRegister createOnshoreTemplate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Map<String, String> createNorsokS001Mapping() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Adds one performance standard and a linked starter barrier to a register.
     *
     * @param register register receiving the standard and barrier
     * @param id performance standard identifier
     * @param title performance standard title
     * @param safetyFunction safety function description
     * @param demandMode demand mode
     * @param targetPfd target PFD, or NaN when not applicable
     * @param availability required availability, or NaN when not applicable
     * @param proofTestIntervalHours proof test interval in hours, or NaN when not applicable
     * @param responseTimeSeconds response time in seconds, or NaN when not applicable
     * @param acceptanceCriterion acceptance criterion text
     * @param barrierType barrier type
     */
    private static void addStandardWithBarrier(BarrierRegister register, String id, String title, String safetyFunction, DemandMode demandMode, double targetPfd, double availability, double proofTestIntervalHours, double responseTimeSeconds, String acceptanceCriterion, BarrierType barrierType) {
        PerformanceStandard standard = new PerformanceStandard(id).setTitle(title).setSafetyFunction(safetyFunction).setDemandMode(demandMode).setTargetPfd(targetPfd).setRequiredAvailability(availability).setProofTestIntervalHours(proofTestIntervalHours).setResponseTimeSeconds(responseTimeSeconds).addAcceptanceCriterion(acceptanceCriterion);
        SafetyBarrier barrier = new SafetyBarrier(id + "-BARRIER").setName(title).setDescription(safetyFunction).setType(barrierType).setStatus(BarrierStatus.AVAILABLE).setPerformanceStandard(standard).addEquipmentTag("TBD");
        register.addPerformanceStandard(standard).addBarrier(barrier);
    }
}
