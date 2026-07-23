package neqsim.process.mechanicaldesign.separator.sectiontype;

import neqsim.process.equipment.separator.sectiontype.SeparatorSection;

/**
 * MechVaneSection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class MechVaneSection extends SepDesignSection {

    /**
     * Constructor for MechVaneSection.
     *
     * @param separatorSection a {@link neqsim.process.equipment.separator.sectiontype.SeparatorSection} object
     */
    public MechVaneSection(SeparatorSection separatorSection) {
        super(separatorSection);
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
