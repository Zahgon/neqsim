package neqsim.process.processmodel.diagram;

/**
 * Defines the visual style for process flow diagrams.
 *
 * <p>
 * Different process simulators have distinct visual conventions for PFDs. This enum allows selecting the desired style
 * when generating diagrams.
 * </p>
 *
 * <p>
 * Visual conventions are based on:
 * </p>
 * <ul>
 * <li>ISO 10628 - Diagrams for the chemical and petrochemical industry</li>
 * <li>ANSI Y32.11 - Graphical Symbols for Process Flow Diagrams</li>
 * <li>Industry-standard simulator appearances (HYSYS, Aspen Plus, PRO/II)</li>
 * </ul>
 *
 * <p>
 * Simulator-specific styling:
 * </p>
 * <ul>
 * <li><b>HYSYS:</b> Cyan/teal icons, dark blue streams, white background, icon-based symbols</li>
 * <li><b>Aspen Plus:</b> Function-specific colors (red=heat, blue=cool, green=columns), curved streams</li>
 * <li><b>PRO/II:</b> Black &amp; white technical style, numbered streams, simple geometric shapes</li>
 * </ul>
 *
 * @author NeqSim
 * @version 1.0
 */
public enum DiagramStyle {

    /**
     * NeqSim default style with colored phase zone clusters.
     *
     * <p>
     * Features:
     * </p>
     * <ul>
     * <li>Colored background clusters (blue for gas, tan for oil, etc.)</li>
     * <li>Rich equipment symbols with HTML labels</li>
     * <li>Phase-colored stream lines</li>
     * <li>Gravity-based vertical layout</li>
     * </ul>
     */
    NEQSIM("NeqSim", "white", "#000000", true, true),
    /**
     * HYSYS-style clean process flow diagram.
     *
     * <p>
     * AspenTech HYSYS uses a distinctive cyan/teal color scheme with clean professional appearance. Equipment is rendered
     * as compact icons with names displayed below.
     * </p>
     *
     * <p>
     * Key visual characteristics:
     * </p>
     * <ul>
     * <li>White background with no colored clusters</li>
     * <li>Equipment icons in cyan (#00B8B8) with teal outline (#008080)</li>
     * <li>Material streams in dark blue (#0066CC) with 2.5pt line weight</li>
     * <li>Equipment names displayed below icons in 9pt Arial</li>
     * <li>Stream numbers at connection points</li>
     * <li>Orthogonal (right-angle) stream routing</li>
     * </ul>
     */
    HYSYS("HYSYS", "white", "#0066CC", false, true),
    /**
     * PRO/II style diagram (AVEVA/Schneider Electric).
     *
     * <p>
     * PRO/II uses a traditional engineering drawing style with minimal color, emphasizing clarity and printability.
     * </p>
     *
     * <p>
     * Key visual characteristics:
     * </p>
     * <ul>
     * <li>Light gray background (#F5F5F5)</li>
     * <li>White equipment with thin black outlines (1pt)</li>
     * <li>Black stream lines (1.5pt) with numbered labels</li>
     * <li>Simple geometric shapes (circles, rectangles, triangles)</li>
     * <li>Stream numbers prominently displayed</li>
     * <li>Orthogonal routing with minimal curves</li>
     * </ul>
     */
    PROII("PRO/II", "#F5F5F5", "#000000", false, false),
    /**
     * Aspen Plus style diagram (AspenTech).
     *
     * <p>
     * Aspen Plus uses function-specific colors for different equipment categories, with curved stream routing for a
     * modern appearance.
     * </p>
     *
     * <p>
     * Key visual characteristics:
     * </p>
     * <ul>
     * <li>White background with subtle grid (optional)</li>
     * <li>Red/orange (#E74C3C) for heaters, furnaces, fired equipment</li>
     * <li>Blue (#3498DB) for coolers, condensers, chillers</li>
     * <li>Green (#27AE60) for columns, reactors, absorbers</li>
     * <li>Gray (#95A5A6) for vessels, drums, separators</li>
     * <li>Purple (#9B59B6) for compressors, expanders</li>
     * <li>Royal blue streams (#2980B9) with curved spline routing</li>
     * </ul>
     */
    ASPEN_PLUS("Aspen Plus", "white", "#2980B9", false, true);

    private final String displayName;

    private final String backgroundColor;

    private final String streamColor;

    private final boolean showClusters;

    private final boolean useHtmlLabels;

    /**
     * Creates a diagram style.
     *
     * @param displayName the display name
     * @param backgroundColor the background color (hex or name)
     * @param streamColor the default stream color
     * @param showClusters whether to show phase zone clusters
     * @param useHtmlLabels whether to use HTML table labels for equipment
     */
    DiagramStyle(String displayName, String backgroundColor, String streamColor, boolean showClusters, boolean useHtmlLabels) {
        this.displayName = displayName;
        this.backgroundColor = backgroundColor;
        this.streamColor = streamColor;
        this.showClusters = showClusters;
        this.useHtmlLabels = useHtmlLabels;
    }

    public String getDisplayName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getBackgroundColor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getStreamColor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean showClusters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean useHtmlLabels() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEquipmentFillColor(String equipmentType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEquipmentOutlineColor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFontColor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getArrowStyle() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEdgeStyle() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSplineType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPenWidth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStreamWidth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFontName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getFontSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean useStreamNumbers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRecycleColor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEnergyStreamColor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
