/*
 * ReferencePotComperator.java
 *
 * Created on 11. april 2001, 20:21
 */
package neqsim.chemicalreactions.chemicalequilibrium;

import java.util.Comparator;
import neqsim.thermo.component.ComponentInterface;

/**
 * ReferencePotComparator class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ReferencePotComparator implements Comparator<ComponentInterface>, java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    @Override
    public int compare(ComponentInterface o1, ComponentInterface o2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
