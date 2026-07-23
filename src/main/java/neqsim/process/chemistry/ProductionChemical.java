package neqsim.process.chemistry;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents a production chemical used in oil and gas operations.
 *
 * <p>
 * A production chemical is characterised by its type (function), active ingredient family (chemistry), concentration of
 * the active ingredient, ionic nature, pH, and a temperature stability range. These properties drive compatibility
 * evaluation against other chemicals and the produced fluid (water, oil, gas, solids) by
 * {@link ChemicalCompatibilityAssessor}.
 * </p>
 *
 * <p>
 * Use the static factory methods (e.g. {@link #scaleInhibitor(String, double)},
 * {@link #corrosionInhibitor(String, double)}) for typical defaults. The instance can be tuned with the setters before
 * evaluation.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class ProductionChemical implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Functional category of a production chemical.
     */
    public enum ChemicalType {

        /**
         * Scale inhibitor (phosphonate, polymaleate, polyacrylate).
         */
        SCALE_INHIBITOR,
        /**
         * Corrosion inhibitor (film-forming amine, imidazoline, quaternary).
         */
        CORROSION_INHIBITOR,
        /**
         * Thermodynamic hydrate inhibitor (MEG, MeOH, DEG).
         */
        HYDRATE_INHIBITOR_THERMODYNAMIC,
        /**
         * Low dosage hydrate inhibitor: kinetic (KHI) or anti-agglomerant (AA).
         */
        HYDRATE_INHIBITOR_LDHI,
        /**
         * Demulsifier / emulsion breaker.
         */
        DEMULSIFIER,
        /**
         * Wax / paraffin inhibitor.
         */
        WAX_INHIBITOR,
        /**
         * Asphaltene inhibitor or dispersant.
         */
        ASPHALTENE_INHIBITOR,
        /**
         * Biocide for SRB / general microbial control.
         */
        BIOCIDE,
        /**
         * Oxygen scavenger (bisulphite-based).
         */
        OXYGEN_SCAVENGER,
        /**
         * H2S scavenger (triazine, iron-based).
         */
        H2S_SCAVENGER,
        /**
         * Antifoam (silicone, polyglycol).
         */
        ANTIFOAM,
        /**
         * Drag reducer (polymer-based).
         */
        DRAG_REDUCER,
        /**
         * pH adjuster (caustic, soda ash, mineral acid).
         */
        PH_ADJUSTER,
        /**
         * Mineral or organic acid for stimulation / cleaning.
         */
        ACID,
        /**
         * Chelating agent (EDTA, DTPA, NTA).
         */
        CHELANT,
        /**
         * Other / custom chemical.
         */
        OTHER
    }

    /**
     * Ionic nature of the active ingredient. Used by interaction rules to flag known incompatibilities (e.g. cationic CI
     * + anionic SI co-injection precipitation).
     */
    public enum IonicNature {

        /**
         * Cationic active ingredient (positively charged in solution).
         */
        CATIONIC,
        /**
         * Anionic active ingredient (negatively charged in solution).
         */
        ANIONIC,
        /**
         * Non-ionic active ingredient.
         */
        NON_IONIC,
        /**
         * Zwitterionic / amphoteric.
         */
        AMPHOTERIC,
        /**
         * Unknown / not specified.
         */
        UNKNOWN
    }

    // ─── Fields ─────────────────────────────────────────────
    /**
     * Chemical name / commercial identifier.
     */
    private String name = "";

    /**
     * Functional type.
     */
    private ChemicalType type = ChemicalType.OTHER;

    /**
     * Active ingredient family (free text, e.g. "phosphonate", "imidazoline").
     */
    private String activeIngredient = "";

    /**
     * Active ingredient concentration in the neat product (wt%).
     */
    private double activeWtPct = 100.0;

    /**
     * Injected dose or concentration in the produced fluid (ppm v/v unless noted).
     */
    private double dosagePpm = 0.0;

    /**
     * pH of the neat or diluted product.
     */
    private double pH = 7.0;

    /**
     * Ionic nature.
     */
    private IonicNature ionicNature = IonicNature.UNKNOWN;

    /**
     * Lower temperature stability limit in Celsius.
     */
    private double minTemperatureC = -20.0;

    /**
     * Upper temperature stability limit in Celsius.
     */
    private double maxTemperatureC = 150.0;

    /**
     * Solvent / carrier (e.g. "water", "methanol", "aromatic").
     */
    private String solvent = "water";

    /**
     * Density of the neat product in kg/m3.
     */
    private double densityKgM3 = 1000.0;

    /**
     * Free-form notes (vendor, batch, special handling).
     */
    private String notes = "";

    // ─── Constructors ───────────────────────────────────────
    /**
     * Default constructor.
     */
    public ProductionChemical() {
    }

    /**
     * Constructor with name and type.
     *
     * @param name chemical name
     * @param type functional type
     */
    public ProductionChemical(String name, ChemicalType type) {
        this.name = name;
        this.type = type;
    }

    // ─── Factory methods ────────────────────────────────────
    public static ProductionChemical scaleInhibitor(String name, double dosagePpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProductionChemical corrosionInhibitor(String name, double dosagePpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProductionChemical thermodynamicHydrateInhibitor(String name, double dosagePpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProductionChemical h2sScavenger(String name, double dosagePpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProductionChemical acid(String name, double activeWtPct) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ─── Setters ────────────────────────────────────────────
    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setType(ChemicalType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setActiveIngredient(String activeIngredient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setActiveWtPct(double wtPct) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDosagePpm(double dosagePpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPH(double pH) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIonicNature(IonicNature ionicNature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperatureRangeC(double minC, double maxC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolvent(String solvent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDensityKgM3(double kgM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNotes(String notes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ─── Getters ────────────────────────────────────────────
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ChemicalType getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getActiveIngredient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActiveWtPct() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDosagePpm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPH() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public IonicNature getIonicNature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSolvent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensityKgM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getNotes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ─── Output ─────────────────────────────────────────────
    public boolean isStableAt(double temperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
