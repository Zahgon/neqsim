package neqsim.process.processmodel.dexpi;

/**
 * Composes a complete pipe line-identification number following the NORSOK Z-003 / PIP PIC001 convention.
 *
 * <p>
 * The full line number concatenates the nominal size, fluid (service) code, a sequential line number, the piping
 * (material) class and an optional insulation code, separated by hyphens:
 * </p>
 *
 * <pre>
 *   SIZE"-FLUIDCODE-SEQUENCE-PIPINGCLASS[-INSULATION]
 *   e.g.  6"-PG-1001-A1B-H25
 * </pre>
 *
 * <p>
 * where {@code H25} denotes 25&nbsp;mm of heat-conservation insulation. Empty or missing fields are omitted so a
 * partially specified line still produces a sensible identifier.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
final class NorsokLineNumber {

    /**
     * Nominal pipe size including the inch double-quote, e.g. {@code 6"}.
     */
    private String size;

    /**
     * Fluid / service code, e.g. {@code PG} (process gas).
     */
    private String fluidCode;

    /**
     * Sequential line number, e.g. {@code 1001}.
     */
    private String sequence;

    /**
     * Piping (material) class, e.g. {@code A1B}.
     */
    private String pipingClass;

    /**
     * Optional insulation code, e.g. {@code H25} or {@code PP}.
     */
    private String insulation;

    /**
     * Creates an empty line-number builder.
     */
    NorsokLineNumber() {
    }

    NorsokLineNumber size(String sizeValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    NorsokLineNumber fluidCode(String code) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    NorsokLineNumber sequence(String seq) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    NorsokLineNumber pipingClass(String clazz) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    NorsokLineNumber insulation(String code) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    String build() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Appends a field with a leading hyphen when the builder already has content.
     *
     * @param sb the target buffer
     * @param field the field value (skipped when null)
     */
    private static void appendField(StringBuilder sb, String field) {
        if (field == null) {
            return;
        }
        if (sb.length() > 0) {
            sb.append('-');
        }
        sb.append(field);
    }

    /**
     * Trims a string, returning null when the result is empty.
     *
     * @param value the input (may be null)
     * @return the trimmed value, or null when blank
     */
    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }
}
