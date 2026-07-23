/*
 * PhaseUMRCPAvolcor.java
 */
package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentEosInterface;
import neqsim.thermo.component.ComponentUMRCPAvolcor;

/**
 * PhaseUMRCPAvolcor class.
 *
 * <p>
 * Volume-translated UMR-CPA phase. It keeps the full UMR-CPA solve pipeline (PR physical term with UMR/UNIFAC mixing,
 * Mathias-Copeman alpha and the Wertheim association term) inherited from {@link PhaseUMRCPA} and adds a consistent
 * per-component Peneloux volume translation by overriding the reduced residual Helmholtz energy primitives in the same
 * way as {@link PhasePrEosvolcor}.
 * </p>
 *
 * <p>
 * The translation parameter C (extensive) is introduced into the cubic g- and f-functions and into every
 * volume/temperature/mole derivative used by the solver and property routines. Because {@link PhaseEos#getF()} reads
 * the cached g and f values that are populated from the overridden {@link #calcg()} and {@link #calcf()} during
 * {@code init}, the translation propagates automatically into the residual Helmholtz energy. The temperature
 * derivatives, however, are augmented explicitly with the C-temperature cross terms (FC, FTC, FCC, FCD) and the CPA
 * contribution, so density, fugacity coefficients and density-derived caloric/acoustic properties are all consistent
 * with the translated volume.
 * </p>
 *
 * <p>
 * The translation acts only on the cubic part (Option A): the association term is evaluated on the physical co-volume b
 * and on the (translated) physical molar volume returned by the solver. The per-component translation c equals the
 * inherited UMR-CPA Peneloux shift (PR shift for non-associating compounds, zero for associating compounds until a
 * UMR-CPA Rackett Z is regressed).
 * </p>
 *
 * <p>
 * Note: the cubic translation machinery is duplicated from {@link PhasePrEosvolcor} because Java single inheritance
 * prevents reusing both the UMR-CPA solver and the PRvolcor cubic phase. Keep the two implementations in sync if either
 * is changed.
 * </p>
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseUMRCPAvolcor extends PhaseUMRCPA {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Extensive volume translation parameter C [m^3].
     */
    double loc_C = 0;

    /**
     * Temperature derivative of the extensive translation parameter dC/dT.
     */
    private double CT;

    /**
     * Extensive volume translation parameter (mixing-rule result).
     */
    public double C;

    /**
     * Total extensive volume translation parameter.
     */
    public double Ctot = 0;

    private double[] cachedCi;

    private double[] cachedCiT;

    private double[][] cachedCij;

    /**
     * Creates new PhaseUMRCPAvolcor.
     */
    public PhaseUMRCPAvolcor() {
        thermoPropertyModelName = "UMR-CPA-volcorr";
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhaseUMRCPAvolcor clone() {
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

    public double getcij(ComponentEosInterface compArray, ComponentEosInterface compArray2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getcijT(ComponentEosInterface compArray, ComponentEosInterface compArray2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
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
                cachedCij[i][j] = (2.0 * cij - ((ComponentUMRCPAvolcor) compArray[i]).getCi() - ((ComponentUMRCPAvolcor) compArray[j]).getCi()) / totalMolesInPhase;
            }
        }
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

    @Override
    public double gb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double gc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fcc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fbc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fcv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fBV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fBB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double gBV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double gBB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double gBC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double gCV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double gCC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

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
    public double dFdV() {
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
    public double dFdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
