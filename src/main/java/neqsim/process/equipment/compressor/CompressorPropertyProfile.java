package neqsim.process.equipment.compressor;

import java.io.Serializable;
import java.util.ArrayList;
import neqsim.thermo.system.SystemInterface;

/**
 * CompressorPropertyProfile class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class CompressorPropertyProfile implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private ArrayList<SystemInterface> fluid = new ArrayList<SystemInterface>();

    private boolean isActive = false;

    /**
     * Constructor for CompressorPropertyProfile.
     */
    public CompressorPropertyProfile() {
    }

    public void addFluid(SystemInterface inputFLuid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isActive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setActive(boolean isActive) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ArrayList<SystemInterface> getFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFluid(ArrayList<SystemInterface> fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
