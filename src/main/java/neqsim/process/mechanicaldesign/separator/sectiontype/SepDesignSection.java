package neqsim.process.mechanicaldesign.separator.sectiontype;

import neqsim.process.equipment.separator.sectiontype.SeparatorSection;

/**
 * SepDesignSection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class SepDesignSection {

    SeparatorSection separatorSection = null;

    public double totalWeight = 1.0;

    public double totalHeight = 1.0;

    public int ANSIclass = 300;

    public String nominalSize = "";

    /**
     * Constructor for SepDesignSection.
     *
     * @param separatorSection a {@link neqsim.process.equipment.separator.sectiontype.SeparatorSection} object
     */
    public SepDesignSection(SeparatorSection separatorSection) {
        this.separatorSection = separatorSection;
    }

    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTotalWeight(double totalWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalHeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTotalHeight(double totalHeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getANSIclass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setANSIclass(int ANSIclass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getNominalSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNominalSize(String nominalSize) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
