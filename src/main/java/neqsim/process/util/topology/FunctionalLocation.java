package neqsim.process.util.topology;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents a functional location tag following STID/ISO 14224 conventions.
 *
 * <p>
 * Format: PPPP-TT-NNNNN[S] where:
 * </p>
 * <ul>
 * <li>PPPP = Platform/Installation code (e.g., 1775 = Gullfaks C)</li>
 * <li>TT = Equipment type code (KA=compressor, PA=pump, VA=valve, etc.)</li>
 * <li>NNNNN = Sequential number</li>
 * <li>S = Suffix for parallel units (A, B, C...)</li>
 * </ul>
 *
 * <p>
 * Example: 1775-KA-23011A = Gullfaks C, Compressor, unit 23011, train A
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class FunctionalLocation implements Serializable, Comparable<FunctionalLocation> {

    private static final long serialVersionUID = 1000L;

    /**
     * Pattern for parsing STID tags.
     */
    private static final Pattern STID_PATTERN = Pattern.compile("(\\d{4})-(\\w{2})-(\\d{5})([A-Z])?");

    // Installation codes (examples)
    /**
     * Gullfaks A installation code.
     */
    public static final String GULLFAKS_A = "1770";

    /**
     * Gullfaks B installation code.
     */
    public static final String GULLFAKS_B = "1773";

    /**
     * Gullfaks C installation code.
     */
    public static final String GULLFAKS_C = "1775";

    /**
     * Åsgard A installation code.
     */
    public static final String ASGARD_A = "2540";

    /**
     * Åsgard B installation code.
     */
    public static final String ASGARD_B = "2541";

    /**
     * Åsgard C installation code.
     */
    public static final String ASGARD_C = "2542";

    /**
     * Troll A installation code.
     */
    public static final String TROLL_A = "1910";

    /**
     * Oseberg A installation code.
     */
    public static final String OSEBERG_A = "1820";

    // Equipment type codes (ISO 14224 / NORSOK)
    /**
     * Compressor type code.
     */
    public static final String TYPE_COMPRESSOR = "KA";

    /**
     * Pump type code.
     */
    public static final String TYPE_PUMP = "PA";

    /**
     * Valve type code.
     */
    public static final String TYPE_VALVE = "VA";

    /**
     * Heat exchanger type code.
     */
    public static final String TYPE_HEAT_EXCHANGER = "WA";

    /**
     * Separator type code.
     */
    public static final String TYPE_SEPARATOR = "VG";

    /**
     * Turbine type code.
     */
    public static final String TYPE_TURBINE = "GA";

    /**
     * Electric motor type code.
     */
    public static final String TYPE_MOTOR = "MA";

    /**
     * Tank type code.
     */
    public static final String TYPE_TANK = "TK";

    /**
     * Pipeline type code.
     */
    public static final String TYPE_PIPELINE = "PL";

    /**
     * Cooler type code.
     */
    public static final String TYPE_COOLER = "WC";

    /**
     * Heater type code.
     */
    public static final String TYPE_HEATER = "WH";

    private String installationCode;

    private String installationName;

    private String equipmentTypeCode;

    private String sequentialNumber;

    private String trainSuffix;

    private String fullTag;

    // Additional metadata
    private String system;

    private String subsystem;

    private String area;

    private String description;

    /**
     * Creates a functional location from a full STID tag.
     *
     * @param stidTag the full STID tag (e.g., "1775-KA-23011A")
     */
    public FunctionalLocation(String stidTag) {
        parseTag(stidTag);
    }

    /**
     * Creates a functional location with individual components.
     *
     * @param installationCode the installation code (e.g., "1775")
     * @param equipmentTypeCode the equipment type code (e.g., "KA")
     * @param sequentialNumber the sequential number (e.g., "23011")
     * @param trainSuffix the train suffix (e.g., "A") or null
     */
    public FunctionalLocation(String installationCode, String equipmentTypeCode, String sequentialNumber, String trainSuffix) {
        this.installationCode = installationCode;
        this.equipmentTypeCode = equipmentTypeCode;
        this.sequentialNumber = sequentialNumber;
        this.trainSuffix = trainSuffix;
        this.fullTag = buildTag();
        this.installationName = getInstallationNameFromCode(installationCode);
    }

    private void parseTag(String tag) {
        this.fullTag = tag;
        Matcher matcher = STID_PATTERN.matcher(tag);
        if (matcher.matches()) {
            this.installationCode = matcher.group(1);
            this.equipmentTypeCode = matcher.group(2);
            this.sequentialNumber = matcher.group(3);
            this.trainSuffix = matcher.group(4);
            this.installationName = getInstallationNameFromCode(installationCode);
        } else {
            // Non-standard format - store as-is
            this.installationCode = "";
            this.equipmentTypeCode = "";
            this.sequentialNumber = tag;
            this.trainSuffix = null;
        }
    }

    private String buildTag() {
        StringBuilder sb = new StringBuilder();
        sb.append(installationCode).append("-");
        sb.append(equipmentTypeCode).append("-");
        sb.append(sequentialNumber);
        if (trainSuffix != null && !trainSuffix.isEmpty()) {
            sb.append(trainSuffix);
        }
        return sb.toString();
    }

    private String getInstallationNameFromCode(String code) {
        if (code == null) {
            return "Unknown";
        }
        switch(code) {
            case "1770":
                return "Gullfaks A";
            case "1773":
                return "Gullfaks B";
            case "1775":
                return "Gullfaks C";
            case "2540":
                return "Åsgard A";
            case "2541":
                return "Åsgard B";
            case "2542":
                return "Åsgard C";
            case "1910":
                return "Troll A";
            case "1820":
                return "Oseberg A";
            default:
                return "Installation " + code;
        }
    }

    public String getEquipmentTypeDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isParallelUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getBaseTag() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSameInstallation(FunctionalLocation other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isParallelTo(FunctionalLocation other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSameSystem(FunctionalLocation other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Builder for creating functional locations
    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder class for FunctionalLocation.
     */
    public static class Builder {

        private String installationCode;

        private String equipmentTypeCode;

        private String sequentialNumber;

        private String trainSuffix;

        private String system;

        private String description;

        public Builder installation(String code) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder type(String type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder number(String number) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder train(String suffix) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder system(String system) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder description(String description) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FunctionalLocation build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // Getters and setters
    public String getInstallationCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getInstallationName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEquipmentTypeCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSequentialNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTrainSuffix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFullTag() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSystem(String system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSubsystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSubsystem(String subsystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setArea(String area) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDescription(String description) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int compareTo(FunctionalLocation other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
