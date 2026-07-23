package neqsim.thermo.util.readwrite;

import java.io.Serializable;

/**
 * A utility class for pretty printing a 2D string table.
 *
 * @author Even Solbraa
 */
public class TablePrinter implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    public static void printTable(String[][] table) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates the maximum width of each column in the table.
     *
     * @param table The 2D string table.
     * @return An array containing the maximum width of each column.
     */
    private static int[] getColumnWidths(String[][] table) {
        int columns = table[0].length;
        int[] columnWidths = new int[columns];
        for (String[] row : table) {
            for (int i = 0; i < columns; i++) {
                int width = row[i].length();
                if (width > columnWidths[i]) {
                    columnWidths[i] = width;
                }
            }
        }
        return columnWidths;
    }

    /**
     * Prints a horizontal line separator based on the column widths.
     *
     * @param columnWidths An array containing the maximum width of each column.
     */
    private static void printHorizontalLine(int[] columnWidths) {
        System.out.print("+");
        for (int width : columnWidths) {
            for (int i = 0; i < width + 2; i++) {
                System.out.print("-");
            }
            System.out.print("+");
        }
        System.out.println();
    }

    /**
     * Prints a row of the table with appropriate padding based on column widths.
     *
     * @param row The row of data to be printed.
     * @param columnWidths An array containing the maximum width of each column.
     */
    private static void printRow(String[] row, int[] columnWidths) {
        System.out.print("|");
        for (int i = 0; i < row.length; i++) {
            String cell = row[i];
            int padding = columnWidths[i] - cell.length();
            System.out.print(" " + cell);
            for (int j = 0; j < padding; j++) {
                System.out.print(" ");
            }
            System.out.print(" |");
        }
        System.out.println();
    }

    public static void printTable(double[][] table) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String[][] convertDoubleToString(double[][] doubleArray) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
