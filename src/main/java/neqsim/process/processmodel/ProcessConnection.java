package neqsim.process.processmodel;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents an explicit connection between two process elements identified by name and port. This allows users and
 * interchange formats (DEXPI) to declare connections independently of stream objects, enabling topology-first model
 * construction.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ProcessConnection implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Connection types in a process model.
     */
    public enum ConnectionType {

        /**
         * Material / fluid flow connection.
         */
        MATERIAL,
        /**
         * Energy stream connection.
         */
        ENERGY,
        /**
         * Instrument / signal connection.
         */
        SIGNAL
    }

    private final String sourceEquipment;

    private final String sourcePort;

    private final String targetEquipment;

    private final String targetPort;

    private final ConnectionType type;

    private String sourceReferenceDesignation;

    private String targetReferenceDesignation;

    /**
     * Creates a new process connection.
     *
     * @param sourceEquipment name of the upstream equipment
     * @param sourcePort port name on the source equipment (e.g. "gasOut", "outlet")
     * @param targetEquipment name of the downstream equipment
     * @param targetPort port name on the target equipment (e.g. "inlet")
     * @param type connection type
     */
    public ProcessConnection(String sourceEquipment, String sourcePort, String targetEquipment, String targetPort, ConnectionType type) {
        this.sourceEquipment = Objects.requireNonNull(sourceEquipment);
        this.sourcePort = sourcePort != null ? sourcePort : "outlet";
        this.targetEquipment = Objects.requireNonNull(targetEquipment);
        this.targetPort = targetPort != null ? targetPort : "inlet";
        this.type = type != null ? type : ConnectionType.MATERIAL;
    }

    /**
     * Creates a material connection with default port names.
     *
     * @param sourceEquipment name of the upstream equipment
     * @param targetEquipment name of the downstream equipment
     */
    public ProcessConnection(String sourceEquipment, String targetEquipment) {
        this(sourceEquipment, "outlet", targetEquipment, "inlet", ConnectionType.MATERIAL);
    }

    public String getSourceEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSourcePort() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTargetEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTargetPort() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ConnectionType getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSourceReferenceDesignation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSourceReferenceDesignation(String sourceReferenceDesignation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTargetReferenceDesignation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetReferenceDesignation(String targetReferenceDesignation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
