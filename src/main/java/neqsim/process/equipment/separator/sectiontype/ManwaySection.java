package neqsim.process.equipment.separator.sectiontype;

import neqsim.process.equipment.separator.Separator;
import neqsim.process.mechanicaldesign.separator.sectiontype.MechManwaySection;

/**
 * ManwaySection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ManwaySection extends SeparatorSection {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for ManwaySection.
     *
     * @param name a {@link java.lang.String} object
     * @param type a {@link java.lang.String} object
     * @param sep a {@link neqsim.process.equipment.separator.Separator} object
     */
    public ManwaySection(String name, String type, Separator sep) {
        super(name, type, sep);
    }

    @Override
    public MechManwaySection getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
