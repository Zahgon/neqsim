package neqsim.process.processmodel.dexpi;

/**
 * Configuration class for DEXPI layout parameters.
 *
 * <p>
 * Provides configurable spacing, colors, and sizing values for the auto-layout engine. Users can create a custom
 * configuration and pass it to the export methods to control drawing appearance.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public final class DexpiLayoutConfig {

    /**
     * Horizontal spacing between equipment columns (mm in drawing space).
     */
    private double xSpacing = 100.0;

    /**
     * Vertical spacing for branch lines below the main process line.
     */
    private double yBranchOffset = 60.0;

    /**
     * Starting X coordinate for the first equipment column.
     */
    private double xStart = 80.0;

    /**
     * Base Y coordinate for the main process line.
     */
    private double yBase = 150.0;

    /**
     * Default scale factor for equipment shapes.
     */
    private double defaultScale = 1.0;

    /**
     * Font name for all labels and text.
     */
    private String fontName = "Calibri";

    /**
     * Font height for equipment tag name labels.
     */
    private double tagFontHeight = 4.5;

    /**
     * Line weight for process piping lines.
     */
    private double processLineWeight = 0.5;

    /**
     * Line weight for signal/instrument lines.
     */
    private double signalLineWeight = 0.2;

    /**
     * Process line colour - red component (0-1).
     */
    private String lineColorR = "0.501960784";

    /**
     * Process line colour - green component (0-1).
     */
    private String lineColorG = "0.501960784";

    /**
     * Process line colour - blue component (0-1).
     */
    private String lineColorB = "0";

    /**
     * Drawing border margin (mm).
     */
    private double borderMargin = 14.0;

    /**
     * Battery limit boundary padding around equipment (mm).
     */
    private double batteryLimitPadding = 30.0;

    /**
     * Vertical offset from process line to instrument bubble center.
     */
    private double instrumentOffsetY = 45.0;

    /**
     * Horizontal spacing between instrument bubbles on the same equipment.
     */
    private double instrumentXSpacing = 15.0;

    /**
     * Whether to include the stream data table at the bottom of the drawing.
     */
    private boolean showStreamTable = true;

    /**
     * Whether to include the symbol legend box.
     */
    private boolean showSymbolLegend = true;

    /**
     * Whether to include the revision history table.
     */
    private boolean showRevisionHistory = true;

    /**
     * Whether to include the battery limit boundary.
     */
    private boolean showBatteryLimit = true;

    /**
     * Whether to include flow direction arrows on connection lines.
     */
    private boolean showFlowArrows = true;

    /**
     * Whether to include stream number labels on connection lines.
     */
    private boolean showStreamLabels = true;

    /**
     * Whether to show equipment bar labels with simulation data.
     */
    private boolean showEquipmentBars = true;

    /**
     * Whether to show insulation markings on lines.
     */
    private boolean showInsulationMarks = true;

    /**
     * Whether to show fail position markers on valves.
     */
    private boolean showFailPositionMarkers = true;

    /**
     * Whether to show SIL level markers on instruments.
     */
    private boolean showSilMarkers = true;

    /**
     * Whether to show orientation markers on equipment.
     */
    private boolean showOrientationMarkers = true;

    /**
     * Creates a default layout configuration.
     */
    public DexpiLayoutConfig() {
    }

    public double getXSpacing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setXSpacing(double xSpacing) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getYBranchOffset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setYBranchOffset(double yBranchOffset) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getXStart() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setXStart(double xStart) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getYBase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setYBase(double yBase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDefaultScale() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setDefaultScale(double defaultScale) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFontName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setFontName(String fontName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTagFontHeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setTagFontHeight(double tagFontHeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProcessLineWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setProcessLineWeight(double processLineWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSignalLineWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setSignalLineWeight(double signalLineWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getLineColorR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getLineColorG() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getLineColorB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setLineColor(String r, String g, String b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBorderMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setBorderMargin(double borderMargin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBatteryLimitPadding() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setBatteryLimitPadding(double batteryLimitPadding) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInstrumentOffsetY() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setInstrumentOffsetY(double instrumentOffsetY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInstrumentXSpacing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setInstrumentXSpacing(double instrumentXSpacing) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowStreamTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowStreamTable(boolean showStreamTable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowSymbolLegend() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowSymbolLegend(boolean showSymbolLegend) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowRevisionHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowRevisionHistory(boolean showRevisionHistory) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowBatteryLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowBatteryLimit(boolean showBatteryLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowFlowArrows() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowFlowArrows(boolean showFlowArrows) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowStreamLabels() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowStreamLabels(boolean showStreamLabels) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowEquipmentBars() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowEquipmentBars(boolean showEquipmentBars) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowInsulationMarks() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowInsulationMarks(boolean showInsulationMarks) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowFailPositionMarkers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowFailPositionMarkers(boolean showFailPositionMarkers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowSilMarkers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowSilMarkers(boolean showSilMarkers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShowOrientationMarkers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiLayoutConfig setShowOrientationMarkers(boolean showOrientationMarkers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
