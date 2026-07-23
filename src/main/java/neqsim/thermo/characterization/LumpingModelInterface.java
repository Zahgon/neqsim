package neqsim.thermo.characterization;

/**
 * LumpingModelInterface interface.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public interface LumpingModelInterface {

    /**
     * setNumberOfLumpedComponents.
     *
     * @param numb a int
     */
    public void setNumberOfLumpedComponents(int numb);

    /**
     * getName.
     *
     * @return a {@link java.lang.String} object
     */
    public String getName();

    /**
     * generateLumpedComposition.
     *
     * @param charac a {@link neqsim.thermo.characterization.Characterise} object
     */
    public void generateLumpedComposition(Characterise charac);

    /**
     * getNumberOfLumpedComponents.
     *
     * @return a int
     */
    public int getNumberOfLumpedComponents();

    /**
     * getFractionOfHeavyEnd.
     *
     * @param i a int
     * @return a double
     */
    public double getFractionOfHeavyEnd(int i);

    /**
     * setNumberOfPseudoComponents.
     *
     * @param lumpedNumb a int
     */
    public void setNumberOfPseudoComponents(int lumpedNumb);

    /**
     * getNumberOfPseudoComponents.
     *
     * @return a int
     */
    public int getNumberOfPseudoComponents();

    /**
     * getLumpedComponentName.
     *
     * @param i a int
     * @return a {@link java.lang.String} object
     */
    public String getLumpedComponentName(int i);

    /**
     * getLumpedComponentNames.
     *
     * @return an array of {@link java.lang.String} objects
     */
    public String[] getLumpedComponentNames();

    default void setCustomBoundaries(int[] boundaries) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default int[] getCustomBoundaries() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default boolean hasCustomBoundaries() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
