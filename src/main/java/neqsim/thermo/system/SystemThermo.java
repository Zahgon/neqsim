package neqsim.thermo.system;

import static neqsim.thermo.ThermodynamicModelSettings.phaseFractionMinimumLimit;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.chemicalreactions.ChemicalReactionOperations;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.physicalproperties.interfaceproperties.InterfaceProperties;
import neqsim.physicalproperties.interfaceproperties.InterphasePropertiesInterface;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.characterization.Characterise;
import neqsim.thermo.characterization.OilAssayCharacterisation;
import neqsim.thermo.characterization.WaxCharacterise;
import neqsim.thermo.characterization.WaxModelInterface;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.mixingrule.EosMixingRulesInterface;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;
import neqsim.thermo.phase.PhaseEosInterface;
import neqsim.thermo.phase.PhaseHydrate;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhasePureComponentSolid;
import neqsim.thermo.phase.PhaseSolid;
import neqsim.thermo.phase.PhaseSolidComplex;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.phase.PhaseWax;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.database.NeqSimDataBase;
import neqsim.util.exception.InvalidInputException;
import neqsim.util.unit.Units;

/**
 * This is the base class of the System classes.
 *
 * @author Even Solbraa
 */
public abstract class SystemThermo implements SystemInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SystemThermo.class);

    // Class variables
    private static final int MAX_PHASES = 6;

    protected int a;

    protected boolean allowPhaseShift = true;

    protected int attractiveTermNumber = 0;

    /**
     * Fraction of moles_in_phase / moles_in_system. Cached.
     */
    protected double[] beta = new double[MAX_PHASES];

    protected String[] CapeOpenProperties10 = { "molecularWeight", "speedOfSound", "jouleThomsonCoefficient", "energy", "energy.Dtemperature", "gibbsFreeEnergy", "helmholtzFreeEnergy", "fugacityCoefficient", "logFugacityCoefficient", "logFugacityCoefficient.Dtemperature", "logFugacityCoefficient.Dpressure", "logFugacityCoefficient.Dmoles", "enthalpy", "enthalpy.Dmoles", "enthalpy.Dtemperature", "enthalpy.Dpressure", "entropy", "entropy.Dtemperature", "entropy.Dpressure", "entropy.Dmoles", "heatCapacity", "heatCapacityCv", "density", "density.Dtemperature", "density.Dpressure", "density.Dmoles", "volume", "volume.Dpressure", "volume.Dtemperature", "molecularWeight.Dtemperature", "molecularWeight.Dpressure", "molecularWeight.Dmoles", "compressibilityFactor" };

    // protected ArrayList<String> resultArray1 = new ArrayList<String>();
    protected String[] CapeOpenProperties11 = { "molecularWeight", "speedOfSound", "jouleThomsonCoefficient", "internalEnergy", "internalEnergy.Dtemperature", "gibbsEnergy", "helmholtzEnergy", "fugacityCoefficient", "logFugacityCoefficient", "logFugacityCoefficient.Dtemperature", "logFugacityCoefficient.Dpressure", "logFugacityCoefficient.Dmoles", "enthalpy", "enthalpy.Dmoles", "enthalpy.Dtemperature", "enthalpy.Dpressure", "entropy", "entropy.Dtemperature", "entropy.Dpressure", "entropy.Dmoles", "heatCapacityCp", "heatCapacityCv", "density", "density.Dtemperature", "density.Dpressure", "density.Dmoles", "volume", "volume.Dpressure", "volume.Dtemperature", "molecularWeight.Dtemperature", "molecularWeight.Dpressure", "molecularWeight.Dmoles", "compressibilityFactor" };

    public neqsim.thermo.characterization.Characterise characterization = null;

    protected boolean checkStability = true;

    protected ChemicalReactionOperations chemicalReactionOperations = null;

    protected boolean chemicalSystem = false;

    private ArrayList<String> componentNames = new ArrayList<String>();

    // TODO: componentNameTag is not working yet, a kind of alias-postfix for
    // Components from this
    // system that will be passed on to other systems. used to find originator of
    // specific components
    // or
    public String componentNameTag = "";

    /**
     * Critical pressure in bara.
     */
    protected double criticalPressure = 0;

    /**
     * Critical temperature in Kelvin.
     */
    protected double criticalTemperature = 0;

    // Object metadata
    protected String fluidInfo = "No Information Available";

    protected String fluidName = "DefaultName";

    private boolean forcePhaseTypes = false;

    protected boolean hydrateCheck = false;

    private boolean implementedCompositionDeriativesofFugacity = true;

    private boolean implementedPressureDeriativesofFugacity = true;

    private boolean implementedTemperatureDeriativesofFugacity = true;

    protected InterphasePropertiesInterface interfaceProp = null;

    // Initialization
    boolean isInitialized = false;

    /**
     * Maximum allowed number of phases.
     */
    public int maxNumberOfPhases = 2;

    private MixingRuleTypeInterface mixingRuleType;

    protected String modelName = "Default";

    protected boolean multiPhaseCheck = false;

    protected boolean enhancedMultiPhaseCheck = false;

    private boolean multiphaseWaxCheck = false;

    private String waxModelTypeName = "Pedersen";

    // todo: replace numberOfComponents with length of componentNames.
    protected int numberOfComponents = 0;

    /**
     * Number of phases in use/existing.
     */
    protected int numberOfPhases = 2;

    protected boolean numericDerivatives = false;

    /**
     * Array containing all phases of System. NB! Phases are reorered according to density, use phaseIndex to keep track
     * of the creation order.
     */
    protected PhaseInterface[] phaseArray = new PhaseInterface[MAX_PHASES];

    /**
     * Array of indexes to phaseArray keeping track of the creation order of the phases where 0 is the first created phase
     * and the lowest number is the phase created last.
     */
    protected int[] phaseIndex;

    // PhaseType of phases belonging to system.
    protected PhaseType[] phaseType = new PhaseType[MAX_PHASES];

    protected String[][] resultTable = null;

    protected boolean solidPhaseCheck = false;

    protected neqsim.standards.StandardInterface standard = null;

    private double totalNumberOfMoles = 0;

    private boolean useTVasIndependentVariables = false;

    protected neqsim.thermo.characterization.WaxCharacterise waxCharacterisation = null;

    protected transient OilAssayCharacterisation oilAssayCharacterisation = null;

    /**
     * Constructor for SystemThermo.
     */
    public SystemThermo() {
        characterization = new Characterise(this);
        interfaceProp = new InterfaceProperties(this);
        reInitPhaseInformation();
    }

    /**
     * Constructor for SystemThermo.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public SystemThermo(double T, double P, boolean checkForSolids) {
        this();
        if (T < 0.0) {
            throw new RuntimeException(new neqsim.util.exception.InvalidInputException(this, "SystemThermo", "T", "is negative"));
        }
        if (P < 0.0) {
            throw new RuntimeException(new neqsim.util.exception.InvalidInputException(this, "SystemThermo", "P", "is negative"));
        }
        this.solidPhaseCheck = checkForSolids;
    }

    @Override
    public void addCapeOpenProperty(String propertyName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addCharacterized(String[] charNames, double[] charFlowrate, double[] molarMass, double[] relativedensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(ComponentInterface inComponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(int index, double moles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(int index, double moles, int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String componentName, double moles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String componentName, double moles, double TC, double PC, double acs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String componentName, double moles, int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String componentName, double value, String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String componentName, double value, String name, int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface addFluid(SystemInterface addSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface addFluid(SystemInterface addSystem, int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addGasToLiquid(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addHydratePhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addHydratePhase2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addLiquidToGas(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addOilFractions(String[] charNames, double[] charFlowrate, double[] molarMass, double[] relativedensity, boolean lastIsPlusFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addOilFractions(String[] charNames, double[] charFlowrate, double[] molarMass, double[] relativedensity, boolean lastIsPlusFraction, boolean lumpComponents, int numberOfPseudoComponents) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addPhaseFractionToPhase(double fraction, String specification, String fromPhaseName, String toPhaseName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addPhaseFractionToPhase(double fraction, String specification, String specifiedStream, String fromPhaseName, String toPhaseName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addPlusFraction(String componentName, double numberOfMoles, double molarMass, double density) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addSalt(String componentName, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addSolidComplexPhase(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSolidPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addTBPfraction(String componentName, double numberOfMoles, double molarMass, double density) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addTBPfraction(String componentName, double numberOfMoles, double molarMass, double density, double criticalTemperature, double criticalPressure, double acentricFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addToComponentNames(String postfix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean allowPhaseShift() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void allowPhaseShift(boolean allowPhaseShift) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void autoSelectMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface autoSelectModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void calc_x_y() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void calc_x_y_nonorm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcHenrysConstant(String component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcInterfaceProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcKIJ(boolean ok) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void changeComponentName(String name, String newName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean checkStability() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void checkStability(boolean val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void chemicalReactionInit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void clearAll() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemThermo clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void createDatabase(boolean reset) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] createTable(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addTBPfraction2(String componentName, double numberOfMoles, double molarMass, double boilingPoint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateDensityFromBoilingPoint(double molarMass, double boilingPoint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addTBPfraction3(String componentName, double numberOfMoles, double density, double boilingPoint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateMolarMassFromDensityAndBoilingPoint(double density, double boilingPoint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addTBPfraction4(String componentName, double numberOfMoles, double molarMass, double density, double boilingPoint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void deleteFluidPhase(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void display(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean doMultiPhaseCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final boolean doSolidPhaseCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAntoineVaporPressure(double temp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getBeta(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[] getCapeOpenProperties10() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[] getCapeOpenProperties11() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[] getCASNumbers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public neqsim.thermo.characterization.Characterise getCharacterization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ChemicalReactionOperations getChemicalReactionOperations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[] getCompFormulaes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[] getCompIDs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[] getCompNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getComponentNameTag() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCorrectedVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCorrectedVolumeFraction(int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCp(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCv(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensity(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdPdVtn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdVdPtn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdVdTpn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getEmptySystemClone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEnthalpy(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropy(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExergy(double temperatureOfSurroundings) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExergy(double temperatureOfSurroundings, String exergyUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFlowRate(String flowunit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getFluidInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getFluidName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGamma() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final PhaseInterface getGasPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGibbsEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHeatOfVaporization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHelmholtzEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean getHydrateCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getIdealLiquidDensity(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterfacialTension(int phase1, int phase2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterfacialTension(int phase1, int phase2, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterfacialTension(String phase1, String phase2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInternalEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInternalEnergy(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public InterphasePropertiesInterface getInterphaseProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getJouleThomsonCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getJouleThomsonCoefficient(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getKappa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getKinematicViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getKinematicViscosity(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final PhaseInterface getLiquidPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLiquidVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhaseInterface getLowestGibbsEnergyPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMass(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getMaxNumberOfPhases() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MixingRuleTypeInterface getMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getMixingRuleName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getModelName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getMolarComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getWeightBasedComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolarMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolarMass(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getMolarRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolarVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolarVolume(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getMolecularWeights() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMoleFraction(int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMoleFractionsSum() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getNormalBoilingPointTemperatures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfOilFractionComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final int getNumberOfPhases() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int[] getOilFractionIDs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getOilFractionLiquidDensityAt25C() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getOilFractionMolecularMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getOilFractionNormalBoilingPoints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getPC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final PhaseInterface getPhase(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhaseInterface getPhase(PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhaseInterface getPhase(String phaseTypeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getPhaseFraction(String phaseTypeName, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final int getPhaseIndex(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getPhaseIndex(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getPhaseIndex(String phaseTypeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getPhaseNumberOfPhase(PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhaseInterface getPhaseOfType(String phaseTypeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final PhaseInterface[] getPhases() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getPressure(int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getPressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemProperties getProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getProperty(String prop) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getProperty(String prop, int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getProperty(String prop, String compName, int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSoundSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSoundSpeed(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public neqsim.standards.StandardInterface getStandard() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public neqsim.standards.StandardInterface getStandard(String standardName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public final double getSumBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isBetaValid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getTC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTemperature(int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getTemperature(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getThermalConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getThermalConductivity(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalNumberOfMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getViscosity(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolume(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumeFraction(int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public OilAssayCharacterisation getOilAssayCharacterisation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public neqsim.thermo.characterization.WaxCharacterise getWaxCharacterisation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public WaxModelInterface getWaxModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWtFraction(int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getZ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getZvolcorr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean hasPhaseType(PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean hasPlusFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasTBPFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(int type, int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void init_x_y() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initAnalytic(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initAnalytic(int type, int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void initBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initNumeric() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initNumeric(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initNumeric(int initType, int phasen) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initPhysicalProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initPhysicalProperties(PhysicalPropertyType ppt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initRefPhases() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void initTotalNumberOfMoles(double change) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final boolean isChemicalSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void isChemicalSystem(boolean temp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isForcePhaseTypes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isInitialized() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isImplementedCompositionDeriativesofFugacity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void isImplementedCompositionDeriativesofFugacity(boolean isImpl) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isImplementedPressureDeriativesofFugacity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isImplementedTemperatureDeriativesofFugacity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isMultiphaseWaxCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isNumericDerivatives() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isPhase(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void normalizeBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void orderByDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get effective density for phase ordering. Solid-like phases (SOLID, ASPHALTENE, WAX, HYDRATE) return a very high
     * density to ensure they sort to the end.
     *
     * @param phaseNum phase number
     * @return effective density for ordering purposes
     */
    private double getEffectiveDensityForOrdering(int phaseNum) {
        PhaseType pt = getPhase(phaseNum).getType();
        // Solid-like phases should always be ordered last (highest density)
        if (pt == PhaseType.SOLID || pt == PhaseType.ASPHALTENE || pt == PhaseType.WAX || pt == PhaseType.HYDRATE || pt == PhaseType.SOLIDCOMPLEX) {
            // Return very high density to ensure solid phases sort to end
            // Use actual density if positive, otherwise use 2000 kg/m3 as fallback
            double actualDensity = getPhase(phaseNum).getPhysicalProperties().calcDensity();
            return actualDensity > 0 ? actualDensity : 2000.0;
        }
        return getPhase(phaseNum).getPhysicalProperties().calcDensity();
    }

    @Override
    public SystemInterface phaseToSystem(int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface phaseToSystem(int phaseNumber1, int phaseNumber2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface phaseToSystem(PhaseInterface newPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface phaseToSystem(String phaseName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void readFluid(String fluidName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface readObject(int ID) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface readObjectFromFile(String filePath, String fluidName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void reInitPhaseInformation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void reInitPhaseType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void removeComponent(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void removePhase(int specPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void removePhaseKeepTotalComposition(int specPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void renameComponent(String oldName, String newName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void replacePhase(int repPhase, PhaseInterface newPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void reset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void reset_x_y() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void resetCharacterisation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void resetDatabase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // public String[] getResultArray1(){
    // ArrayList list = new ArrayList();
    // for(int i=0;i<resultTable[0].length;i++){
    // list.add(getResultTable()[0][i].toString());
    // }
    // String[] componentList = new String[list.size()];
    // for (int j=0; j<resultTable[0].length; j++){
    // componentList[j] = (String) list.get(j);
    // }
    // return componentList;
    // }
    @Override
    public void resetPhysicalProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void save(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void saveFluid(int ID) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void saveFluid(int ID, String text) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void saveObject(int ID, String text) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void saveObjectToFile(String filePath, String fluidName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void saveToDataBase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAllComponentsInPhase(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAttractiveTerm(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setBeta(double b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setBeta(int phaseNum, double b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setBmixType(int bmixType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentNames(String[] componentNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentNameTag(String nameTag) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentNameTagOnNormalComponents(String nameTag) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEmptyFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFluidInfo(String info) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFluidName(String fluidName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setForcePhaseTypes(boolean forcePhaseTypes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean setHeavyTBPfractionAsPlusFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHydrateCheck(boolean hydrateCheck) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setImplementedCompositionDeriativesofFugacity(boolean implementedCompositionDeriativesofFugacity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setImplementedPressureDeriativesofFugacity(boolean implementedPressureDeriativesofFugacity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setImplementedTemperatureDeriativesofFugacity(boolean implementedTemperatureDeriativesofFugacity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean setLastTBPasPlus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMaxNumberOfPhases(int maxNumberOfPhases) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(String typename, String GEmodel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMixingRuleGEmodel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface setModel(String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setModelName(String modelName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMolarComposition(double[] molefractions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMolarCompositionOfPlusFluid(double[] molefractions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMolarCompositionPlus(double[] molefractions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMolarFlowRates(double[] moles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentFlowRates(double[] componentFlowRates, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Wrapper function for addComponent to set fluid type and specify mole fractions.
     *
     * @param molefractions Component mole fraction of each component.
     * @param type Type of fluid. Supports "PlusFluid", "Plus" and default.
     */
    private void setMolarFractions(double[] molefractions, String type) {
        double sum = 0;
        for (double value : molefractions) {
            sum += value;
        }
        if (sum <= 0) {
            throw new IllegalArgumentException("Mole fractions must sum to a positive value.");
        }
        double totalFlow = getTotalNumberOfMoles();
        if (totalFlow < 1e-100) {
            throw new RuntimeException(new InvalidInputException(this, "setMolarComposition", "totalFlow", "must be larger than 0 (1e-100) when setting molar composition"));
        }
        setEmptyFluid();
        switch(type) {
            case "PlusFluid":
                // TODO: really skip last component of molefraction?
                for (int compNumb = 0; compNumb < molefractions.length - 1; compNumb++) {
                    addComponent(compNumb, totalFlow * molefractions[compNumb] / sum);
                }
                for (int j = 0; j < getCharacterization().getLumpingModel().getNumberOfLumpedComponents() - 1; j++) {
                    // addComponent(compNumb, totalFlow * molefractions[molefractions.length - 1]
                    // * getCharacterization().getLumpingModel().getFractionOfHeavyEnd(j) / sum);
                }
                break;
            case "Plus":
                // TODO: compNumb can be negative
                for (int compNumb = 0; compNumb < this.numberOfComponents - getCharacterization().getLumpingModel().getNumberOfLumpedComponents(); compNumb++) {
                    addComponent(compNumb, totalFlow * molefractions[compNumb] / sum);
                }
                int ii = 0;
                for (int compNumb = this.numberOfComponents - getCharacterization().getLumpingModel().getNumberOfLumpedComponents(); compNumb < this.numberOfComponents; compNumb++) {
                    addComponent(compNumb, totalFlow * getCharacterization().getLumpingModel().getFractionOfHeavyEnd(ii++) * molefractions[this.numberOfComponents - getCharacterization().getLumpingModel().getNumberOfLumpedComponents()] / sum);
                }
                break;
            default:
                // NB! It will allow setting composition for only the first items.
                // for (int compNumb = 0; compNumb <= molefractions.length - 1; compNumb++) {
                // NB! Can fail because len(molefractions) < this.numberOfComponents
                for (int compNumb = 0; compNumb <= this.numberOfComponents - 1; compNumb++) {
                    addComponent(compNumb, totalFlow * molefractions[compNumb] / sum);
                }
                break;
        }
        for (int i = 0; i < getNumberOfPhases(); i++) {
            init(0, i);
        }
    }

    @Override
    public void setMultiPhaseCheck(boolean multiPhaseCheck) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean doEnhancedMultiPhaseCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEnhancedMultiPhaseCheck(boolean enhancedMultiPhaseCheck) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMultiphaseWaxCheck(boolean multiphaseWaxCheck) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setWaxModelType(String modelName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfPhases(int number) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumericDerivatives(boolean numericDerivatives) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentCriticalParameters(int componentIndex, double tc, double pc, double acentricFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentCriticalParameters(String componentName, double tc, double pc, double acentricFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentVolumeCorrection(int componentIndex, double volumeCorrection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentVolumeCorrection(String componentName, double volumeCorrection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setBinaryInteractionParameter(int component1, int component2, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setBinaryInteractionParameter(String component1, String component2, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setPC(double PC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPhase(PhaseInterface phase, int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setPhaseIndex(int index, int phaseIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPhaseType(int phaseToChange, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPhaseType(int phaseToChange, String phaseName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAllPhaseType(PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void invertPhaseTypes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setPressure(double newPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setPressure(double newPressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSolidPhaseCheck(boolean solidPhaseCheck) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSolidPhaseCheck(String solidComponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setStandard(String standardName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setTC(double TC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTemperature(double newTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setTemperature(double newTemperature, int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTemperature(double newTemperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTotalFlowRate(double flowRate, String flowunit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTotalNumberOfMoles(double totalNumberOfMoles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setUseTVasIndependentVariables(boolean useTVasIndependentVariables) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void tuneModel(String model, double val, int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean useTVasIndependentVariables() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void useVolumeCorrection(boolean volcor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String write() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void write(String name, String filename, boolean newfile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getKvector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getzvector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toCompJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setForceSinglePhase(PhaseType phasetype) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setForceSinglePhase(String phasetype) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private int getComponentIndex(String componentName) {
        componentName = ComponentInterface.getComponentNameFromAlias(componentName);
        if (!getPhase(0).hasComponent(componentName)) {
            throw new RuntimeException("No component with name: " + componentName + " in system");
        }
        return getPhase(0).getComponent(componentName).getComponentNumber();
    }

    @Override
    public void setMolarCompositionOfNamedComponents(String nameDef, double[] molarComposition) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMixingRuleParametersForComponent(String compName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
