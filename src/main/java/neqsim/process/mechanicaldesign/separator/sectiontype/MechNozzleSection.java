package neqsim.process.mechanicaldesign.separator.sectiontype;

import neqsim.process.equipment.separator.sectiontype.SeparatorSection;

/**
 * MechNozzleSection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class MechNozzleSection extends SepDesignSection {

    /**
     * Constructor for MechNozzleSection.
     *
     * @param separatorSection a {@link neqsim.process.equipment.separator.sectiontype.SeparatorSection} object
     */
    public MechNozzleSection(SeparatorSection separatorSection) {
        super(separatorSection);
        nominalSize = "DN 150";
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
