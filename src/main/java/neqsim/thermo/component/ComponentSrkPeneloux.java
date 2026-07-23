package neqsim.thermo.component;

import neqsim.thermo.component.attractiveeosterm.AttractiveTermSrk;

/**
 * ComponentSrkPeneloux class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentSrkPeneloux extends ComponentSrk {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double factTemp = Math.pow(2.0, 1.0 / 3.0);

    /**
     * Constructor for ComponentSrkPeneloux.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentSrkPeneloux(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        a = 1.0 / (9.0 * (Math.pow(2.0, 1.0 / 3.0) - 1.0)) * R * R * criticalTemperature * criticalTemperature / criticalPressure;
        b = (Math.pow(2.0, 1.0 / 3.0) - 1.0) / 3.0 * R * criticalTemperature / criticalPressure;
        // double volCorr = getVolumeCorrection() / 1.0e5 * 0.0;
        // b -= volCorr;
        delta1 = 1.0;
        delta2 = 0.0;
        // System.out.println("a " + a);
        // attractiveParameter = new AttractiveTermSchwartzentruber(this);
        setAttractiveParameter(new AttractiveTermSrk(this));
        double[] surfTensInfluenceParamtemp = { -0.7708158524, 0.4990571549, 0.8645478315, -0.3509810630, -0.1611763157 };
        this.surfTensInfluenceParam = surfTensInfluenceParamtemp;
    }

    /**
     * Constructor for ComponentSrkPeneloux.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentSrkPeneloux(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    @Override
    public ComponentSrkPeneloux clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumeCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
