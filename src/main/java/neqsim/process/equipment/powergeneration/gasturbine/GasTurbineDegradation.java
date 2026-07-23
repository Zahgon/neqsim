package neqsim.process.equipment.powergeneration.gasturbine;

import java.io.Serializable;

/**
 * Simple two-component degradation model for an industrial gas turbine.
 *
 * <p>
 * <b>Recoverable losses</b> (compressor fouling) accumulate at roughly 0.04 % heat-rate penalty per 100 fired hours and
 * are reset by an offline water wash. They are capped at a configurable maximum (default 4 %) which normally triggers
 * an unscheduled wash.
 * </p>
 *
 * <p>
 * <b>Non-recoverable losses</b> (blade erosion, tip-clearance opening, coating wear) accumulate at roughly 1 % per
 * major overhaul interval (~25 000 fired hours for an aero-derivative) and are only reset by a hot section / major
 * overhaul.
 * </p>
 *
 * <p>
 * The model is deliberately simple — sufficient for screening NPV studies comparing fleet replacement options. For
 * detailed performance contracts use the OEM degradation model instead.
 * </p>
 *
 * @author neqsim
 * @version $Id: $Id
 */
public class GasTurbineDegradation implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    private double hoursSinceWash = 0.0;

    private double hoursSinceOverhaul = 0.0;

    private double recoverableRatePerHour = 0.04 / 100.0 / 100.0;

    private double recoverableCapFraction = 0.04;

    private double nonRecoverableRatePerHour = 0.01 / 25000.0;

    private double nonRecoverableCapFraction = 0.05;

    /**
     * Create a degradation model with default coefficients (aero-derivative).
     */
    public GasTurbineDegradation() {
    }

    public double getRecoverablePenalty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNonRecoverablePenalty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalHeatRatePenalty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPowerDerateFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addFiredHours(double hours) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void offlineWash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void majorOverhaul() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHoursSinceWash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHoursSinceWash(double hoursSinceWash) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHoursSinceOverhaul() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHoursSinceOverhaul(double hoursSinceOverhaul) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRecoverableRates(double ratePerHour, double capFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNonRecoverableRates(double ratePerHour, double capFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
