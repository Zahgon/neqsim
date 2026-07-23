package neqsim.process.processmodel.dexpi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Computes auto-layout positions for DEXPI XML export.
 *
 * <p>
 * Equipment is arranged left-to-right following process flow topology using a topological sort of the process graph.
 * Each column holds one or more equipment items at a fixed X spacing. Multi- outlet equipment (separators) fan out
 * vertically: the gas/overhead branch routes to the upper part of the sheet and the liquid/bottoms branch to the lower
 * part, following ISO 10628 layout practice. The inlet train and any recombined streams stay on the centre line.
 * </p>
 *
 * <p>
 * Positions and labels are written as DEXPI-compliant {@code <Position>}, {@code <Scale>}, and {@code <Label>} XML
 * elements on each Equipment and PipingComponent element.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
final class DexpiLayoutEngine {

    /**
     * Horizontal spacing between equipment columns (mm in drawing space).
     */
    private static final double X_SPACING = 100.0;

    /**
     * Vertical spacing for branch lines below the main process line.
     */
    private static final double Y_BRANCH_OFFSET = 60.0;

    /**
     * Starting X coordinate.
     */
    private static final double X_START = 80.0;

    /**
     * Base Y coordinate for the main process line.
     */
    private static final double Y_BASE = 150.0;

    /**
     * Default scale factor for equipment shapes.
     */
    private static final double DEFAULT_SCALE = 1.0;

    /**
     * Font name for labels.
     */
    private static final String FONT_NAME = "Calibri";

    /**
     * Font height for tag name labels.
     */
    private static final double TAG_FONT_HEIGHT = 4.5;

    /**
     * Vertical offset of tag name label above equipment center.
     */
    private static final double TAG_LABEL_OFFSET_Y = -18.0;

    /**
     * Font height for equipment bar label text.
     */
    private static final double BAR_FONT_HEIGHT = 2.5;

    /**
     * Width of equipment bar label box.
     */
    private static final double BAR_WIDTH = 50.0;

    /**
     * Row height within equipment bar label table.
     */
    private static final double BAR_ROW_HEIGHT = 3.5;

    /**
     * Vertical offset from equipment center to top of bar label.
     */
    private static final double BAR_OFFSET_Y = 22.0;

    /**
     * Vertical offset from process line to instrument bubble center.
     */
    static final double INSTRUMENT_OFFSET_Y = 45.0;

    /**
     * Horizontal spacing between instrument bubbles on the same equipment.
     */
    static final double INSTRUMENT_X_SPACING = 15.0;

    /**
     * Radius of instrument bubble for connection point calculations.
     */
    static final double INSTRUMENT_BUBBLE_RADIUS = 3.75;

    /**
     * Line weight for measuring/signal lines.
     */
    private static final double SIGNAL_LINE_WEIGHT = 0.2;

    /**
     * Line weight for process piping lines.
     */
    private static final double PROCESS_LINE_WEIGHT = 0.5;

    /**
     * Presentation colour R for process piping lines (olive).
     */
    private static final String LINE_COLOR_R = "0.501960784";

    /**
     * Presentation colour G for process piping lines (olive).
     */
    private static final String LINE_COLOR_G = "0.501960784";

    /**
     * Presentation colour B for process piping lines (olive).
     */
    private static final String LINE_COLOR_B = "0";

    // ---- Drawing border & title block constants ----
    /**
     * Minimum drawing sheet width (A3 landscape in mm).
     */
    private static final double MIN_SHEET_WIDTH = 420.0;

    /**
     * Minimum drawing sheet height (A3 landscape in mm).
     */
    private static final double MIN_SHEET_HEIGHT = 297.0;

    /**
     * Margin between outer edge and inner border.
     */
    private static final double BORDER_MARGIN = 4.0;

    /**
     * Title block height at the bottom-right.
     */
    private static final double TITLE_BLOCK_HEIGHT = 30.0;

    /**
     * Title block width.
     */
    private static final double TITLE_BLOCK_WIDTH = 120.0;

    /**
     * Row height inside title block.
     */
    private static final double TITLE_ROW_HEIGHT = 5.0;

    /**
     * Font height for title block text.
     */
    private static final double TITLE_FONT_HEIGHT = 2.5;

    /**
     * Font height for the main drawing title.
     */
    private static final double TITLE_MAIN_FONT_HEIGHT = 4.0;

    // ---- Flow arrow constants ----
    /**
     * Length of flow direction arrow heads.
     */
    private static final double ARROW_LENGTH = 3.0;

    /**
     * Half-width of flow direction arrow heads.
     */
    private static final double ARROW_HALF_WIDTH = 1.5;

