package neqsim.process.equipment.expander;

import java.awt.Container;
import java.awt.FlowLayout;
import java.text.DecimalFormat;
import java.text.FieldPosition;
import java.util.UUID;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * ExpanderOld class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ExpanderOld extends TwoPortEquipment implements ExpanderInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    SystemInterface thermoSystem;

    ThermodynamicOperations thermoOps;

    // TODO: neither subclass of Compressor nor TwoPortEquipment, nor used. remove class?
    double dH = 0.0;

    double pressure = 0.0;

    /**
     * Constructor for ExpanderOld.
     *
     * @param name name of expander
     */
    public ExpanderOld(String name) {
        super(name);
    }

    /**
     * Constructor for ExpanderOld.
     *
     * @param name name of expander
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public ExpanderOld(String name, StreamInterface inletStream) {
        this(name);
        setInletStream(inletStream);
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEnergy() {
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
