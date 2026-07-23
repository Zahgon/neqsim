package neqsim.process.mechanicaldesign.data;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import neqsim.process.mechanicaldesign.DesignLimitData;

/**
 * Data source used to supply mechanical design limits for process equipment.
 *
 * <p>
 * Implementations can load data from various sources including:
 * </p>
 * <ul>
 * <li>CSV files with company/standard specifications</li>
 * <li>Database tables</li>
 * <li>API endpoints</li>
 * <li>Configuration files</li>
 * </ul>
 *
 * @author esol
 * @version 1.1
 */
public interface MechanicalDesignDataSource {

    /**
     * Retrieve design limit data for a given equipment type and company identifier.
     *
     * @param equipmentTypeName canonical equipment type identifier (e.g. "Pipeline").
     * @param companyIdentifier company specific design code identifier.
     * @return optional design limit data if available.
     */
    Optional<DesignLimitData> getDesignLimits(String equipmentTypeName, String companyIdentifier);

    default Optional<DesignLimitData> getDesignLimitsByStandard(String standardCode, String version, String equipmentTypeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default List<String> getAvailableStandards(String equipmentTypeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default List<String> getAvailableVersions(String standardCode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default boolean hasStandard(String standardCode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