    // ---- Orthogonal routing constants ----
    /**
     * Horizontal approach distance (mm) kept between a vertical riser and the target. Placing the riser near the target
     * (rather than at the segment midpoint) keeps the long horizontal run on the source line and drops branches at the
     * target column, which reduces line crossings on multi-branch diagrams.
     */
    private static final double BRANCH_APPROACH = 18.0;

    // ---- Stream table constants ----
    /**
     * Height of the stream data table header row.
     */
    private static final double TABLE_ROW_HEIGHT = 4.5;

    /**
     * Width of each stream column in the stream table.
     */
    private static final double TABLE_COL_WIDTH = 28.0;

    /**
     * Width of the row-label column in the stream table.
     */
    private static final double TABLE_LABEL_WIDTH = 35.0;

    /**
     * Font height for stream table text.
     */
    private static final double TABLE_FONT_HEIGHT = 2.0;

    /**
     * Top of the stream table (Y coordinate).
     */
    private static final double TABLE_TOP_Y = 55.0;

    // ---- Battery limit boundary constants ----
    /**
     * Padding around equipment for battery limit boundary (mm).
     */
    private static final double BATTERY_LIMIT_PADDING = 30.0;

    /**
     * Line weight for battery limit boundary (bold dashed).
     */
    private static final double BATTERY_LIMIT_LINE_WEIGHT = 0.7;

    // ---- Symbol legend constants ----
    /**
     * Width of the symbol legend box (mm).
     */
    private static final double LEGEND_WIDTH = 70.0;

    /**
     * Row height in the legend box (mm).
     */
    private static final double LEGEND_ROW_HEIGHT = 5.0;

    /**
     * Font height for legend text.
     */
    private static final double LEGEND_FONT_HEIGHT = 2.2;

    // ---- Revision table constants ----
    /**
     * Row height in revision history table (mm).
     */
    private static final double REVISION_ROW_HEIGHT = 4.5;

    private DexpiLayoutEngine() {
    }

