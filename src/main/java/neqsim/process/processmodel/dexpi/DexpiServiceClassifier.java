package neqsim.process.processmodel.dexpi;

import java.util.Locale;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Classifies a process stream into a P&amp;ID service category and supplies the corresponding line-style attributes
 * (line weight, line type and colour) used when drawing the connecting pipe.
 *
 * <p>
 * The classification and styling follow widely used process-industry drawing conventions:
 * </p>
 *
 * <table>
 * <caption>Service categories, line styles and governing conventions</caption>
 * <tr>
 * <th>Service</th>
 * <th>Line weight (ISO 15519-1 hierarchy)</th>
 * <th>Line type (ISO 10628-2)</th>
 * </tr>
 * <tr>
 * <td>Main process</td>
 * <td>Heaviest</td>
 * <td>Solid</td>
 * </tr>
 * <tr>
 * <td>Secondary process</td>
 * <td>Medium</td>
 * <td>Solid</td>
 * </tr>
 * <tr>
 * <td>Utility (steam, cooling water, air, nitrogen)</td>
 * <td>Light</td>
 * <td>Dashed</td>
 * </tr>
 * <tr>
 * <td>Flare / vent / relief</td>
 * <td>Medium</td>
 * <td>Dash-dot</td>
 * </tr>
 * <tr>
 * <td>Drain / sewer</td>
 * <td>Light</td>
 * <td>Dotted</td>
 * </tr>
 * <tr>
 * <td>Fuel gas</td>
 * <td>Medium</td>
 * <td>Dashed</td>
 * </tr>
 * </table>
 *
 * <p>
 * The DEXPI {@code LineType} integer codes used here are: 0 = solid, 1 = dashed, 2 = dotted, 3 = dash-dot.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
final class DexpiServiceClassifier {

    /**
     * ISO 15519-1 heaviest line weight (main process lines).
     */
    static final double WEIGHT_MAIN_PROCESS = 0.6;

    /**
     * ISO 15519-1 medium line weight (secondary process, flare, fuel).
     */
    static final double WEIGHT_SECONDARY = 0.35;

    /**
     * ISO 15519-1 lightest line weight (utilities, drains).
     */
    static final double WEIGHT_UTILITY = 0.18;

    /**
     * Private constructor — utility class.
     */
    private DexpiServiceClassifier() {
    }

    /**
     * P&amp;ID service categories with their associated drawing style.
     */
    enum ServiceType {

        /**
         * Primary process flow (largest weight, solid).
         */
        MAIN_PROCESS(WEIGHT_MAIN_PROCESS, 0, "0.501960784", "0.501960784", "0"),
        /**
         * Secondary process flow (medium weight, solid).
         */
        SECONDARY_PROCESS(WEIGHT_SECONDARY, 0, "0.501960784", "0.501960784", "0"),
        /**
         * Steam / cooling water / instrument air / nitrogen (light, dashed).
         */
        UTILITY(WEIGHT_UTILITY, 1, "0.4", "0.4", "0.4"),
        /**
         * Flare / vent / relief headers (medium, dash-dot, red).
         */
        FLARE(WEIGHT_SECONDARY, 3, "0.7", "0", "0"),
        /**
         * Open / closed drain and sewer (light, dotted).
         */
        DRAIN(WEIGHT_UTILITY, 2, "0.4", "0.4", "0.4"),
        /**
         * Fuel gas (medium, dashed, orange).
         */
        FUEL_GAS(WEIGHT_SECONDARY, 1, "0.8", "0.4", "0");

        /**
         * ISO 15519-1 line weight in mm.
         */
        private final double lineWeight;

        /**
         * DEXPI line type code (0 solid, 1 dashed, 2 dotted, 3 dash-dot).
         */
        private final int lineType;

        /**
         * Presentation colour red component (0-1).
         */
        private final String colorR;

        /**
         * Presentation colour green component (0-1).
         */
        private final String colorG;

        /**
         * Presentation colour blue component (0-1).
         */
        private final String colorB;

        /**
         * Creates a service type.
         *
         * @param lineWeight ISO 15519-1 line weight in mm
         * @param lineType DEXPI line type code
         * @param colorR presentation red component (0-1)
         * @param colorG presentation green component (0-1)
         * @param colorB presentation blue component (0-1)
         */
        ServiceType(double lineWeight, int lineType, String colorR, String colorG, String colorB) {
            this.lineWeight = lineWeight;
            this.lineType = lineType;
            this.colorR = colorR;
            this.colorG = colorG;
            this.colorB = colorB;
        }

        double getLineWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        int getLineType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        String getColorR() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        String getColorG() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        String getColorB() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        String getFluidCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static ServiceType classifyByName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static ServiceType classify(StreamInterface stream, double mainProcessFlowKgHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Tests whether a fluid is predominantly water by mole fraction.
     *
     * @param fluid the thermodynamic system (must not be null)
     * @return true if water is present and exceeds 50 mol%
     */
    private static boolean isPredominantlyWater(SystemInterface fluid) {
        try {
            if (!fluid.getPhase(0).hasComponent("water")) {
                return false;
            }
            double z = fluid.getPhase(0).getComponent("water").getz();
            return z > 0.5;
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
