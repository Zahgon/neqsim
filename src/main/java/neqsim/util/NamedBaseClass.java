package neqsim.util;

/**
 * Abstract class for named objects.
 *
 * @author ASMF
 * @version $Id: $Id
 */
public abstract class NamedBaseClass implements NamedInterface, java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /* Descriptive name of process object */
    public String name;

    /* Tag number for identifying the object in a process system. */
    private String tagNumber = "";

    /**
     * Constructor for NamedBaseClass
     *
     * @param name the name of the object
     */
    public NamedBaseClass(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTagNumber(String tagNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getTagNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
