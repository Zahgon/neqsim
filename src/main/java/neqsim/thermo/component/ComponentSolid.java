/*
 * SolidComponent.java
 *
 * Created on 18. august 2001, 12:45
 */
package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.util.database.NeqSimDataBase;

/**
 * ComponentSolid class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ComponentSolid extends ComponentSrk {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double dpdt = 1.0;

    double SolidFug = 0.0;

    double PvapSolid = 0.0;

    double PvapSoliddT = 0.0;

    double solvol = 0.0;

    double soldens = 0.0;

    boolean CCequation = true;

    boolean AntoineSolidequation = true;

    double pureCompFug = 0.0;

    /**
     * Reference phase containing only this single component, i.e., mixing rules are not relevant.
     */
    PhaseInterface refPhase = null;

    /**
     * Constructor for ComponentSolid.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentSolid(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    @Override
    public double fugcoef(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fugcoef(double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fugcoef2(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // public double dfugdt(PhaseInterface phase, int numberOfComps, double temp, double pres){
    // if(componentName.equals("water")){
    // // double solvol = 1.0/getPureComponentSolidDensity(getMeltingPointTemperature())*molarMass;
    // double solvol = 1.0/(780*0.92)*getMolarMass();
    // dfugdt =
    // Math.log((getSolidVaporPressuredT(temp)*Math.exp(solvol/(R*temp)*(pres-getSolidVaporPressure(temp))))/pres);
    // }
    // else if(componentName.equals("MEG")){
    // double solvol = 1.0/getPureComponentSolidDensity(getMeltingPointTemperature())*molarMass;
    // dfugdt = Math.log((getSolidVaporPressuredT(temp))/pres);
    // }
    // else if(componentName.equals("S8")){
    // double solvol = 1.0/(1800.0)*getMolarMass();
    // dfugdt =
    // Math.log((getSolidVaporPressuredT(temp)*10*Math.exp(solvol/(R*temp)*(pres-getSolidVaporPressure(temp)*10)))/pres);
    // }
    // else dfugdt=0;
    // return dfugdt;
    // }
    // public double getdpdt() {
    // return dpdt;
    // }
    public double getMolarVolumeSolid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolidRefFluidPhase(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVolumeCorrection2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
