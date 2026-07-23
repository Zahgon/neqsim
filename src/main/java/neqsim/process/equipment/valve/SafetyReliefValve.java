package neqsim.process.equipment.valve;

import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.valve.SafetyValveMechanicalDesign;

/**
 * Safety/Relief Valve built on top of ThrottlingValve.
 *
 * <p>
 * Features: - Set pressure, overpressure (relieving threshold), blowdown (reseat). - Opening laws: SNAP (pop) or
 * MODULATING, with hysteresis. - Backpressure de-rating: Conventional, Balanced Bellows, Pilot Modulating. - Transient
 * anti-chatter: first-order inertia, min open/close dwell, lift rate limit.
 *
 * Assumptions: - Pressures in bar(a) as typically used in NeqSim SystemInterface. - Cv mapping is linear w.r.t.
 * opening; replace with vendor lift curve if available.
 * </p>
 *
 * @author esol
 */
public class SafetyReliefValve extends ThrottlingValve {

    private static final long serialVersionUID = 1L;

    private static final double EPS = 1e-9;

    private static final double LARGE_TIME_SEC = 1e9;

    private static final double ATM_PRESSURE_BAR = 1.01325;

    public enum ValveType {

        CONVENTIONAL, BALANCED_BELLOWS, PILOT_MODULATING
    }

    public enum OpeningLaw {

        SNAP, MODULATING
    }

    // ---- PSV parameters (SI-ish; bar for pressure) ----
    // set pressure (bara)
    private double setPressureBar = 10.0;

    // 10% overpressure => full lift
    private double overpressureFrac = 0.10;

    // reseat at Pset*(1 - blowdown)
    private double blowdownFrac = 0.07;

    // Cv at full lift (vendor)
    private double ratedCv = 100.0;

    // discharge/capacity factor (folded into Cv)
    private double kd = 0.975;

    // capacity cap due to backpressure
    private double kbMax = 1.0;

    // capacity penalty ~ f(P2/P1)
    private double backpressureSensitivity = 0.15;

    // numerical floor when open (e.g., 0.02)
    private double minStableOpenFrac = 0.0;

    private ValveType valveType = ValveType.CONVENTIONAL;

    private OpeningLaw openingLaw = OpeningLaw.SNAP;

    // ---- State & timers (hysteresis / anti-chatter) ----
    // current lift 0..1
    private double openFraction = 0.0;

    private boolean wasOpenLastStep = false;

    private double timeSinceOpenSec = LARGE_TIME_SEC;

    private double timeSinceCloseSec = LARGE_TIME_SEC;

    // ---- Transient dynamics ----
    // opening time constant [s]
    private double tauOpenSec = 0.15;

    // closing time constant [s]
    private double tauCloseSec = 0.40;

    // minimum dwell when opened [s]
    private double minOpenTimeSec = 0.50;

    // minimum dwell when closed [s]
    private double minCloseTimeSec = 0.20;

    // |d(lift)/dt| limit [1/s]
    private double maxLiftRatePerSec = 3.0;

    /**
     * Constructor for SafetyReliefValve.
     */
    public SafetyReliefValve() {
        super("SafetyReliefValve");
    }

    /**
     * Constructor for SafetyReliefValve.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public SafetyReliefValve(String name, StreamInterface inletStream) {
        super(name, inletStream);
        valveMechanicalDesign = new SafetyValveMechanicalDesign(this);
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ---------------- Getters / Setters ----------------
    public double getSetPressureBar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSetPressureBar(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverpressureFrac() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOverpressureFrac(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBlowdownFrac() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBlowdownFrac(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatedCv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedCv(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setKd(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKbMax() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setKbMax(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBackpressureSensitivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBackpressureSensitivity(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinStableOpenFrac() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinStableOpenFrac(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValveType getValveType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setValveType(ValveType t) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OpeningLaw getOpeningLaw() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOpeningLaw(OpeningLaw law) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOpenFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTauOpenSec(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTauCloseSec(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinOpenTimeSec(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinCloseTimeSec(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxLiftRatePerSec(double v) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ---------------- Internals ----------------
    private double relievingPressureBar() {
        return setPressureBar * (1.0 + overpressureFrac);
    }

    private double reseatPressureBar() {
        return setPressureBar * (1.0 - blowdownFrac);
    }

    private double computeOpeningFraction(double pUpBar) {
        final double pRel = relievingPressureBar();
        final double pReseat = reseatPressureBar();
        double frac;
        switch(openingLaw) {
            case SNAP:
                if (pUpBar >= pRel) {
                    frac = 1.0;
                } else if (wasOpenLastStep && pUpBar > pReseat) {
                    // Ramp within band to reduce numerical jerk
                    frac = (pUpBar - setPressureBar) / Math.max(EPS, (pRel - setPressureBar));
                    frac = Math.max(frac, minStableOpenFrac);
                } else if (pUpBar <= pReseat) {
                    frac = 0.0;
                } else {
                    // not previously open → stay closed until pRel
                    frac = 0.0;
                }
                break;
            case MODULATING:
            default:
                if (wasOpenLastStep && pUpBar <= pReseat)
                    return 0.0;
                if (pUpBar <= setPressureBar)
                    return 0.0;
                if (pUpBar >= pRel)
                    return 1.0;
                frac = (pUpBar - setPressureBar) / Math.max(EPS, (pRel - setPressureBar));
                break;
        }
        return Math.max(0.0, Math.min(1.0, frac));
    }

    private double capacityBackpressureFactor(double pUpBar, double pDownBar) {
        if (pUpBar <= 0.0)
            return 1.0;
        double ratio = Math.max(0.0, Math.min(1.0, pDownBar / pUpBar));
        double kb;
        switch(valveType) {
            case CONVENTIONAL:
                kb = 1.0 - backpressureSensitivity * ratio;
                break;
            case BALANCED_BELLOWS:
                // tiny effect
                kb = 1.0 - 0.05 * backpressureSensitivity * ratio;
                break;
            case PILOT_MODULATING:
            default:
                kb = 1.0 - 0.5 * backpressureSensitivity * ratio;
                break;
        }
        kb = Math.max(0.0, Math.min(kbMax, kb));
        return kb;
    }

    private void applyOpeningToCv(double openFrac, double kb) {
        double effectiveCv = ratedCv * openFrac * kd * kb;
        if (effectiveCv <= 0.0) {
            setCv(0.0);
            setPercentValveOpening(0.0);
        } else {
            setCv(effectiveCv);
            setPercentValveOpening(Math.max(0.0, Math.min(100.0, openFrac * 100.0)));
        }
    }

    // ---------------- Steady-state ----------------
    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double ensureBar(double pressure) {
        return pressure > 1e3 ? pressure / 1e5 : pressure;
    }

    // ---------------- Transient with inertia & anti-chatter ----------------
    @Override
    public void runTransient(double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ---------------- Quick configurators ----------------
    public SafetyReliefValve configureConventionalSnap(double psetBar, double overFrac, double blowFrac, double cvRated) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SafetyReliefValve configureBalancedModulating(double psetBar, double overFrac, double blowFrac, double cvRated) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Handy monitors
    public double getRelievingPressureBar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReseatPressureBar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
