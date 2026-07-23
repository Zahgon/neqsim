package neqsim.process.mechanicaldesign.torg;

import java.util.List;
import java.util.Optional;

/**
 * Interface for loading Technical Requirements Documents (TORG) from various data sources.
 *
 * <p>
 * Implementations can load TORG data from:
 * </p>
 * <ul>
 * <li>CSV files</li>
 * <li>Databases</li>
 * <li>JSON/XML configuration files</li>
 * <li>Web services/APIs</li>
 * </ul>
 *
 * @author esol
 * @version 1.0
 */
public interface TorgDataSource {

    /**
     * Load a TORG document by project identifier.
     *
     * @param projectId the project identifier
     * @return optional containing the TORG if found
     */
    Optional<TechnicalRequirementsDocument> loadByProjectId(String projectId);

    /**
     * Load a TORG document by company and project name.
     *
     * @param companyIdentifier the company identifier
     * @param projectName the project name
     * @return optional containing the TORG if found
     */
    Optional<TechnicalRequirementsDocument> loadByCompanyAndProject(String companyIdentifier, String projectName);

    /**
     * Get a list of available project identifiers.
     *
     * @return list of project IDs available in this data source
     */
    List<String> getAvailableProjectIds();

    /**
     * Get a list of available companies.
     *
     * @return list of company identifiers
     */
    List<String> getAvailableCompanies();

    default boolean hasProject(String projectId) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default boolean store(TechnicalRequirementsDocument torg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default boolean update(TechnicalRequirementsDocument torg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default boolean isWritable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
