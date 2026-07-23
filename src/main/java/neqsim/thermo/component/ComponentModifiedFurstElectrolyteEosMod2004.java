/*
 * ComponentModifiedFurstElectrolyteEosMod2004.java
 *
 * Created on 26. februar 2001, 17:59
 */
package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseModifiedFurstElectrolyteEosMod2004;

/**
 * ComponentModifiedFurstElectrolyteEosMod2004 class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentModifiedFurstElectrolyteEosMod2004 extends ComponentSrk {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double Wi = 0;

    double WiT = 0.0;

    double epsi = 0;

    double epsiV = 0;

    double epsIonici = 0;

    double epsIoniciV = 0;

    double dEpsdNi = 0;

    double ionicCoVolume = 0;

    double solventdiElectricdn = 0.0;

    double solventdiElectricdndT = 0;

    double diElectricdn = 0;

    double diElectricdndV = 0;

    double diElectricdndT = 0;

    double bornterm = 0;

    double alphai = 0.0;

    double alphaiT = 0.0;

    double alphaiV = 0.0;

    double XLRi = 0.0;

    double XBorni = 0.0;

    double sr2On = 1.0;

    double lrOn = 1.0;

    double bornOn = 1.0;

    /**
     * Constructor for ComponentModifiedFurstElectrolyteEosMod2004.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentModifiedFurstElectrolyteEosMod2004(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        ionicCoVolume = this.getIonicDiameter();
        if (ionicCharge != 0) {
            setIsIon(true);
        }
        b = ionicCharge != 0 ? (neqsim.thermo.util.constants.FurstElectrolyteConstants.furstParams[0] * Math.pow(getIonicDiameter(), 3.0) + neqsim.thermo.util.constants.FurstElectrolyteConstants.furstParams[1]) * 1e5 : b;
        a = ionicCharge != 0 ? 1.0e-35 : a;
        setAttractiveParameter(new neqsim.thermo.component.attractiveeosterm.AttractiveTermSchwartzentruber(this));
        lennardJonesMolecularDiameter = ionicCharge != 0 ? Math.pow((6.0 * b / 1.0e5) / (pi * avagadroNumber), 1.0 / 3.0) * 1e10 : lennardJonesMolecularDiameter;
    }

    /**
     * Constructor for ComponentModifiedFurstElectrolyteEosMod2004.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentModifiedFurstElectrolyteEosMod2004(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    public void initFurstParam() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ComponentModifiedFurstElectrolyteEosMod2004 clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calca() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void Finit(PhaseInterface phase, double temp, double pres, double totMoles, double beta, int numberOfComponents, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dAlphaLRdndn(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Long Range term equations and derivatives
    public double dFLRdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFLRdNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFLRdNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFLRdNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcXLRdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FLRN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSolventdiElectricdn(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSolventdiElectricdndn(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSolventdiElectricdndT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdiElectricdn(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdiElectricdndV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdiElectricdndn(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdiElectricdndT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // a little simplified
    public double calcGammaLRdn(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Short Range term equations and derivatives
    public double dFSR2dN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFSR2dNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFSR2dNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFSR2dNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dEpsdNi(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dEpsdNidV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dEpsIonicdNi(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dEpsIonicdNidV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Born term equations and derivatives
    public double dFBorndN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIonicCoVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDielectricConstantdn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSolventDiElectricConstantdn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBornVal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEpsi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEpsIonici() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAlphai() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getXLRi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getXBorni() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
