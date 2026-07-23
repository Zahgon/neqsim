package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentCoutinhoWax;
import neqsim.thermo.component.ComponentWax;
import neqsim.thermo.component.ComponentWaxWilson;
import neqsim.thermo.component.ComponentWonWax;

/**
 * PhaseWax class.
 *
 * <p>
 * Supports multiple wax thermodynamic models selectable via {@link #setWaxComponentModel(String)}. Available models:
 * </p>
 * <ul>
 * <li><b>"Pedersen"</b> (default) - Simple Clausius-Clapeyron model (ComponentWax)</li>
 * <li><b>"Won"</b> - Won model with activity coefficient (ComponentWonWax)</li>
 * <li><b>"Wilson"</b> - Wilson local-composition model (ComponentWaxWilson)</li>
 * <li><b>"Coutinho"</b> - Predictive UNIQUAC model (ComponentCoutinhoWax)</li>
 * </ul>
 *
 * @author esol
 * @version $Id: $Id
 */
public class PhaseWax extends PhaseSolid {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * The selected wax component model name. Default is Pedersen (ComponentWax).
     */
    private String waxComponentModelName = "Pedersen";

    /**
     * Constructor for PhaseWax.
     */
    public PhaseWax() {
        setType(PhaseType.WAX);
    }

    @Override
    public PhaseWax clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaxComponentModel(String modelName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getWaxComponentModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
