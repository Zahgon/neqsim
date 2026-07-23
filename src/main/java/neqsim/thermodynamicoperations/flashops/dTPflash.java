/*
 * dTPflash.java
 *
 * Created on 2. oktober 2000, 22:26
 */
package neqsim.thermodynamicoperations.flashops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * dTPflash class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class dTPflash extends TPflash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(dTPflash.class);

    String[] flashComp = null;

    /**
     * Constructor for dTPflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param comps an array of {@link java.lang.String} objects
     */
    public dTPflash(SystemInterface system, String[] comps) {
        this.system = system;
        this.flashComp = comps;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
