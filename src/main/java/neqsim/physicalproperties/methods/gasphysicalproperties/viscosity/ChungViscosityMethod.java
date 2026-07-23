/*
 * ChungViscosityMethod.java
 *
 * Created on 1. august 2001, 12:44
 */
package neqsim.physicalproperties.methods.gasphysicalproperties.viscosity;

import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * ChungViscosityMethod class.
 *
 * @author esol
 * @version Method was checked on 2.8.2001 - seems to be correct - Even Solbraa
 */
public class ChungViscosityMethod extends Viscosity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    public double[] pureComponentViscosity;

    public double[] relativeViscosity;

    public double[] Fc;

    public double[] omegaVisc;

    protected double[] chungE = new double[10];

    protected double[][] chungHPcoefs = { { 6.324, 50.412, -51.680, 1189.0 }, { 1.210e-3, -1.154e-3, -6.257e-3, 0.03728 }, { 5.283, 254.209, -168.48, 3898.0 }, { 6.623, 38.096, -8.464, 31.42 }, { 19.745, 7.630, -14.354, 31.53 }, { -1.9, -12.537, 4.985, -18.15 }, { 24.275, 3.450, -11.291, 69.35 }, { 0.7972, 1.117, 0.01235, -4.117 }, { -0.2382, 0.06770, -0.8163, 4.025 }, { 0.06863, 0.3479, 0.5926, -0.727 } };

    /**
     * Constructor for ChungViscosityMethod.
     *
     * @param gasPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public ChungViscosityMethod(PhysicalProperties gasPhase) {
        super(gasPhase);
        pureComponentViscosity = new double[gasPhase.getPhase().getNumberOfComponents()];
        relativeViscosity = new double[gasPhase.getPhase().getNumberOfComponents()];
        Fc = new double[gasPhase.getPhase().getNumberOfComponents()];
        omegaVisc = new double[gasPhase.getPhase().getNumberOfComponents()];
    }

    @Override
    public double calcViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPureComponentViscosity(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initChungPureComponentViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
