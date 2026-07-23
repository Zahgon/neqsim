package neqsim.process.mechanicaldesign.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.mechanicaldesign.DesignLimitData;

/**
 * Loads mechanical design limits from a CSV file. The file is expected to contain the columns {@code EQUIPMENTTYPE},
 * {@code COMPANY}, {@code MAXPRESSURE}, {@code MINPRESSURE}, {@code MAXTEMPERATURE}, {@code MINTEMPERATURE},
 * {@code CORROSIONALLOWANCE}, and {@code JOINTEFFICIENCY}. Column order is flexible as long as the header matches.
 */
public class CsvMechanicalDesignDataSource implements MechanicalDesignDataSource {

    private static final Logger logger = LogManager.getLogger(CsvMechanicalDesignDataSource.class);

    private final Path csvPath;

    public CsvMechanicalDesignDataSource(Path csvPath) {
        this.csvPath = csvPath;
    }

    @Override
    public Optional<DesignLimitData> getDesignLimits(String equipmentTypeName, String companyIdentifier) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private DesignLimitData parse(String[] tokens, ColumnIndex index) {
        DesignLimitData.Builder builder = DesignLimitData.builder();
        builder.maxPressure(parseDouble(tokens, index.maxPressureIndex));
        builder.minPressure(parseDouble(tokens, index.minPressureIndex));
        builder.maxTemperature(parseDouble(tokens, index.maxTemperatureIndex));
        builder.minTemperature(parseDouble(tokens, index.minTemperatureIndex));
        builder.corrosionAllowance(parseDouble(tokens, index.corrosionAllowanceIndex));
        builder.jointEfficiency(parseDouble(tokens, index.jointEfficiencyIndex));
        return builder.build();
    }

    private double parseDouble(String[] tokens, int index) {
        if (index < 0 || index >= tokens.length) {
            return Double.NaN;
        }
        try {
            return Double.parseDouble(tokens[index].trim());
        } catch (NumberFormatException ex) {
            return Double.NaN;
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static final class ColumnIndex {

        private final int equipmentTypeIndex;

        private final int companyIndex;

        private final int maxPressureIndex;

        private final int minPressureIndex;

        private final int maxTemperatureIndex;

        private final int minTemperatureIndex;

        private final int corrosionAllowanceIndex;

        private final int jointEfficiencyIndex;

        private ColumnIndex(int equipmentTypeIndex, int companyIndex, int maxPressureIndex, int minPressureIndex, int maxTemperatureIndex, int minTemperatureIndex, int corrosionAllowanceIndex, int jointEfficiencyIndex) {
            this.equipmentTypeIndex = equipmentTypeIndex;
            this.companyIndex = companyIndex;
            this.maxPressureIndex = maxPressureIndex;
            this.minPressureIndex = minPressureIndex;
            this.maxTemperatureIndex = maxTemperatureIndex;
            this.minTemperatureIndex = minTemperatureIndex;
            this.corrosionAllowanceIndex = corrosionAllowanceIndex;
            this.jointEfficiencyIndex = jointEfficiencyIndex;
        }

        static ColumnIndex from(String[] columns) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        int requiredLength() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private static int indexOf(String[] columns, String name) {
            for (int i = 0; i < columns.length; i++) {
                if (name.equalsIgnoreCase(columns[i].trim())) {
                    return i;
                }
            }
            return -1;
        }
    }
}
