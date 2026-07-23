package neqsim.process.fielddevelopment.tieback.capacity;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Capacity, holdback, and bottleneck result for one host tie-in planning period.
 *
 * @author ESOL
 * @version 1.0
 */
public final class TieInPeriodResult implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Period name used in reports.
     */
    private final String periodName;

    /**
     * Calendar year for the period.
     */
    private final int year;

    /**
     * Requested base-host production.
     */
    private final ProductionLoad baseRequest;

    /**
     * Accepted base-host production.
     */
    private final ProductionLoad acceptedBase;

    /**
     * Satellite production scheduled for this period before deferred backlog.
     */
    private final ProductionLoad scheduledSatellite;

    /**
     * Deferred satellite backlog entering this period.
     */
    private final ProductionLoad deferredIntoPeriod;

    /**
     * Satellite request including scheduled and deferred volumes.
     */
    private final ProductionLoad satelliteRequest;

    /**
     * Accepted satellite production.
     */
    private final ProductionLoad acceptedSatellite;

    /**
     * Satellite production not accepted in this period.
     */
    private final ProductionLoad heldBackSatellite;

    /**
     * Satellite backlog carried to the next period.
     */
    private final ProductionLoad deferredToNextPeriod;

    /**
     * Nameplate allocation scale applied to the satellite request.
     */
    private final double satelliteAllocationScale;

    /**
     * Nameplate bottleneck category.
     */
    private final String nameplateBottleneck;

    /**
     * True if an attached process model was used.
     */
    private final boolean processModelUsed;

    /**
     * True if the process model was feasible after any process holdback.
     */
    private final boolean processCapacityAvailable;

    /**
     * Process-model bottleneck name.
     */
    private final String processBottleneck;

    /**
     * Process-model bottleneck utilization fraction.
     */
    private final double processBottleneckUtilization;

    /**
     * Equipment utilization summary from the process model.
     */
    private final Map<String, Double> processUtilizationSummary;

    /**
     * Undiscounted deferred or curtailed value in million USD.
     */
    private final double deferredValueMusd;

    /**
     * Discounted deferred or curtailed value in million USD.
     */
    private final double deferredValueNpvMusd;

    /**
     * Concise result summary.
     */
    private final String summary;

    /**
     * Creates a period result.
     *
     * @param periodName period name used in reports
     * @param year calendar year
     * @param baseRequest requested base-host production
     * @param acceptedBase accepted base-host production
     * @param scheduledSatellite scheduled satellite production before deferred backlog
     * @param deferredIntoPeriod deferred satellite backlog entering the period
     * @param satelliteRequest satellite request including scheduled and deferred production
     * @param acceptedSatellite accepted satellite production
     * @param heldBackSatellite satellite production not accepted in this period
     * @param deferredToNextPeriod satellite backlog carried to the next period
     * @param satelliteAllocationScale allocation scale applied to satellite production
     * @param nameplateBottleneck nameplate bottleneck category
     * @param processModelUsed true if an attached process model was checked
     * @param processCapacityAvailable true if process model capacity is available
     * @param processBottleneck process-model bottleneck name
     * @param processBottleneckUtilization process-model bottleneck utilization fraction
     * @param processUtilizationSummary process utilization summary by equipment name in percent
     * @param deferredValueMusd deferred value in MUSD before discounting
     * @param deferredValueNpvMusd deferred value in MUSD after discounting
     * @param summary concise text summary
     */
    public TieInPeriodResult(String periodName, int year, ProductionLoad baseRequest, ProductionLoad acceptedBase, ProductionLoad scheduledSatellite, ProductionLoad deferredIntoPeriod, ProductionLoad satelliteRequest, ProductionLoad acceptedSatellite, ProductionLoad heldBackSatellite, ProductionLoad deferredToNextPeriod, double satelliteAllocationScale, String nameplateBottleneck, boolean processModelUsed, boolean processCapacityAvailable, String processBottleneck, double processBottleneckUtilization, Map<String, Double> processUtilizationSummary, double deferredValueMusd, double deferredValueNpvMusd, String summary) {
        this.periodName = periodName;
        this.year = year;
        this.baseRequest = baseRequest;
        this.acceptedBase = acceptedBase;
        this.scheduledSatellite = scheduledSatellite;
        this.deferredIntoPeriod = deferredIntoPeriod;
        this.satelliteRequest = satelliteRequest;
        this.acceptedSatellite = acceptedSatellite;
        this.heldBackSatellite = heldBackSatellite;
        this.deferredToNextPeriod = deferredToNextPeriod;
        this.satelliteAllocationScale = satelliteAllocationScale;
        this.nameplateBottleneck = nameplateBottleneck;
        this.processModelUsed = processModelUsed;
        this.processCapacityAvailable = processCapacityAvailable;
        this.processBottleneck = processBottleneck;
        this.processBottleneckUtilization = processBottleneckUtilization;
        this.processUtilizationSummary = new LinkedHashMap<String, Double>(processUtilizationSummary);
        this.deferredValueMusd = deferredValueMusd;
        this.deferredValueNpvMusd = deferredValueNpvMusd;
        this.summary = summary;
    }

    public String getPeriodName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getYear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getBaseRequest() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getAcceptedBase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getScheduledSatellite() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getDeferredIntoPeriod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getSatelliteRequest() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getAcceptedSatellite() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getHeldBackSatellite() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionLoad getDeferredToNextPeriod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSatelliteAllocationScale() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getNameplateBottleneck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isProcessModelUsed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isProcessCapacityAvailable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getProcessBottleneck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProcessBottleneckUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPrimaryBottleneck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getProcessUtilizationSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeferredValueMusd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeferredValueNpvMusd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
