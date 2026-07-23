/*
 * PhaseSrkEos.java
 *
 * Created on 3. juni 2000, 14:38
 */
package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentEosInterface;
import neqsim.thermo.component.ComponentSrkvolcor;

/**
 * PhasePrEosvolcor class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseSrkEosvolcor extends PhaseSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double loc_C = 0;

    private double CT;

    public double C;

    public double Ctot = 0;

    private double[] cachedCi;

    private double[] cachedCiT;

    private double[][] cachedCij;

    /**
     * Creates new PhaseSrkEos.
     */
    public PhaseSrkEosvolcor() {
        thermoPropertyModelName = "SRK-EoS-volcorr";
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCTT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcf() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // note that in future the next thre lines should be modified to handle various mixing rules for
    // the translation
    public double getcij(ComponentEosInterface compArray, ComponentEosInterface compArray2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getcijT(ComponentEosInterface compArray, ComponentEosInterface compArray2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getcijTT(ComponentSrkvolcor compi, ComponentSrkvolcor compj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // @Override
    public double calcCi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void ensureCiCache(int numbcomp) {
        if (cachedCi != null && cachedCi.length >= numbcomp) {
            return;
        }
        cachedCi = new double[numbcomp];
        ComponentEosInterface[] compArray = (ComponentEosInterface[]) this.getcomponentArray();
        double totalMolesInPhase = getNumberOfMolesInPhase();
        for (int i = 0; i < numbcomp; i++) {
            double CiVal = 0.0;
            for (int j = 0; j < numbcomp; j++) {
                CiVal += compArray[j].getNumberOfMolesInPhase() * getcij(compArray[i], compArray[j]);
            }
            cachedCi[i] = (2.0 * CiVal - getC()) / totalMolesInPhase;
        }
    }

    private void ensureCiTCache(int numbcomp) {
        if (cachedCiT != null && cachedCiT.length >= numbcomp) {
            return;
        }
        cachedCiT = new double[numbcomp];
        ComponentEosInterface[] compArray = (ComponentEosInterface[]) this.getcomponentArray();
        double totalMolesInPhase = getNumberOfMolesInPhase();
        for (int i = 0; i < numbcomp; i++) {
            double CiTVal = 0.0;
            for (int j = 0; j < numbcomp; j++) {
                CiTVal += compArray[j].getNumberOfMolesInPhase() * getcijT(compArray[i], compArray[j]);
            }
            cachedCiT[i] = (2.0 * CiTVal - getCT()) / totalMolesInPhase;
        }
    }

    private void ensureCijCache(int numbcomp) {
        if (cachedCij != null && cachedCij.length >= numbcomp) {
            return;
        }
        cachedCij = new double[numbcomp][numbcomp];
        ComponentEosInterface[] compArray = (ComponentEosInterface[]) this.getcomponentArray();
        double totalMolesInPhase = getNumberOfMolesInPhase();
        for (int i = 0; i < numbcomp; i++) {
            for (int j = 0; j < numbcomp; j++) {
                double cij = getcij(compArray[i], compArray[j]);
                cachedCij[i][j] = (2.0 * cij - ((ComponentSrkvolcor) compArray[i]).getCi() - ((ComponentSrkvolcor) compArray[j]).getCi()) / totalMolesInPhase;
            }
        }
    }

    public double calcCT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcC(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double loc_C() {
        return loc_C;
    }

    public double getc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double gV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double gVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double gVVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fVVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // derivative of small g with regards to b
    // problem with the loc_b in gb(),gc()-->it says that it is not visible and I think this is
    // because loc_B is marked as private
    // in PhaseEoS...so for now I switch it to getb and we will see
    @Override
    public double gb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // derivative of small g with regards to c
    public double gc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // derivative of small f with regards to c-->equal to fv
    public double fc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of small f with regards to cc-->equal to fvv
    public double fcc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of small f with regards to bc-->equal to fvv
    public double fbc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of small f with regards to cv-->equal to fvv
    public double fcv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of small f with regards to bv-->
    @Override
    public double fBV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of small f with regards to bb-->
    @Override
    public double fBB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of small g with regards to bv-->
    @Override
    public double gBV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of small g with regards to bb-->
    @Override
    public double gBB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of small g with regards to bc-->
    public double gBC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of small g with regards to cv-->
    public double gCV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of small g with regards to cc-->
    public double gCC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Below are the partial derivatives of F with regards to model parameters
    @Override
    public double F() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // derivative of big F with regards to C
    // @Override
    public double FC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FnC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FTC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FCV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FCC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FCD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhaseSrkEosvolcor clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
