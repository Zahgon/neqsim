package neqsim.process.processmodel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Structured outcome of the most recent run of a {@link ProcessSystem} or {@link ProcessModel}.
 *
 * <p>
 * A {@code RunStatus} answers the question "did the last run succeed, and if not, which unit failed and why?" without
 * forcing the caller to catch and parse a {@link RuntimeException}. It records a per-unit outcome list and, on failure,
 * the first failed unit's name and error message.
 * </p>
 *
 * <p>
 * The recorder methods ({@link #reset()}, {@link #recordSuccess}, {@link #recordFailure},
 * {@link #markComplete(boolean)}) are intended to be driven by the owning process during a run; the accessor methods
 * and {@link #toJson()} are intended for agents and reporting.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class RunStatus implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Schema version for the JSON representation.
     */
    public static final String SCHEMA_VERSION = "1.0";

    private boolean completed = false;

    private boolean success = false;

    private String failedUnitName = null;

    private String failedUnitError = null;

    private final List<UnitRunStatus> units = new ArrayList<UnitRunStatus>();

    public void reset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void recordSuccess(String unitName, String unitType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void recordSuccess(String unitName, String unitType, String areaName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void recordFailure(String unitName, String unitType, String errorMessage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void recordFailure(String unitName, String unitType, String errorMessage, String areaName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void markComplete(boolean overallSuccess) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCompleted() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSuccess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFailedUnitName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFailedUnitError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<UnitRunStatus> getUnits() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public JsonObject toJsonObject() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
