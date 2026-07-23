package neqsim.util;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;

/**
 * NeqSimLogging class.
 *
 * @author esol
 */
public class NeqSimLogging {

    private static final Logger logger = LogManager.getLogger("neqsim");

    public static void setGlobalLogging(String level) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Convert a string to a Log4j2 Level.
     *
     * @param level the string representation of the level
     * @return the corresponding Log4j2 Level
     */
    private static Level stringToLevel(String level) {
        try {
            return Level.valueOf(level.toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid logging level: {}. Defaulting to INFO.", level);
            return Level.INFO;
        }
    }

    public static void resetAllLoggers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
