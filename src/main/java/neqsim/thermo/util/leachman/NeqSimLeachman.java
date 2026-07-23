package neqsim.thermo.util.leachman;

import org.netlib.util.StringW;
import org.netlib.util.doubleW;
import org.netlib.util.intW;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * NeqSimLeachman class.
 *
 * @author victorigi99
 */
public class NeqSimLeachman {

    PhaseInterface phase = null;

    Leachman Leachman = new Leachman();

    /**
     * Constructor for NeqSimLeachman.
     */
    public NeqSimLeachman() {
    }

    /**
     * Constructor for NeqSimLeachman. If hydrogenType is provided (non-empty), it uses that; otherwise, it auto-detects
     * based on the phase's component name.
     *
     * @param phase a PhaseInterface representing the stream.
     * @param hydrogenType a String representing the desired hydrogen type; can be empty.
     */
    public NeqSimLeachman(PhaseInterface phase, String hydrogenType) {
        setPhase(phase);
        // If hydrogenType is null or empty, auto-detect based on the phase's component name
        if (hydrogenType == null || hydrogenType.trim().isEmpty()) {
            String componentName = phase.getComponent(0).getComponentName().toLowerCase();
            if (componentName.equals("para-hydrogen")) {
                hydrogenType = "para";
            } else if (componentName.equals("ortho-hydrogen")) {
                hydrogenType = "ortho";
            } else {
                hydrogenType = "normal";
            }
        }
        Leachman.SetupLeachman(hydrogenType);
    }

    public double getMolarDensity(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensity(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMolarDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] propertiesLeachman(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getProperties(PhaseInterface phase, String[] properties) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] propertiesLeachman() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPhase(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public doubleW[] getAlpha0_Leachman() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public doubleW[][] getAlphares_Leachman() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
