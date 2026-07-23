package neqsim.util;

/**
 * NamedInterface interface.
 *
 * @author ASMF
 * @version $Id: $Id
 */
public interface NamedInterface {

    /**
     * Getter for the field <code>name</code>.
     *
     * @return a {@link java.lang.String} object
     */
    public String getName();

    /**
     * Setter for the field <code>name</code>.
     *
     * @param name a {@link java.lang.String} object
     */
    public void setName(String name);

    default public void setTagName(String tagName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default public String getTagName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Sets the tag number for the process equipment.
     *
     * @param tagNumber a {@link java.lang.String} representing the tag number
     * @throws java.lang.IllegalArgumentException if the tag number is null
     */
    public void setTagNumber(String tagNumber);

    /**
     * Retrieves the tag number of the process equipment.
     *
     * @return the tag number as a String.
     */
    public String getTagNumber();
}