    static Map<String, EquipmentPosition> computeLayout(ProcessSystem processSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendPosition(Document document, Element element, EquipmentPosition pos) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendScale(Document document, Element element, EquipmentPosition pos) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendTagNameLabel(Document document, Element element, String tagName, EquipmentPosition pos, String labelId, String equipmentId) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendConnectionLine(Document document, Element parent, double fromX, double fromY, double toX, double toY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double[][] routeConnection(double fromX, double fromY, double toX, double toY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Appends a single Coordinate element to a CenterLine.
     *
     * @param document the XML document
     * @param parent the CenterLine element
     * @param x the X coordinate
     * @param y the Y coordinate
     */
    private static void appendCoordinate(Document document, Element parent, double x, double y) {
        Element coord = document.createElement("Coordinate");
        coord.setAttribute("X", String.valueOf(x));
        coord.setAttribute("Y", String.valueOf(y));
        parent.appendChild(coord);
    }

    /**
     * Computes the X coordinate of the vertical riser for an orthogonal (H-V-H) connection.
     *
     * <p>
     * For normal forward flow with enough horizontal room, the riser is placed a short {@link #BRANCH_APPROACH} distance
     * to the left of the target so the long horizontal run stays on the source line and the branch drops at the target
     * column. This keeps risers for different targets in distinct X channels and reduces line crossings. Short or
     * backward (recycle) connections fall back to the segment midpoint.
     * </p>
     *
     * @param fromX source X coordinate
     * @param toX target X coordinate
     * @return the X coordinate at which the vertical riser is drawn
     */
    private static double computeBranchRiserX(double fromX, double toX) {
        if (toX > fromX + 2.0 * BRANCH_APPROACH) {
            return toX - BRANCH_APPROACH;
        }
        return (fromX + toX) / 2.0;
    }

    /**
     * Holds computed position data for a single equipment item.
     */
    static final class EquipmentPosition {

        /**
         * X coordinate in drawing space.
         */
        final double x;

        /**
         * Y coordinate in drawing space.
         */
        final double y;

        /**
         * Scale factor in X direction.
         */
        final double scaleX;

        /**
         * Scale factor in Y direction.
         */
        final double scaleY;

        /**
         * Rotation angle in degrees (0 = no rotation).
         */
        final double rotation;

        /**
         * Creates a new equipment position with no rotation.
         *
         * @param x x coordinate
         * @param y y coordinate
         * @param scaleX x scale factor
         * @param scaleY y scale factor
         */
        EquipmentPosition(double x, double y, double scaleX, double scaleY) {
            this(x, y, scaleX, scaleY, 0.0);
        }

        /**
         * Creates a new equipment position with rotation.
         *
         * @param x x coordinate
         * @param y y coordinate
         * @param scaleX x scale factor
         * @param scaleY y scale factor
         * @param rotation rotation angle in degrees
         */
        EquipmentPosition(double x, double y, double scaleX, double scaleY, double rotation) {
            this.x = x;
            this.y = y;
            this.scaleX = scaleX;
            this.scaleY = scaleY;
            this.rotation = rotation;
        }
    }

    static void appendEquipmentBarLabel(Document document, Element element, String tagName, EquipmentPosition pos, String labelId, String equipmentId, double pressure, double temperature, double flowRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendEquipmentBarLabel(Document document, Element element, String tagName, EquipmentPosition pos, String labelId, String equipmentId, double pressure, double temperature, double flowRate, List<String[]> extraRows) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendNozzlePosition(Document document, Element nozzleElement, double x, double y) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Appends a PolyLine element used as a border in an equipment bar label.
     *
     * @param document the XML document
     * @param parent the label element
     * @param x1 start X
     * @param y1 start Y
     * @param x2 end X
     * @param y2 end Y
     */
    private static void appendBarPolyLine(Document document, Element parent, double x1, double y1, double x2, double y2) {
        Element poly = document.createElement("PolyLine");
        poly.setAttribute("NumPoints", "2");
        Element pres = document.createElement("Presentation");
        pres.setAttribute("LineType", "0");
        pres.setAttribute("LineWeight", "0.3");
        pres.setAttribute("R", "0");
        pres.setAttribute("G", "0");
        pres.setAttribute("B", "0");
        poly.appendChild(pres);
        appendCoordinate(document, poly, x1, y1);
        appendCoordinate(document, poly, x2, y2);
        parent.appendChild(poly);
    }

    /**
     * Appends a Text element used in an equipment bar label row.
     *
     * @param document the XML document
     * @param parent the label element
     * @param text the text string
     * @param x the text X position
     * @param y the text Y position
     * @param justification the text justification (e.g. "LeftBottom", "CenterBottom")
     */
    private static void appendBarText(Document document, Element parent, String text, double x, double y, String justification) {
        Element textElement = document.createElement("Text");
        textElement.setAttribute("String", text);
        textElement.setAttribute("Font", FONT_NAME);
        textElement.setAttribute("Height", String.valueOf(BAR_FONT_HEIGHT));
        textElement.setAttribute("Width", "0");
        textElement.setAttribute("Justification", justification);
        Element pres = document.createElement("Presentation");
        pres.setAttribute("R", "0");
        pres.setAttribute("G", "0");
        pres.setAttribute("B", "0");
        textElement.appendChild(pres);
        Element position = document.createElement("Position");
        Element location = document.createElement("Location");
        location.setAttribute("X", String.valueOf(x));
        location.setAttribute("Y", String.valueOf(y));
        location.setAttribute("Z", "0");
        position.appendChild(location);
        Element axis = document.createElement("Axis");
        axis.setAttribute("X", "0");
        axis.setAttribute("Y", "0");
        axis.setAttribute("Z", "1");
        position.appendChild(axis);
        Element reference = document.createElement("Reference");
        reference.setAttribute("X", "1");
        reference.setAttribute("Y", "0");
        reference.setAttribute("Z", "0");
        position.appendChild(reference);
        textElement.appendChild(position);
        parent.appendChild(textElement);
    }

    static List<StreamInterface> resolveInletStreams(ProcessEquipmentInterface unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Formats a numeric value for display in equipment bar labels.
     *
     * @param value the value to format
     * @return formatted string
     */
    private static String formatValue(double value) {
        if (Math.abs(value) < 0.01) {
            return "0";
        }
        if (Math.abs(value - Math.round(value)) < 0.01) {
            return String.valueOf(Math.round(value));
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }

    static double[] computeInstrumentPosition(EquipmentPosition equipmentPos, int instrumentIndex, int totalInstruments) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendMeasuringLine(Document document, Element parent, double tapX, double tapY, double bubbleX, double bubbleY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * ISA-5.1 signal / connecting line kinds, each rendered with a distinct line type so the measurement
     * (sensor&rarr;controller) and command (controller&rarr;final element) sides of a loop are visually distinguishable,
     * as required by ANSI/ISA-5.1-2009.
     */
    enum SignalLineKind {

        /**
         * Undefined instrument signal — dashed (legacy default).
         */
        GENERIC(2),
        /**
         * Electrical signal (e.g. 4-20&nbsp;mA transmitter output) — dashed with dots.
         */
        ELECTRIC(2),
        /**
         * Pneumatic signal (e.g. control-valve actuation) — single slash hatch (dash-dot).
         */
        PNEUMATIC(3),
        /**
         * Software / data link (e.g. fieldbus, internal system link) — long dash with circles.
         */
        SOFTWARE(4),
        /**
         * Capillary tube (filled thermal system) — cross-hatched (dotted).
         */
        CAPILLARY(1);

        /**
         * DEXPI line type code for this signal kind.
         */
        private final int lineType;

        /**
         * Creates a signal line kind.
         *
         * @param lineType DEXPI line type code
         */
        SignalLineKind(int lineType) {
            this.lineType = lineType;
        }

        int getLineType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    static void appendSignalLine(Document document, Element parent, double fromX, double fromY, double toX, double toY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendSignalLine(Document document, Element parent, double fromX, double fromY, double toX, double toY, SignalLineKind kind) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ---- Off-page connectors (ISA-5.1 / ISO 10628) ----
    static void appendOffPageConnector(Document document, Element parent, double x, double y, String reference, boolean pointingRight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ---- Line-crossing jumps (ISO 10628) ----
    static boolean appendCrossingHop(Document document, Element parent, double hX1, double hX2, double hY, double vX, double vY1, double vY2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ---- Drawing border & title block ----
    static double[] computeSheetSize(Map<String, EquipmentPosition> positions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static int[] computePageGrid(double totalWidth, double totalHeight, double maxPageWidth, double maxPageHeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendContinuationArrow(Document document, Element parent, double x, double y, String direction, String targetSheet) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendDrawing(Document document, Element parent, String drawingName, String drawingNumber, String revision, String date, double sheetWidth, double sheetHeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Appends the outer and inner border rectangles.
     *
     * @param document the XML document
     * @param border the DrawingBorder element
     * @param sheetWidth the sheet width in mm
     * @param sheetHeight the sheet height in mm
     */
    private static void appendDrawingBorderLines(Document document, Element border, double sheetWidth, double sheetHeight) {
        // Outer thin border
        appendBorderRect(document, border, 1.0, 1.0, sheetWidth - 1.0, sheetHeight - 1.0, 0.3);
        // Inner thick border
        appendBorderRect(document, border, BORDER_MARGIN, BORDER_MARGIN, sheetWidth - BORDER_MARGIN, sheetHeight - BORDER_MARGIN, 0.6);
    }

    /**
     * Appends a rectangle as a closed PolyLine.
     *
     * @param document the XML document
     * @param parent the parent element
     * @param x1 left X
     * @param y1 bottom Y
     * @param x2 right X
     * @param y2 top Y
     * @param lineWeight the line weight
     */
    private static void appendBorderRect(Document document, Element parent, double x1, double y1, double x2, double y2, double lineWeight) {
        Element poly = document.createElement("PolyLine");
        poly.setAttribute("NumPoints", "5");
        Element pres = document.createElement("Presentation");
        pres.setAttribute("LineType", "0");
        pres.setAttribute("LineWeight", String.valueOf(lineWeight));
        pres.setAttribute("R", "0");
        pres.setAttribute("G", "0");
        pres.setAttribute("B", "0");
        poly.appendChild(pres);
        appendCoordinate(document, poly, x1, y1);
        appendCoordinate(document, poly, x2, y1);
        appendCoordinate(document, poly, x2, y2);
        appendCoordinate(document, poly, x1, y2);
        appendCoordinate(document, poly, x1, y1);
        parent.appendChild(poly);
    }

    /**
     * Appends column/row zone markers along the border edges (A-F vertical, 1-8 horizontal).
     *
     * @param document the XML document
     * @param border the DrawingBorder element
     * @param sheetWidth the sheet width in mm
     * @param sheetHeight the sheet height in mm
     */
    private static void appendColumnRowMarkers(Document document, Element border, double sheetWidth, double sheetHeight) {
        double innerLeft = BORDER_MARGIN;
        double innerRight = sheetWidth - BORDER_MARGIN;
        double innerBottom = BORDER_MARGIN;
        double innerTop = sheetHeight - BORDER_MARGIN;
        double drawableWidth = innerRight - innerLeft;
        double drawableHeight = innerTop - innerBottom;
        // Horizontal column markers — scale count to sheet width
        int cols = Math.max(8, (int) Math.ceil(sheetWidth / 52.0));
        double colWidth = drawableWidth / cols;
        for (int i = 0; i < cols; i++) {
            double cx = innerLeft + (i + 0.5) * colWidth;
            String num = String.valueOf(i + 1);
            // Top edge
            appendBorderText(document, border, num, cx, sheetHeight - 2.5);
            // Bottom edge
            appendBorderText(document, border, num, cx, 2.5);
            // Tick marks
            if (i > 0) {
                double tickX = innerLeft + i * colWidth;
                appendBorderTick(document, border, tickX, 1.0, tickX, innerBottom);
                appendBorderTick(document, border, tickX, sheetHeight - 1.0, tickX, innerTop);
            }
        }
        // Vertical row markers (lettered A-F)
        int rows = 6;
        double rowHeight = drawableHeight / rows;
        for (int i = 0; i < rows; i++) {
            double cy = innerBottom + (i + 0.5) * rowHeight;
            String letter = String.valueOf((char) ('A' + rows - 1 - i));
            // Left edge
            appendBorderText(document, border, letter, 2.5, cy);
            // Right edge
            appendBorderText(document, border, letter, sheetWidth - 2.5, cy);
            // Tick marks
            if (i > 0) {
                double tickY = innerBottom + i * rowHeight;
                appendBorderTick(document, border, 1.0, tickY, innerLeft, tickY);
                appendBorderTick(document, border, sheetWidth - 1.0, tickY, innerRight, tickY);
            }
        }
    }

    /**
     * Appends a border zone label (column number or row letter).
     *
     * @param document the XML document
     * @param parent the DrawingBorder element
     * @param text the label text
     * @param x X coordinate
     * @param y Y coordinate
     */
    private static void appendBorderText(Document document, Element parent, String text, double x, double y) {
        Element textElem = document.createElement("Text");
        textElem.setAttribute("String", text);
        textElem.setAttribute("Font", FONT_NAME);
        textElem.setAttribute("Height", "2.85");
        textElem.setAttribute("Width", "0");
        textElem.setAttribute("Justification", "CenterCenter");
        Element pres = document.createElement("Presentation");
        pres.setAttribute("R", "0");
        pres.setAttribute("G", "0");
        pres.setAttribute("B", "0");
        textElem.appendChild(pres);
        Element position = document.createElement("Position");
        Element location = document.createElement("Location");
        location.setAttribute("X", String.valueOf(x));
        location.setAttribute("Y", String.valueOf(y));
        location.setAttribute("Z", "0");
        position.appendChild(location);
        Element axis = document.createElement("Axis");
        axis.setAttribute("X", "0");
        axis.setAttribute("Y", "0");
        axis.setAttribute("Z", "1");
        position.appendChild(axis);
        Element ref = document.createElement("Reference");
        ref.setAttribute("X", "1");
        ref.setAttribute("Y", "0");
        ref.setAttribute("Z", "0");
        position.appendChild(ref);
        textElem.appendChild(position);
        parent.appendChild(textElem);
    }

    /**
     * Appends a short tick mark line in the border margin.
     *
     * @param document the XML document
     * @param parent the DrawingBorder element
     * @param x1 start X
     * @param y1 start Y
     * @param x2 end X
     * @param y2 end Y
     */
    private static void appendBorderTick(Document document, Element parent, double x1, double y1, double x2, double y2) {
        Element poly = document.createElement("PolyLine");
        poly.setAttribute("NumPoints", "2");
        Element pres = document.createElement("Presentation");
        pres.setAttribute("LineType", "0");
        pres.setAttribute("LineWeight", "0.3");
        pres.setAttribute("R", "0");
        pres.setAttribute("G", "0");
        pres.setAttribute("B", "0");
        poly.appendChild(pres);
        appendCoordinate(document, poly, x1, y1);
        appendCoordinate(document, poly, x2, y2);
        parent.appendChild(poly);
    }

    /**
     * Appends the title block label in the bottom-right corner of the drawing.
     *
     * @param document the XML document
     * @param drawing the Drawing element
     * @param drawingName the drawing title
     * @param drawingNumber the drawing number
     * @param revision the revision
     * @param date the date string
     * @param sheetWidth the width of the drawing sheet in layout units
     */
    private static void appendTitleBlock(Document document, Element drawing, String drawingName, String drawingNumber, String revision, String date, double sheetWidth) {
        Element label = document.createElement("Label");
        label.setAttribute("ID", "TitleBlock-1");
        label.setAttribute("ComponentClass", "Label");
        label.setAttribute("ComponentClassURI", "http://sandbox.dexpi.org/rdl/Label");
        double blockLeft = sheetWidth - BORDER_MARGIN - TITLE_BLOCK_WIDTH;
        double blockRight = sheetWidth - BORDER_MARGIN;
        double blockBottom = BORDER_MARGIN;
        double blockTop = BORDER_MARGIN + TITLE_BLOCK_HEIGHT;
        // Outer frame
        appendBorderRect(document, label, blockLeft, blockBottom, blockRight, blockTop, 0.58);
        // Row 1 (bottom): DRAWN BY | date | DRAWING NO | number
        double row1Bottom = blockBottom;
        double row1Top = row1Bottom + TITLE_ROW_HEIGHT;
        double col2 = blockLeft + 40.0;
        double col3 = blockLeft + 70.0;
        double col4 = blockLeft + 90.0;
        appendTitleCell(document, label, blockLeft, row1Bottom, col2, row1Top, "DRAWN BY");
        appendTitleCell(document, label, col2, row1Bottom, col3, row1Top, date != null ? date : "");
        appendTitleCell(document, label, col3, row1Bottom, col4, row1Top, "DRAWING NO");
        appendTitleCell(document, label, col4, row1Bottom, blockRight, row1Top, drawingNumber != null ? drawingNumber : "");
        // Row 2: CHECKED BY | - | REV | revision
        double row2Bottom = row1Top;
        double row2Top = row2Bottom + TITLE_ROW_HEIGHT;
        appendTitleCell(document, label, blockLeft, row2Bottom, col2, row2Top, "CHECKED BY");
        appendTitleCell(document, label, col2, row2Bottom, col3, row2Top, "-");
        appendTitleCell(document, label, col3, row2Bottom, col4, row2Top, "REV");
        appendTitleCell(document, label, col4, row2Bottom, blockRight, row2Top, revision != null ? revision : "0");
        // Row 3: APPROVED BY | - | STATUS | IFC
        double row3Bottom = row2Top;
        double row3Top = row3Bottom + TITLE_ROW_HEIGHT;
        appendTitleCell(document, label, blockLeft, row3Bottom, col2, row3Top, "APPROVED BY");
        appendTitleCell(document, label, col2, row3Bottom, col3, row3Top, "-");
        appendTitleCell(document, label, col3, row3Bottom, col4, row3Top, "STATUS");
        appendTitleCell(document, label, col4, row3Bottom, blockRight, row3Top, "IFC");
        // Row 4-6: Main title area (Name of drawing, large font)
        double titleBottom = row3Top;
        appendBorderRect(document, label, blockLeft, titleBottom, blockRight, blockTop, 0.28);
        // Centred title text
        double titleCenterX = (blockLeft + blockRight) / 2.0;
        double titleCenterY = (titleBottom + blockTop) / 2.0 + 4.0;
        appendTitleText(document, label, drawingName != null ? drawingName : "Process & Instrument Diagram", titleCenterX, titleCenterY, TITLE_MAIN_FONT_HEIGHT, "CenterCenter");
        // ISO 7200 legal owner / originator line
        appendTitleText(document, label, "Owner: NeqSim  |  Originator: NeqSim DEXPI Export", titleCenterX, titleCenterY - 4.5, TITLE_FONT_HEIGHT, "CenterCenter");
        // ISO 7200 document-type / scale / sheet line
        appendTitleText(document, label, "Type: P&ID   Scale: NTS   Sheet: 1 of 1   Lang: EN", titleCenterX, titleCenterY - 8.5, TITLE_FONT_HEIGHT, "CenterCenter");
        drawing.appendChild(label);
    }

    /**
     * Appends a cell in the title block with a border and text.
     *
     * @param document the XML document
     * @param parent the label element
     * @param x1 left X
     * @param y1 bottom Y
     * @param x2 right X
     * @param y2 top Y
     * @param text the cell text
     */
    private static void appendTitleCell(Document document, Element parent, double x1, double y1, double x2, double y2, String text) {
        appendBorderRect(document, parent, x1, y1, x2, y2, 0.28);
        appendTitleText(document, parent, text, x1 + 1.2, y1 + 1.5, TITLE_FONT_HEIGHT, "LeftBottom");
    }

    /**
     * Appends a text element for the title block.
     *
     * @param document the XML document
     * @param parent the parent element
     * @param text the text string
     * @param x X position
     * @param y Y position
     * @param fontSize font height
     * @param justification text justification
     */
    private static void appendTitleText(Document document, Element parent, String text, double x, double y, double fontSize, String justification) {
        Element textElem = document.createElement("Text");
        textElem.setAttribute("String", text);
        textElem.setAttribute("Font", FONT_NAME);
        textElem.setAttribute("Height", String.valueOf(fontSize));
        textElem.setAttribute("Width", "0");
        textElem.setAttribute("Justification", justification);
        Element pres = document.createElement("Presentation");
        pres.setAttribute("R", "0");
        pres.setAttribute("G", "0");
        pres.setAttribute("B", "0");
        textElem.appendChild(pres);
        Element position = document.createElement("Position");
        Element location = document.createElement("Location");
        location.setAttribute("X", String.valueOf(x));
        location.setAttribute("Y", String.valueOf(y));
        location.setAttribute("Z", "0");
        position.appendChild(location);
        Element axis = document.createElement("Axis");
        axis.setAttribute("X", "0");
        axis.setAttribute("Y", "0");
        axis.setAttribute("Z", "1");
        position.appendChild(axis);
        Element ref = document.createElement("Reference");
        ref.setAttribute("X", "1");
        ref.setAttribute("Y", "0");
        ref.setAttribute("Z", "0");
        position.appendChild(ref);
        textElem.appendChild(position);
        parent.appendChild(textElem);
    }

    // ---- Flow direction arrows ----
    static void appendFlowArrow(Document document, Element parent, double fromX, double fromY, double toX, double toY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ---- Stream number labels on connection lines ----
    static void appendStreamLabel(Document document, Element parent, String streamNumber, double fromX, double fromY, double toX, double toY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ---- Stream data table ----
    static void appendStreamTable(Document document, Element parent, List<StreamTableEntry> streamData) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Appends a text element for the stream table.
     *
     * @param document the XML document
     * @param parent the label element
     * @param text the text string
     * @param x X position
     * @param y Y position
     * @param justification text justification
     */
    private static void appendTableText(Document document, Element parent, String text, double x, double y, String justification) {
        Element textElem = document.createElement("Text");
        textElem.setAttribute("String", text != null ? text : "-");
        textElem.setAttribute("Font", FONT_NAME);
        textElem.setAttribute("Height", String.valueOf(TABLE_FONT_HEIGHT));
        textElem.setAttribute("Width", "0");
        textElem.setAttribute("Justification", justification);
        Element pres = document.createElement("Presentation");
        pres.setAttribute("R", "0");
        pres.setAttribute("G", "0");
        pres.setAttribute("B", "0");
        textElem.appendChild(pres);
        Element position = document.createElement("Position");
        Element location = document.createElement("Location");
        location.setAttribute("X", String.valueOf(x));
        location.setAttribute("Y", String.valueOf(y));
        location.setAttribute("Z", "0");
        position.appendChild(location);
        Element axis = document.createElement("Axis");
        axis.setAttribute("X", "0");
        axis.setAttribute("Y", "0");
        axis.setAttribute("Z", "1");
        position.appendChild(axis);
        Element ref = document.createElement("Reference");
        ref.setAttribute("X", "1");
        ref.setAttribute("Y", "0");
        ref.setAttribute("Z", "0");
        position.appendChild(ref);
        textElem.appendChild(position);
        parent.appendChild(textElem);
    }

    /**
     * Holds stream data for a single column in the stream data table.
     */
    static final class StreamTableEntry {

        /**
         * Stream name/number.
         */
        final String name;

        /**
         * Temperature in Celsius.
         */
        final String temperatureC;

        /**
         * Pressure in bara.
         */
        final String pressureBara;

        /**
         * Mass flow rate in kg/hr.
         */
        final String flowKgHr;

        /**
         * Phase description (Gas, Liquid, Two-phase).
         */
        final String phase;

        /**
         * Creates a stream table entry.
         *
         * @param name stream name
         * @param temperatureC temperature string
         * @param pressureBara pressure string
         * @param flowKgHr flow rate string
         * @param phase phase description
         */
        StreamTableEntry(String name, String temperatureC, String pressureBara, String flowKgHr, String phase) {
            this.name = name;
            this.temperatureC = temperatureC;
            this.pressureBara = pressureBara;
            this.flowKgHr = flowKgHr;
            this.phase = phase;
        }
    }

    // ==== Battery limit boundary (NORSOK Z-003 / ISO 10628) ====
    static void appendBatteryLimitBoundary(Document document, Element parent, Map<String, EquipmentPosition> positions, String areaLabel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Valve fail position marker (NORSOK Z-003) ====
    static void appendFailPositionMarker(Document document, Element parent, String failPosition, double x, double y) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== PST (Partial Stroke Test) marker (IEC 61508 / IEC 61511) ====
    static void appendPstMarker(Document document, Element parent, double x, double y) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Heat trace indication (ISO 10628 / NORSOK Z-003) ====
    static void appendHeatTraceMark(Document document, Element parent, String traceType, double fromX, double fromY, double toX, double toY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Equipment weight & COG annotation ====
    static void appendWeightAnnotation(Document document, Element parent, double dryWeightKg, double operatingWeightKg, double x, double y) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Sample point symbol (ISO 10628) ====
    static void appendSamplePoint(Document document, Element parent, String tag, double x, double y) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Gauge glass symbol (ISO 10628) ====
    static void appendGaugeGlass(Document document, Element parent, double x, double yTop, double yBottom) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Insulation symbol (ISO 10628 / NORSOK Z-003) ====
    static void appendInsulationMark(Document document, Element parent, String insulationCode, double fromX, double fromY, double toX, double toY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Equipment orientation marker (ISO 10628) ====
    static void appendOrientationMarker(Document document, Element parent, String orientation, double x, double y) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== SIL level marker on instruments (IEC 61511 / NORSOK Z-003) ====
    static void appendSilMarker(Document document, Element parent, int silLevel, double x, double y) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Utility line type rendering ====
    // ==== Solenoid actuator marker (ISA 5.1) ====
    static void appendSolenoidMarker(Document document, Element parent, double valveX, double valveY, double controllerX, double controllerY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendStyledConnectionLine(Document document, Element parent, double fromX, double fromY, double toX, double toY, int lineType, String colorR, String colorG, String colorB) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendStyledConnectionLine(Document document, Element parent, double fromX, double fromY, double toX, double toY, int lineType, double lineWeight, String colorR, String colorG, String colorB) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendServiceConnectionLine(Document document, Element parent, double fromX, double fromY, double toX, double toY, DexpiServiceClassifier.ServiceType service) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Utility supply connection points (ISO 10628) ====
    static void appendUtilityConnectionPoint(Document document, Element parent, String utilityCode, double x, double y, double targetX, double targetY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Line ID format label (ISO 10628 / NORSOK Z-003) ====
    static void appendLineIdLabel(Document document, Element parent, String lineSize, String fluidCode, String lineNumber, String pipingClass, double fromX, double fromY, double toX, double toY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void appendLineIdLabel(Document document, Element parent, String lineId, double fromX, double fromY, double toX, double toY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==== Revision history table (NORSOK Z-003) ====
    static void appendRevisionHistory(Document document, Element drawing, List<String[]> revisions, double sheetWidth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Appends a cell for the revision history table.
     *
     * @param document the XML document
     * @param parent the label element
     * @param x1 left X
     * @param y1 bottom Y
     * @param x2 right X
     * @param y2 top Y
     * @param text the cell text
     */
    private static void appendRevisionCell(Document document, Element parent, double x1, double y1, double x2, double y2, String text) {
        appendBorderRect(document, parent, x1, y1, x2, y2, 0.2);
        Element textElem = document.createElement("Text");
        textElem.setAttribute("String", text != null ? text : "");
        textElem.setAttribute("Font", FONT_NAME);
        textElem.setAttribute("Height", String.valueOf(LEGEND_FONT_HEIGHT));
        textElem.setAttribute("Width", "0");
        textElem.setAttribute("Justification", "LeftBottom");
        Element pres = document.createElement("Presentation");
        pres.setAttribute("R", "0");
        pres.setAttribute("G", "0");
        pres.setAttribute("B", "0");
        textElem.appendChild(pres);
        Element position = document.createElement("Position");
        Element location = document.createElement("Location");
        location.setAttribute("X", String.valueOf(x1 + 0.8));
        location.setAttribute("Y", String.valueOf(y1 + 1.0));
        location.setAttribute("Z", "0");
        position.appendChild(location);
        Element axis = document.createElement("Axis");
        axis.setAttribute("X", "0");
        axis.setAttribute("Y", "0");
        axis.setAttribute("Z", "1");
        position.appendChild(axis);
        Element ref = document.createElement("Reference");
        ref.setAttribute("X", "1");
        ref.setAttribute("Y", "0");
        ref.setAttribute("Z", "0");
        position.appendChild(ref);
        textElem.appendChild(position);
        parent.appendChild(textElem);
    }

    // ==== Symbol legend / key box (ISO 10628 / NORSOK Z-003) ====
    static void appendSymbolLegend(Document document, Element parent, List<String[]> entries) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Appends text for the symbol legend box.
     *
     * @param document the XML document
     * @param parent the label element
     * @param text the text string
     * @param x X position
     * @param y Y position
     * @param justification text justification
     * @param fontSize font height as string
     */
    private static void appendLegendText(Document document, Element parent, String text, double x, double y, String justification, String fontSize) {
        Element textElem = document.createElement("Text");
        textElem.setAttribute("String", text);
        textElem.setAttribute("Font", FONT_NAME);
        textElem.setAttribute("Height", fontSize);
        textElem.setAttribute("Width", "0");
        textElem.setAttribute("Justification", justification);
        Element pres = document.createElement("Presentation");
        pres.setAttribute("R", "0");
        pres.setAttribute("G", "0");
        pres.setAttribute("B", "0");
        textElem.appendChild(pres);
        Element position = document.createElement("Position");
        Element location = document.createElement("Location");
        location.setAttribute("X", String.valueOf(x));
        location.setAttribute("Y", String.valueOf(y));
        location.setAttribute("Z", "0");
        position.appendChild(location);
        Element axis = document.createElement("Axis");
        axis.setAttribute("X", "0");
        axis.setAttribute("Y", "0");
        axis.setAttribute("Z", "1");
        position.appendChild(axis);
        Element ref = document.createElement("Reference");
        ref.setAttribute("X", "1");
        ref.setAttribute("Y", "0");
        ref.setAttribute("Z", "0");
        position.appendChild(ref);
        textElem.appendChild(position);
        parent.appendChild(textElem);
    }
}
