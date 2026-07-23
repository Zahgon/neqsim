package neqsim.process.mechanicaldesign.designstandards;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Enumeration of supported international and industry design standards for mechanical design.
 *
 * <p>
 * Each standard type includes metadata about its code, name, applicable equipment types, default version, and the
 * design standard category it belongs to. Standards can be looked up by code or filtered by equipment type.
 * </p>
 *
 * <p>
 * The design standard categories align with the existing NeqSim mechanical design framework:
 * </p>
 * <ul>
 * <li>{@code pressure vessel design code} - For pressure vessel wall thickness calculations</li>
 * <li>{@code separator process design} - For separator sizing</li>
 * <li>{@code gas scrubber process design} - For scrubber sizing</li>
 * <li>{@code pipeline design codes} - For pipeline wall thickness</li>
 * <li>{@code compressor design codes} - For compressor design</li>
 * <li>{@code material plate design codes} - For plate material selection</li>
 * <li>{@code material pipe design codes} - For pipe material selection</li>
 * <li>{@code plate Joint Efficiency design codes} - For weld joint efficiency</li>
 * </ul>
 *
 * @author esol
 * @version 1.0
 */
public enum StandardType {

    // NORSOK Standards (Norwegian Shelf)
    NORSOK_L_001("NORSOK-L-001", "Pipeline systems", "Rev 6", new String[] { "Pipeline", "AdiabaticPipe", "Pipe" }, "pipeline design codes"),
    NORSOK_P_001("NORSOK-P-001", "Process design", "Rev 5", new String[] { "Separator", "ThreePhaseSeparator", "GasScrubber", "Scrubber" }, "separator process design"),
    NORSOK_P_002("NORSOK-P-002", "Process system design", "Rev 5", new String[] { "Separator", "ThreePhaseSeparator", "Compressor", "Pump" }, "separator process design"),
    NORSOK_M_001("NORSOK-M-001", "Materials selection", "Rev 6", new String[] { "Pipeline", "Separator", "ThreePhaseSeparator" }, "material plate design codes"),
    NORSOK_M_630("NORSOK-M-630", "Material data sheets for piping", "Rev 7", new String[] { "AdiabaticPipe", "Pipe", "Valve" }, "material pipe design codes"),
    // ASME Standards (American Society of Mechanical Engineers)
    ASME_VIII_DIV1("ASME-VIII-Div1", "Pressure Vessels Division 1", "2021", new String[] { "Separator", "ThreePhaseSeparator", "GasScrubber", "Scrubber", "Adsorber" }, "pressure vessel design code"),
    ASME_VIII_DIV2("ASME-VIII-Div2", "Pressure Vessels Division 2", "2021", new String[] { "Separator", "ThreePhaseSeparator", "GasScrubber", "Scrubber" }, "pressure vessel design code"),
    ASME_B31_3("ASME-B31.3", "Process Piping", "2022", new String[] { "AdiabaticPipe", "Pipe", "Valve" }, "pipeline design codes"),
    ASME_B31_4("ASME-B31.4", "Pipeline Transportation Liquid Hydrocarbons", "2022", new String[] { "Pipeline", "AdiabaticPipe" }, "pipeline design codes"),
    ASME_B31_8("ASME-B31.8", "Gas Transmission and Distribution Piping", "2022", new String[] { "Pipeline", "AdiabaticPipe" }, "pipeline design codes"),
    // API Standards (American Petroleum Institute)
    API_617("API-617", "Axial and Centrifugal Compressors", "8th Ed", new String[] { "Compressor" }, "compressor design codes"),
    API_610("API-610", "Centrifugal Pumps", "12th Ed", new String[] { "Pump" }, "pump design codes"),
    API_650("API-650", "Welded Tanks for Oil Storage", "13th Ed", new String[] { "Tank", "SimpleTankFiller" }, "pressure vessel design code"),
    API_620("API-620", "Large Welded Low-Pressure Storage Tanks", "13th Ed", new String[] { "Tank", "SimpleTankFiller" }, "pressure vessel design code"),
    API_660("API-660", "Shell and Tube Heat Exchangers", "9th Ed", new String[] { "HeatExchanger", "Heater", "Cooler" }, "heat exchanger design codes"),
    API_661("API-661", "Air-Cooled Heat Exchangers", "7th Ed", new String[] { "HeatExchanger", "Cooler" }, "heat exchanger design codes"),
    API_521("API-521", "Pressure-relieving and Depressuring Systems", "7th Ed", new String[] { "Valve", "ThrottlingValve" }, "valve design codes"),
    API_526("API-526", "Flanged Steel Pressure Relief Valves", "7th Ed", new String[] { "Valve", "ThrottlingValve" }, "valve design codes"),
    API_5L("API-5L", "Line Pipe", "46th Ed", new String[] { "Pipeline", "AdiabaticPipe", "Pipe" }, "material pipe design codes"),
    API_12J("API-12J", "Oil and Gas Separators", "8th Ed", new String[] { "Separator", "ThreePhaseSeparator", "GasScrubber" }, "separator process design"),
    // DNV Standards (Det Norske Veritas)
    DNV_ST_F101("DNV-ST-F101", "Submarine Pipeline Systems", "2021", new String[] { "Pipeline", "AdiabaticPipe" }, "pipeline design codes"),
    DNV_OS_F101("DNV-OS-F101", "Submarine Pipeline Systems (Legacy)", "2013", new String[] { "Pipeline", "AdiabaticPipe" }, "pipeline design codes"),
    DNV_RP_F105("DNV-RP-F105", "Free Spanning Pipelines", "2021", new String[] { "Pipeline", "AdiabaticPipe" }, "pipeline design codes"),
    // ISO Standards
    ISO_13623("ISO-13623", "Pipeline Transportation Systems", "2017", new String[] { "Pipeline", "AdiabaticPipe" }, "pipeline design codes"),
    ISO_15649("ISO-15649", "Petroleum and Natural Gas Process Piping", "2001", new String[] { "AdiabaticPipe", "Pipe" }, "pipeline design codes"),
    ISO_16812("ISO-16812", "Shell and Tube Heat Exchangers", "2019", new String[] { "HeatExchanger", "Heater", "Cooler" }, "heat exchanger design codes"),
    // ASTM Standards (American Society for Testing and Materials)
    ASTM_A106("ASTM-A106", "Seamless Carbon Steel Pipe", "2022", new String[] { "AdiabaticPipe", "Pipe", "Pipeline" }, "material pipe design codes"),
    ASTM_A516("ASTM-A516", "Pressure Vessel Plates Carbon Steel", "2022", new String[] { "Separator", "ThreePhaseSeparator", "GasScrubber", "Adsorber" }, "material plate design codes"),
    ASTM_A333("ASTM-A333", "Seamless Pipe for Low-Temperature Service", "2022", new String[] { "AdiabaticPipe", "Pipe", "Pipeline" }, "material pipe design codes"),
    // EN Standards (European)
    EN_13480("EN-13480", "Metallic Industrial Piping", "2017", new String[] { "AdiabaticPipe", "Pipe" }, "pipeline design codes"),
    EN_13445("EN-13445", "Unfired Pressure Vessels", "2021", new String[] { "Separator", "ThreePhaseSeparator", "GasScrubber" }, "pressure vessel design code"),
    // PD Standards (Published Document - UK)
    PD_5500("PD-5500", "Specification for Unfired Pressure Vessels", "2021", new String[] { "Separator", "ThreePhaseSeparator", "GasScrubber" }, "pressure vessel design code");

