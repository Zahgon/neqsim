package neqsim.process.equipment.util;

import java.util.UUID;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * MoleFractionControllerUtil class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class MoleFractionControllerUtil extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    SystemInterface thermoSystem;

    ThermodynamicOperations thermoOps;

    String compName = null;

    double moleFrac = 1.0;

    double molesChange = 0.0;

    double moleFractionReductionRatio = 0.0;

    boolean moleFractionReduction = false;

    /**
     * Constructor for MoleFractionControllerUtil.
     *
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public MoleFractionControllerUtil(StreamInterface inletStream) {
        super("MoleFractionControllerUtil");
        setInletStream(inletStream);
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMolesChange() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMoleFraction(String compName, double moleFrac) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setComponentRate(String compName, double rate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRelativeMoleFractionReduction(String compName, double moleFracRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
