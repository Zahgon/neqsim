package neqsim.process.equipment.separator.sectiontype;

import neqsim.process.equipment.separator.Separator;
import neqsim.process.mechanicaldesign.separator.sectiontype.DistillationTraySection;

/**
 * ValveSection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ValveSection extends SeparatorSection {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for ValveSection.
     *
     * @param name a {@link java.lang.String} object
     * @param type a {@link java.lang.String} object
     * @param sep a {@link neqsim.process.equipment.separator.Separator} object
     */
    public ValveSection(String name, String type, Separator sep) {
        super(name, type, sep);
    }

    @Override
    public DistillationTraySection getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