    private final String code;

    private final String name;

    private final String defaultVersion;

    private final String[] applicableEquipmentTypes;

    private final String designStandardCategory;

    /**
     * Constructor for StandardType.
     *
     * @param code the standard code identifier
     * @param name the full name of the standard
     * @param defaultVersion the default version to use
     * @param applicableEquipmentTypes equipment types this standard applies to
     * @param designStandardCategory the NeqSim design standard category key
     */
    StandardType(String code, String name, String defaultVersion, String[] applicableEquipmentTypes, String designStandardCategory) {
        this.code = code;
        this.name = name;
        this.defaultVersion = defaultVersion;
        this.applicableEquipmentTypes = applicableEquipmentTypes;
        this.designStandardCategory = designStandardCategory;
    }

    public String getCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDefaultVersion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getApplicableEquipmentTypes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDesignStandardCategory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean appliesTo(String equipmentType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static StandardType fromCode(String code) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<StandardType> getApplicableStandards(String equipmentType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<StandardType> getNorsokStandards() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<StandardType> getAsmeStandards() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<StandardType> getApiStandards() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<StandardType> getDnvStandards() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<StandardType> getByCategory(String category) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<StandardType> getIsoStandards() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<StandardType> getAstmStandards() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<StandardType> getEnStandards() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<String> getAllCategories() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
