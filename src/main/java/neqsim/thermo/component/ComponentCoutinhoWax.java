package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * Wax component model based on the Coutinho predictive UNIQUAC approach.
 *
 * <p>
 * Implements the solid-liquid equilibrium model of Coutinho (1998, 2001) for wax precipitation in petroleum fluids. The
 * model uses the UNIQUAC local composition framework for the solid-phase activity coefficient, with predictive
 * interaction parameters derived from the Hildebrand-Scatchard regular solution theory and the Wilson equation for the
 * liquid phase.
 * </p>
 *
 * <p>
 * The solid-liquid equilibrium condition for each component i is:
 * </p>
 *
 * <pre>
 * ln(x_i ^ s * gamma_i ^ s) = ln(x_i ^ l * gamma_i ^ l) - (DeltaH_f_i / (R * T)) * (1 - T / T_f_i)
 *     + (DeltaCp_SL_i / R) * (T_f_i / T - 1 - ln(T_f_i / T))
 * </pre>
 *
 * <p>
 * The solid-phase activity coefficient is calculated using the predictive UNIQUAC equation with combinatorial and
 * residual contributions. The UNIQUAC interaction parameters lambda_ij for the solid phase are estimated from the
 * sublimation enthalpies of pure components.
 * </p>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>Coutinho, J.A.P., "Predictive UNIQUAC: A New Model for the Description of Multiphase Solid-Liquid Equilibria in
 * Complex Hydrocarbon Mixtures," Ind. Eng. Chem. Res., 37, 4870-4875, 1998.</li>
 * <li>Coutinho, J.A.P. and Daridon, J.-L., "Low-Pressure Modeling of Wax Formation in Crude Oils," Energy &amp; Fuels,
 * 15, 1454-1460, 2001.</li>
 * <li>Coutinho, J.A.P. and Stenby, E.H., "Predictive Local Composition Models for Solid/Liquid Equilibrium in n-Alkane
 * Systems," Ind. Eng. Chem. Res., 35, 918-925, 1996.</li>
 * </ul>
 *
 * @author NeqSim
 * @version 1.0
 */
public class ComponentCoutinhoWax extends ComponentSolid {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentCoutinhoWax.class);

    /**
     * Coordination number for UNIQUAC model. Standard value is 10 as recommended by Abrams and Prausnitz (1975).
     */
    private static final double Z_COORD = 10.0;

    /**
     * Constructor for ComponentCoutinhoWax.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentCoutinhoWax(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    @Override
    public double fugcoef(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoef2(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcLnGammaUNIQUAC(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcLambdaIJ(PhaseInterface phase1, int comp1, int comp2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSublimationEnthalpy(PhaseInterface phase1, int compIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Estimates the effective carbon number for a component.
     *
     * <p>
     * Uses the molecular weight to estimate carbon number, assuming the component is approximately an n-alkane (CnH2n+2):
     * MW = 14.027 * n + 2.016.
     * </p>
     *
     * @param comp Component interface
     * @return Estimated carbon number
     */
    private double getCarbonNumber(ComponentInterface comp) {
        // g/mol
        double mw = comp.getMolarMass() * 1000.0;
        double cn = (mw - 2.016) / 14.027;
        if (cn < 1.0) {
            cn = 1.0;
        }
        return cn;
    }
}
