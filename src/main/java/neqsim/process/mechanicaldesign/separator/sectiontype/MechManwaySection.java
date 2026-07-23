package neqsim.process.mechanicaldesign.separator.sectiontype;

import neqsim.process.equipment.separator.sectiontype.SeparatorSection;

/**
 * MechManwaySection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class MechManwaySection extends SepDesignSection {

    /**
     * Constructor for MechManwaySection.
     *
     * @param separatorSection a {@link neqsim.process.equipment.separator.sectiontype.SeparatorSection} object
     */
    public MechManwaySection(SeparatorSection separatorSection) {
        super(separatorSection);
        nominalSize = "DN 500";
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
