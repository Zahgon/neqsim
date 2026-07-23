package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * Alternative alpha function for the Peng-Robinson EOS using a Soave-form m-factor.
 *
 * <p>
 * Uses the Soave (SRK) m-factor correlation applied within the PR EOS framework:
 *
 * <pre>
 *   m = 0.480 + 1.574 \omega - 0.176 \omega^2
 * </pre>
 *
 * <p>
 * <b>Note:</b> Despite the class name, this implements the Soave m-factor — NOT the standard PR76 m-factor and NOT the
 * Lee-Kesler BWR enthalpy method. {@link neqsim.thermo.system.SystemPrLeeKeslerEos} uses {@code attractiveTermNumber=1}
 * (standard PR76 alpha), not this class. This class is retained at dispatch index 21 for backward compatibility and
 * research purposes.
 *
 * <p>
 * The alpha function form is:
 *
 * <pre>
 *   \alpha(T) = \left[1 + m \left(1 - \sqrt{T / T_c}\right)\right]^2
 * </pre>
 *
 * @author Even Solbraa
 */
public class AttractiveTermPrLeeKesler extends AttractiveTermPr {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructs a Lee-Kesler alpha term for the given PR component.
     *
     * @param component the EOS component holding critical properties and acentric factor
     */
    public AttractiveTermPrLeeKesler(ComponentEosInterface component) {
        super(component);
        m = 0.480 + 1.574 * component.getAcentricFactor() - 0.176 * component.getAcentricFactor() * component.getAcentricFactor();
    }

    @Override
    public AttractiveTermPrLeeKesler clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setm(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
