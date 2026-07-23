package neqsim.pvtsimulation.flowassurance;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Solid solution model for the (Ba,Sr)SO4 system.
 *
 * <p>
 * In oilfield systems, barium and strontium sulphate co-precipitate as a solid solution rather than as separate pure
 * phases. This class implements the regular solution model of Hanor (2000) and Prieto et al. (1993) to compute the
 * composition of the co-precipitated solid and the effective saturation index.
 * </p>
 *
 * <p>
 * The solid is modeled as a two-component regular solution: BaSO4 (barite) and SrSO4 (celestite) with a Margules
 * interaction parameter. The equilibrium condition is:
 * </p>
 *
 * <pre>
 * {@code
 * x_Ba * gamma_Ba(s) * Ksp_BaSO4 = a_Ba2+ * a_SO42-
 * x_Sr * gamma_Sr(s) * Ksp_SrSO4 = a_Sr2+ * a_SO42-
 * }
 * </pre>
 *
 * <p>
 * where x_Ba + x_Sr = 1 in the solid phase, and gamma values are from the Margules one-parameter model.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class BariteCelestiteSolidSolution implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Margules parameter W/(RT) for (Ba,Sr)SO4 solid solution. Typical value 2.1-2.5 from Prieto et al. (1993).
     * Dimensionless (W/RT at 25°C).
     */
    private double margules = 2.3;

    /**
     * Temperature in Kelvin.
     */
    private double temperatureK = 298.15;

    /**
     * Aqueous Ba2+ activity (mol/kg * gamma).
     */
    private double aBa = 0.0;

    /**
     * Aqueous Sr2+ activity (mol/kg * gamma).
     */
    private double aSr = 0.0;

    /**
     * Aqueous SO4 2- activity (mol/kg * gamma).
     */
    private double aSO4 = 0.0;

    /**
     * Ksp of pure BaSO4 at current T.
     */
    private double kspBaSO4 = 1.08e-10;

    /**
     * Ksp of pure SrSO4 at current T.
     */
    private double kspSrSO4 = 3.44e-7;

    /**
     * Mole fraction of BaSO4 in the solid solution.
     */
    private double xBa = 0.5;

    /**
     * Total saturation index of the solid solution.
     */
    private double totalSI = 0.0;

    /**
     * Whether calculation has been performed.
     */
    private boolean calculated = false;

    /**
     * Creates a new BariteCelestiteSolidSolution model.
     */
    public BariteCelestiteSolidSolution() {
    }

    public void setMargules(double w) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double TK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAqueousActivities(double actBa, double actSr, double actSO4) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEndMemberKsp(double kspBa, double kspSr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Objective function for xBa solver.
     *
     * @param x candidate xBa
     * @return F(x) - should be zero at equilibrium
     */
    private double objectiveFunction(double x) {
        double xSr = 1.0 - x;
        double gammaBa = solidActivityCoefficient(x);
        double gammaSr = solidActivityCoefficient(xSr);
        double rBa = aBa * aSO4 / (kspBaSO4 * x * gammaBa);
        double rSr = aSr * aSO4 / (kspSrSO4 * xSr * gammaSr);
        return rBa - rSr;
    }

    /**
     * Margules one-parameter activity coefficient for the solid phase.
     *
     * <pre>
     * {@code
     * ln(gamma_i) = W * (1 - x_i) ^ 2
     * }
     * </pre>
     *
     * @param xi mole fraction of component i in solid
     * @return activity coefficient
     */
    private double solidActivityCoefficient(double xi) {
        double xj = 1.0 - xi;
        return Math.exp(margules * xj * xj);
    }

    public double getBaSO4MoleFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSrSO4MoleFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalSaturationIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
