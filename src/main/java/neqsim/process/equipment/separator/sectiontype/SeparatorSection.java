package neqsim.process.equipment.separator.sectiontype;

import neqsim.process.equipment.separator.Separator;
import neqsim.process.mechanicaldesign.separator.sectiontype.SepDesignSection;
import neqsim.util.NamedBaseClass;

/**
 * SeparatorSection class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class SeparatorSection extends NamedBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double efficiency = 0.95;

    public Separator separator = null;

    private boolean calcEfficiency = false;

    // bar
    private double pressureDrop = 33 / 5.0 * 1e-3;

    String type;

    public double outerDiameter = 1.0;

    /**
     * Constructor for SeparatorSection.
     *
     * @param name a {@link java.lang.String} object
     * @param type a {@link java.lang.String} object
     * @param sep a {@link neqsim.process.equipment.separator.Separator} object
     */
    public SeparatorSection(String name, String type, Separator sep) {
        super(name);
        this.type = type;
        this.separator = sep;
    }

    public double calcEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCalcEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCalcEfficiency(boolean calcEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumLiquidSealHeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureDrop(double pressureDrop) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SepDesignSection getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Separator getSeparator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSeparator(Separator separator) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOuterDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOuterDiameter(double outerDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
