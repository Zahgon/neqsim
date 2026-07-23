package neqsim.process.fielddevelopment.evaluation;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Rule-based SPE-PRMS / NPD resource classification helper.
 *
 * <p>
 * Maps a discrete project maturity stage onto the high-level petroleum resource categories defined by the Petroleum
 * Resources Management System (SPE-PRMS) and used by the Norwegian Petroleum Directorate (NPD/Sokkeldirektoratet):
 * </p>
 *
 * <table>
 * <caption>SPE-PRMS resource categories used by this helper</caption>
 * <tr>
 * <th>Category</th>
 * <th>PRMS class</th>
 * <th>Description</th>
 * </tr>
 * <tr>
 * <td>RESERVES</td>
 * <td>1-3</td>
 * <td>Discovered, commercial, recoverable</td>
 * </tr>
 * <tr>
 * <td>CONTINGENT_RESOURCES</td>
 * <td>4-6</td>
 * <td>Discovered, sub-commercial, recoverable</td>
 * </tr>
 * <tr>
 * <td>PROSPECTIVE_RESOURCES</td>
 * <td>7+</td>
 * <td>Undiscovered, potentially recoverable</td>
 * </tr>
 * <tr>
 * <td>UNRECOVERABLE</td>
 * <td>n/a</td>
 * <td>Maturity stage not recognised</td>
 * </tr>
 * </table>
 *
 * <p>
 * This is a deterministic mapping aid, not a volumetric estimate. It does not assign volumes, recovery factors, or
 * chance of commerciality. A formal SPE-PRMS or NPD estimate with qualified subsurface review is required for project
 * decisions.
 * </p>
 *
 * @author NeqSim Community
 * @version 1.0
 */
public final class ReservesClassification implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * High-level SPE-PRMS resource category.
     */
    public enum ResourceCategory {

        /**
         * Discovered, commercial, recoverable (PRMS classes 1-3).
         */
        RESERVES,
        /**
         * Discovered, sub-commercial, recoverable (PRMS classes 4-6).
         */
        CONTINGENT_RESOURCES,
        /**
         * Undiscovered, potentially recoverable (PRMS classes 7+).
         */
        PROSPECTIVE_RESOURCES,
        /**
         * Maturity stage not recognised.
         */
        UNRECOVERABLE
    }

    private static final Map<String, String> RESERVES_STAGES;

    private static final Map<String, String> CONTINGENT_STAGES;

    private static final Map<String, String> PROSPECTIVE_STAGES;

    static {
        Map<String, String> reserves = new LinkedHashMap<String, String>();
        reserves.put("on_production", "PRMS class 1 (on production)");
        reserves.put("approved_for_development", "PRMS class 2 (approved for development)");
        reserves.put("justified_for_development", "PRMS class 3 (justified for development)");
        RESERVES_STAGES = Collections.unmodifiableMap(reserves);
        Map<String, String> contingent = new LinkedHashMap<String, String>();
        contingent.put("development_pending", "PRMS class 4 (development pending)");
        contingent.put("development_on_hold", "PRMS class 5 (development on hold)");
        contingent.put("development_unclarified", "PRMS class 6 (development unclarified or on hold)");
        CONTINGENT_STAGES = Collections.unmodifiableMap(contingent);
        Map<String, String> prospective = new LinkedHashMap<String, String>();
        prospective.put("prospect", "PRMS class 7 (prospect)");
        prospective.put("lead", "PRMS class 8 (lead)");
        prospective.put("play", "PRMS class 9 (play)");
        PROSPECTIVE_STAGES = Collections.unmodifiableMap(prospective);
    }

    /**
     * Immutable result of a resource classification.
     *
     * @author NeqSim Community
     * @version 1.0
     */
    public static final class Result implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String resourceClass;

        private final ResourceCategory resourceCategory;

        private final String prmsClassRange;

        private final String maturityWarning;

        /**
         * Creates a classification result.
         *
         * @param resourceClass the normalised maturity stage identifier
         * @param resourceCategory the high-level resource category
         * @param prmsClassRange a human-readable PRMS class label
         * @param maturityWarning screening flag: {@code "ok"}, {@code "watch"}, or {@code "unclassified"}
         */
        public Result(String resourceClass, ResourceCategory resourceCategory, String prmsClassRange, String maturityWarning) {
            this.resourceClass = resourceClass;
            this.resourceCategory = resourceCategory;
            this.prmsClassRange = prmsClassRange;
            this.maturityWarning = maturityWarning;
        }

        public String getResourceClass() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ResourceCategory getResourceCategory() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getPrmsClassRange() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getMaturityWarning() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public Result classify(String maturityStage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Result classify(String maturityStage, Boolean commercial) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static String normalize(String maturityStage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
