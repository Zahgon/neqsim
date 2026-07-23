package neqsim.process.mechanicaldesign.separator.sectiontype;

import neqsim.process.equipment.separator.sectiontype.SeparatorSection;

/**
 * DistillationTraySection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class DistillationTraySection extends SepDesignSection {

    /**
     * Constructor for DistillationTraySection.
     *
     * @param separatorSection a {@link neqsim.process.equipment.separator.sectiontype.SeparatorSection} object
     */
    public DistillationTraySection(SeparatorSection separatorSection) {
        super(separatorSection);
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
