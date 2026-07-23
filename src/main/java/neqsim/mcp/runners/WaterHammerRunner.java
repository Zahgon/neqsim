package neqsim.mcp.runners;

import neqsim.process.operations.WaterHammerStudy;

/**
 * MCP runner for water-hammer and liquid-hammer screening studies.
 *
 * <p>
 * The runner delegates to {@link WaterHammerStudy} so command-line, Java, notebook, and MCP clients use the same
 * route/tag/event normalization and transient calculation logic.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public final class WaterHammerRunner {

    /**
     * Private constructor for utility class.
     */
    private WaterHammerRunner() {
    }

    public static String run(String waterHammerJson) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
