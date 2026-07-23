package neqsim.thermo.characterization;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * LumpingModel class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class LumpingModel implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(LumpingModel.class);

    int numberOfLumpedComponents = 7;

    int numberOfPseudocomponents = 7;

    private String[] lumpedComponentNames = null;

    double[] fractionOfHeavyEnd = null;

    String name = "";

    SystemInterface system = null;

    /**
     * Custom carbon number boundaries for lumping.
     */
    int[] customBoundaries = null;

    /**
     * Constructor for LumpingModel.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public LumpingModel(SystemInterface system) {
        this.system = system;
    }

    /**
     * StandardLumpingModel distributes the pseudo components into equal weight fractions starting with the first TBP
     * fraction in the fluid.
     *
     * @author Even Solbraa
     * @version 1.0
     */
    public class StandardLumpingModel implements LumpingModelInterface, Cloneable, java.io.Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        public StandardLumpingModel() {
        }

        @Override
        public void setNumberOfLumpedComponents(int lumpedNumb) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int getNumberOfLumpedComponents() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setNumberOfPseudoComponents(int lumpedNumb) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int getNumberOfPseudoComponents() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String getLumpedComponentName(int i) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String[] getLumpedComponentNames() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setCustomBoundaries(int[] boundaries) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int[] getCustomBoundaries() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean hasCustomBoundaries() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void generateLumpedComposition(Characterise charac) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getFractionOfHeavyEnd(int i) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * PVTLumpingModel distributes the pseudo components into equal weight fractions starting with the plus fractions.
     * This model keeps TBP fractions (C6-C9) as separate pseudo-components and only lumps the characterized plus fraction
     * (C10+).
     *
     * @author Even Solbraa
     * @version 1.0
     */
    public class PVTLumpingModel extends StandardLumpingModel {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        /**
         * Original requested numberOfPseudoComponents for warning purposes.
         */
        private int requestedPseudoComponents = -1;

        public PVTLumpingModel() {
        }

        /**
         * Set the total number of pseudo-components.
         *
         * <p>
         * <strong>Warning:</strong> For PVTlumpingModel, use {@link #setNumberOfLumpedComponents(int)} instead. This method
         * calculates numberOfLumpedComponents as (numberOfPseudoComponents - numberOfTBPfractions), which may lead to
         * unexpected results if the calculated value is less than the current numberOfLumpedComponents.
         * </p>
         *
         * @param lumpedNumb total number of pseudo-components
         * @deprecated Use {@link #setNumberOfLumpedComponents(int)} for PVTlumpingModel to directly control the number of
         * plus fraction groups without side effects.
         */
        @Deprecated
        @Override
        public void setNumberOfPseudoComponents(int lumpedNumb) {
            requestedPseudoComponents = lumpedNumb;
            logger.warn("setNumberOfPseudoComponents({}) called on PVTlumpingModel. " + "Consider using setNumberOfLumpedComponents() instead to directly control " + "plus fraction grouping without potential override behavior.", lumpedNumb);
            super.setNumberOfPseudoComponents(lumpedNumb);
        }

        @Override
        public void generateLumpedComposition(Characterise charac) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getFractionOfHeavyEnd(int i) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * NoLumpingModel ddoes not distribute pseudo components plus fractions.
     *
     * @author Even Solbraa
     * @version 1.0
     */
    public class NoLumpingModel extends StandardLumpingModel {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        public NoLumpingModel() {
        }

        @Override
        public void generateLumpedComposition(Characterise charac) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getFractionOfHeavyEnd(int i) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public LumpingModelInterface getModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
