package neqsim.process.equipment.separator.sectiontype;

import neqsim.process.equipment.separator.Separator;
import neqsim.process.mechanicaldesign.separator.sectiontype.MecMeshSection;

/**
 * MeshSection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class MeshSection extends SeparatorSection {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for MeshSection.
     *
     * @param name a {@link java.lang.String} object
     * @param type a {@link java.lang.String} object
     * @param sep a {@link neqsim.process.equipment.separator.Separator} object
     */
    public MeshSection(String name, String type, Separator sep) {
        super(name, type, sep);
    }

    @Override
    public MecMeshSection getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
