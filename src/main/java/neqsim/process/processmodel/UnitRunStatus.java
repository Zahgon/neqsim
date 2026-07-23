package neqsim.process.processmodel;

import java.io.Serializable;
import com.google.gson.JsonObject;

/**
 * Immutable record of the outcome of running a single unit operation within a {@link ProcessSystem} or
 * {@link ProcessModel}.
 *
 * <p>
 * Each instance captures whether the unit ran successfully, the unit's type, an optional error message when it failed,
 * and the owning process area (for multi-area {@link ProcessModel} runs).
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class UnitRunStatus implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    private final String unitName;

    private final String unitType;

    private final boolean success;

    private final String errorMessage;

    private final String areaName;

    /**
     * Creates a new unit run status record.
     *
     * @param unitName the unit operation name
     * @param unitType the unit operation type (simple class name), or null if unknown
     * @param success true if the unit ran without error
     * @param errorMessage the error message if the unit failed, or null on success
     * @param areaName the owning process area name, or null for a single-area process
     */
    public UnitRunStatus(String unitName, String unitType, boolean success, String errorMessage, String areaName) {
        this.unitName = unitName;
        this.unitType = unitType;
        this.success = success;
        this.errorMessage = errorMessage;
        this.areaName = areaName;
    }

    public String getUnitName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnitType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSuccess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getErrorMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getAreaName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public JsonObject toJsonObject() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
