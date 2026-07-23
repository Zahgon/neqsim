/*
 * ChemicalReactionFactory.java
 *
 * Created on 20. september 2004, 22:40
 */
package neqsim.chemicalreactions.chemicalreaction;

import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * ChemicalReactionFactory class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public final class ChemicalReactionFactory {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ChemicalReactionFactory.class);

    /**
     * Dummy constructor, not for use. Class is to be considered static.
     */
    private ChemicalReactionFactory() {
    }

    public static ChemicalReaction getChemicalReaction(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String[] getChemicalReactionNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
