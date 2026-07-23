package neqsim.process.equipment.separator.sectiontype;

import neqsim.process.equipment.separator.Separator;

/**
 * PackedSection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class PackedSection extends SeparatorSection {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PackedSection.
     *
     * @param name a {@link java.lang.String} object
     * @param type a {@link java.lang.String} object
     * @param sep a {@link neqsim.process.equipment.separator.Separator} object
     */
    public PackedSection(String name, String type, Separator sep) {
        super(name, type, sep);
    }

    @Override
    public double calcEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
