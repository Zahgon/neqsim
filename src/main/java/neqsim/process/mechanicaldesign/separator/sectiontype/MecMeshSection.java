package neqsim.process.mechanicaldesign.separator.sectiontype;

import neqsim.process.equipment.separator.sectiontype.SeparatorSection;

/**
 * MecMeshSection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class MecMeshSection extends SepDesignSection {

    /**
     * Constructor for MecMeshSection.
     *
     * @param separatorSection a {@link neqsim.process.equipment.separator.sectiontype.SeparatorSection} object
     */
    public MecMeshSection(SeparatorSection separatorSection) {
        super(separatorSection);
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
