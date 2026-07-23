package neqsim.process.fielddevelopment.integrated;

import java.io.Serializable;
import java.util.Arrays;

/**
 * Well deliverability curve - a fast, monotone surrogate of a well's combined IPR + VLP behaviour.
 *
 * <p>
 * Commercial integrated-production tools (Petex GAP, Schlumberger Pipesim) decouple the expensive inflow/lift physics
 * from the network pressure-flow solve by precomputing a deliverability curve (a VFP table reduced to wellhead pressure
 * vs. surface rate). This class plays the same role inside {@link NetworkNewtonSolver}: it stores rate as a strictly
 * decreasing function of wellhead (or sandface) back-pressure so the network solver can evaluate flows and derivatives
 * cheaply and robustly, without re-running a full {@code WellSystem} flash inside every Jacobian perturbation.
 * </p>
 *
 * <h2>Conventions</h2>
 * <ul>
 * <li>Pressures are in bara (ascending order).</li>
 * <li>Rates are surface volumetric rate in Sm3/day (non-increasing as pressure rises).</li>
 * <li>At or above the shut-in (no-flow) pressure the rate is zero.</li>
 * <li>Below the lowest tabulated pressure the curve is extrapolated towards the absolute open-flow potential
 * (AOFP).</li>
 * </ul>
 *
 * <h2>Construction</h2>
 * <ul>
 * <li>{@link #fromArrays(double[], double[])} - from sampled or measured (pressure, rate) pairs.</li>
 * <li>{@link #fromVogel(double, double)} - from an absolute open-flow potential and shut-in pressure using a Vogel-like
 * quadratic shape.</li>
 * <li>{@link #fromWellSystem(neqsim.process.equipment.reservoir.WellSystem, double, double, int)} - by sampling a fully
 * configured integrated well model.</li>
 * </ul>
 *
 * @author NeqSim
 * @version 1.0
 * @see NetworkNewtonSolver
 * @see WellBranch
 */
public class WellDeliverabilityCurve implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Wellhead/back pressures in bara, strictly ascending.
     */
    private final double[] pressure;

    /**
     * Surface rate in Sm3/day, non-increasing with pressure.
     */
    private final double[] rate;

    /**
     * Shut-in (no-flow) pressure in bara.
     */
    private final double shutInPressure;

    /**
     * Absolute open-flow potential (rate at zero back-pressure) in Sm3/day.
     */
    private final double aofp;

    /**
     * Creates a deliverability curve from tabulated (pressure, rate) points.
     *
     * @param pressureBara wellhead/back pressures in bara, ascending; length &ge; 2
     * @param rateSm3PerDay surface rate in Sm3/day for each pressure; non-increasing
     */
    public WellDeliverabilityCurve(double[] pressureBara, double[] rateSm3PerDay) {
        if (pressureBara == null || rateSm3PerDay == null) {
            throw new IllegalArgumentException("pressure and rate arrays must not be null");
        }
        if (pressureBara.length != rateSm3PerDay.length) {
            throw new IllegalArgumentException("pressure and rate arrays must have equal length");
        }
        if (pressureBara.length < 2) {
            throw new IllegalArgumentException("at least two points are required");
        }
        this.pressure = Arrays.copyOf(pressureBara, pressureBara.length);
        this.rate = Arrays.copyOf(rateSm3PerDay, rateSm3PerDay.length);
        for (int i = 1; i < this.pressure.length; i++) {
            if (this.pressure[i] <= this.pressure[i - 1]) {
                throw new IllegalArgumentException("pressure array must be strictly ascending");
            }
        }
        // Shut-in pressure: first pressure where rate reaches zero, else top of table.
        double shutIn = this.pressure[this.pressure.length - 1];
        for (int i = 0; i < this.rate.length; i++) {
            if (this.rate[i] <= 0.0) {
                shutIn = this.pressure[i];
                break;
            }
        }
        this.shutInPressure = shutIn;
        // AOFP: extrapolate to zero pressure from the two lowest points.
        double slope = (this.rate[1] - this.rate[0]) / (this.pressure[1] - this.pressure[0]);
        this.aofp = Math.max(this.rate[0] - slope * this.pressure[0], this.rate[0]);
    }

    public static WellDeliverabilityCurve fromArrays(double[] pressureBara, double[] rateSm3PerDay) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static WellDeliverabilityCurve fromVogel(double aofpSm3PerDay, double shutInPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static WellDeliverabilityCurve fromWellSystem(neqsim.process.equipment.reservoir.WellSystem well, double minWellheadPressureBara, double maxWellheadPressureBara, int nPoints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double rateAt(double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double slopeAt(double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShutInPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAbsoluteOpenFlowPotential() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
