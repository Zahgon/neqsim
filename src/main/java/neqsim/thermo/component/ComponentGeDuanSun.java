package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseGE;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentGeDuanSun class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentGeDuanSun extends ComponentGE {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double r = 0;

    double q = 0;

    /**
     * Constructor for ComponentGeDuanSun.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentGeDuanSun(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double[][] HValpha, double[][] HVgij) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double[][] HValpha, double[][] HVgij, double[][] intparam, String[][] mixRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGammaNRTL(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double[][] HValpha, double[][] HVgij) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public double getHenryCoef(double temperature) { // System.out.println("henry " + //
   * Math.exp(henryCoefParameter[0]+henryCoefParameter[1]/temperature+
   * henryCoefParameter[2]*Math.log(temperature)+henryCoefParameter[3]*temperature )*100*0.01802); if
   * (componentName.equals("CO2")) { // return } return super.getHenryCoef(temperature); }
   */
    @Override
    public double fugcoef(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /////////////////////////////////////////////////////
    public double getGammaPitzer(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double salinity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /////////////////////////////////////////////////////
    /*
   * public double fugcoefDiffPres(PhaseInterface phase, int numberOfComponents, double temperature, double pressure,
   * PhaseType pt){ dfugdp = (Math.log(fugcoef(phase, numberOfComponents, temperature, pressure+0.01,
   * pt))-Math.log(fugcoef(phase, numberOfComponents, temperature, pressure-0.01, pt)))/0.02; return dfugdp; }
   *
   * public double fugcoefDiffTemp(PhaseInterface phase, int numberOfComponents, double temperature, double pressure,
   * PhaseType pt){ dfugdt = (Math.log(fugcoef(phase, numberOfComponents, temperature+0.01, pressure,
   * pt))-Math.log(fugcoef(phase, numberOfComponents, temperature-0.01, pressure, pt)))/0.02; return dfugdt; }
   */
    public double getr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getq() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
