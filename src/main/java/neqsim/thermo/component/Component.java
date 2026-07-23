/*
 * Component.java
 *
 * Created on 8. april 2000, 23:28
 */
package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.atomelement.Element;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.util.database.NeqSimDataBase;
import neqsim.util.unit.PressureUnit;
import neqsim.util.unit.TemperatureUnit;

/**
 * Abstract Component class.
 *
 * @author Even Solbraa
 */
public abstract class Component implements ComponentInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Component.class);

    /**
     * Conversion factor from mmHg to bar.
     */
    private static final double MMHG_TO_BAR = 1.0 / 750.061683;

    double[] surfTensInfluenceParam = { 0.28367, -0.05164, -0.81594, 1.06810, -1.1147 };

    /**
     * Index number of Component in database.
     */
    protected int index;

    /**
     * Index number of Component in Phase object component array.
     */
    protected int componentNumber;

    /**
     * Name of component.
     */
    protected String componentName = "default";

    // TODO: what does "HC", "inert" and "Component" mean?
    /**
     * Type of component. Can be "normal", "TBP", "plus", "ion", but what does "HC", "inert" and "Component?" do?
     */
    private String componentType = "Component";

    /**
     * Mole fraction of Component in System.
     */
    protected double z;

    /**
     * Mole fraction of Component in Phase.
     */
    protected double x = 0;

    /**
     * Number of moles of Component in System. Ideally <code>numberOfMoles = totalNumberOfMoles * z</code>.
     */
    protected double numberOfMoles = 0.0;

    /**
     * Number of moles of Component in Phase. Ideally <code>totalNumberOfMoles * x * beta</code>.
     */
    protected double numberOfMolesInPhase = 0.0;

    protected double K;

    protected int attractiveTermNumber = 0;

    protected int numberOfAssociationSites = 0;

    protected double associationVolume = 0.0;

    protected double associationEnergy = 0.0;

    protected double aCPA = 0.0;

    protected double bCPA = 0.0;

    protected double mCPA = 0.0;

    protected double srkacentricFactor = 0.0;

    // TODO: what are the available options here? Can also see solute
    protected String referenceStateType = "solvent";

    protected String associationScheme = "0";

    protected String antoineLiqVapPresType = null;

    private String formulae = "";

    private String CASnumber = "";

    protected Element elements = null;

    protected boolean isTBPfraction = false;

    protected boolean isPlusFraction = false;

    protected boolean isNormalComponent = true;

    protected boolean isIon = false;

    private boolean isHydrateFormer = false;

    private boolean waxFormer = false;

    protected double qPure = 0;

    protected double voli = 1.0;

    protected int calcActivity = 1;

    /**
     * Check for solid phase and do solid phase calculations.
     */
    protected boolean solidCheck = false;

    protected double dqPuredT = 0;

    protected double dqPuredTdT = 0;

    private double racketZCPA = 0;

    private double criticalCompressibilityFactor = 0.0;

    private double volumeCorrectionConst = 0.0;

    private Double volumeCorrection = null;

    private double volumeCorrectionT = 0.0;

    private double volumeCorrectionT_CPA = 0.0;

    protected double criticalPressure;

    protected double criticalTemperature;

    protected double molarMass;

    protected double acentricFactor;

    protected double normalLiquidDensity = 0;

    protected double fugacityCoefficient;

    protected double debyeDipoleMoment = 0;

    protected double viscosityCorrectionFactor = 0;

    protected double criticalVolume = 0;

    private double costaldCharacteristicVolume = 0.0;

    protected double racketZ = 0;

    protected double gibbsEnergyOfFormation = 0;

    protected double criticalViscosity = 0.0;

    protected double referencePotential = 0;

    protected double viscosityFrictionK = 1.0;

    protected int liquidViscosityModel = 0;

    protected int ionicCharge = 0;

    private double referenceEnthalpy = 0.0;

    protected double parachorParameter = 0.0;

    protected double normalBoilingPoint = 0;

    protected double sphericalCoreRadius = 0.384;

    protected double standardDensity = 0;

    protected double AntoineASolid = 0.0;

    protected double AntoineBSolid = 0.0;

    protected double AntoineCSolid = 0.0;

    protected double[] liquidViscosityParameter = new double[4];

    protected double[] liquidConductivityParameter = new double[3];

    protected double[] henryCoefParameter = new double[4];

    protected double[] dielectricParameter = new double[5];

    protected double[] schwartzentruberParams = new double[3];

    protected double[] matiascopemanParams = new double[3];

    protected double[] matiascopemanParamsPR = new double[3];

    protected double[] TwuCoonParams = new double[3];

    protected double[] matiascopemanSolidParams = new double[3];

    protected double[] matiascopemanParamsUMRPRU = new double[5];

    protected double[] matiascopemanParamsUMRCPA = new double[5];

    /**
     * Dedicated UMR-CPA energy parameter a0 [bar*L^2/mol^2] (Tasios et al. 2025).
     */
    protected double umrCpaA0 = 0.0;

    /**
     * Dedicated UMR-CPA co-volume b [L/mol] (Tasios et al. 2025).
     */
    protected double umrCpaB = 0.0;

    /**
     * Dedicated UMR-CPA association energy [bar*L/mol] (Tasios et al. 2025).
     */
    protected double umrCpaAssociationEnergy = 0.0;

    /**
     * Dedicated UMR-CPA association volume (dimensionless beta) (Tasios et al. 2025).
     */
    protected double umrCpaAssociationVolume = 0.0;

    /**
     * Flag (1 = use dedicated UMR-CPA associating parameters) (Tasios et al. 2025).
     */
    protected int umrCpaAssociating = 0;

    /**
     * Dedicated UMR-CPA Rackett Z used by the PR-based Peneloux volume translation (Tasios et al. 2025). Kept separate
     * from the SRK-CPA {@code racketZCPA} because the Peneloux shift constants differ between the PR and SRK
     * volume-translation relations.
     */
    protected double umrCpaRacketZ = 0.0;

    /**
     * Dedicated UMR-CPA temperature-dependent volume-correction term [1/K] used together with {@code umrCpaRacketZ}
     * (Tasios et al. 2025).
     */
    protected double umrCpaVolumeCorrectionT = 0.0;

    protected double lennardJonesMolecularDiameter = 0;

    protected double lennardJonesEnergyParameter = 0;

    protected double stokesCationicDiameter = 0;

    protected double paulingAnionicDiameter = 0;

    private int orginalNumberOfAssociationSites = 0;

    /* Derivative of fugacity wrt temperature */
    protected double dfugdt = 0.1;

    /* Derivative of fugacity wrt pressure */
    protected double dfugdp = 0.1;

    /* Derivative of fugacity wrt mole fraction (of each ) */
    protected double[] dfugdn = new double[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];

    /* Derivative of fugacity wrt temperature */
    public double[] dfugdx = new double[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];

    // Parameters for Antoine equation
    double AntoineA = 0;

    double AntoineB = 0;

    double AntoineC = 0;

    double AntoineD = 0;

    double AntoineE = 0;

    private double CpA = 100.0;

    private double CpB = 0;

    private double CpC = 0;

    private double CpD = 0;

    private double CpE = 0;

    private double[] CpSolid = new double[5];

    private double[] CpLiquid = new double[5];

    private double heatOfFusion = 0.0;

    double triplePointDensity = 10.0;

    double triplePointPressure = 0.0;

    private double triplePointTemperature = 1000.0;

    double meltingPointTemperature = 110.0;

    private double idealGasEnthalpyOfFormation = 0.0;

    double idealGasGibbsEnergyOfFormation = 0.0;

    double idealGasAbsoluteEntropy = 0.0;

    double Hsub = 0.0;

    double[] solidDensityCoefs = new double[5];

    double[] liquidDensityCoefs = new double[5];

    double[] heatOfVaporizationCoefs = new double[5];

    protected double mSAFTi = 0;

    protected double sigmaSAFTi = 0;

    protected double epsikSAFT = 0;

    protected double lambdaRSAFTVRMie = 12.0;

    protected double lambdaASAFTVRMie = 6.0;

    protected double mSAFTVRMie = 0;

    protected double sigmaSAFTVRMie = 0;

    protected double epsikSAFTVRMie = 0;

    private double associationVolumeSAFT;

    private double associationEnergySAFT = 0;

    private double associationEnergySAFTVRMie = 0;

    /**
     * SAFT-VR Mie bond volume K_HB in m^3 (Lafitte 2013 Eq. 39). For water: 101.69 Angstrom^3 = 1.0169e-28 m^3. If zero,
     * falls back to kappa * sigma^3 (PC-SAFT convention).
     */
    private double associationVolumeSAFTVRMie = 0;

    /**
     * Constructor for Component.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public Component(int number, double TC, double PC, double M, double a, double moles) {
        criticalPressure = PC;
        criticalTemperature = TC;
        molarMass = M;
        acentricFactor = a;
        numberOfMoles = moles;
    }

    /**
     * Constructor for Component.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public Component(String name, double moles, double molesInPhase, int compIndex) {
        createComponent(name, moles, molesInPhase, compIndex);
    }

    @Override
    public void createComponent(String name, double moles, double molesInPhase, int compIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void insertComponentIntoDatabase(String databaseName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Component clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addMolesChemReac(double dn, double totdn) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setProperties(ComponentInterface component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double temperature, double pressure, double totalNumberOfMoles, double beta, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Element getElements() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void Finit(PhaseInterface phase, double temp, double pres, double totMoles, double beta, int numberOfComponents, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getx() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getz() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setz(double z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getReferencePotential() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setReferencePotential(double ref) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getHeatOfFusion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHeatOfVapourization(double temp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getTriplePointDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getTriplePointPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getTriplePointTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getMeltingPointTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getIdealGasEnthalpyOfFormation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getIdealGasGibbsEnergyOfFormation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getIdealGasAbsoluteEntropy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getTC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getTC(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setTC(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setTC(double val, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setPC(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setPC(double val, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final String getComponentName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final String getReferenceStateType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getPC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getPC(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGibbsEnergyOfFormation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDielectricConstant(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDielectricConstantdT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDielectricConstantdTdT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDebyeDipoleMoment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDebyeDipoleMoment(double debyeDipoleMoment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getIonicCharge() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setViscosityAssociationFactor(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getRacketZ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumeCorrectionConst() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getNormalLiquidDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getNormalLiquidDensity(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getViscosityCorrectionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getViscosityFrictionK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setViscosityFrictionK(double viscosityFrictionK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCriticalVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final int getLiquidViscosityModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getParachorParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setParachorParameter(double parachorParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setLiquidViscosityModel(int modelNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setLiquidViscosityParameter(double number, int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getLiquidViscosityParameter(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLiquidConductivityParameter(double number, int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLiquidConductivityParameter(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLennardJonesMolecularDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLennardJonesEnergyParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHsub() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCCsolidVaporPressure(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCCsolidVaporPressuredT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPureComponentSolidDensity(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPureComponentLiquidDensity(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPureComponentHeatOfVaporization(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setx(double newx) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setNumberOfmoles(double newmoles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setNumberOfMolesInPhase(double totmoles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getNumberOfmoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getMolarMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolarMass(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getNumberOfMolesInPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getRate(String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setK(double newK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getFugacityCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoef(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double logfugcoefdT(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double logfugcoefdP(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] logfugcoefdN(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double logfugcoefdNi(PhaseInterface phase, int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdfugdt() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdfugdp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdfugdt(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdfugdp(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdfugdn(int i, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdfugdx(int i, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAcentricFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double reducedTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double reducedPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdfugdx(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdfugdn(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getComponentNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getGibbsEnergy(double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getChemicalPotentialIdealReference(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getChemicalPotential(double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getChemicalPotential(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public final double getFugacitydN(int i, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getChemicalPotentialdNTV(int i, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getChemicalPotentialdN(int i, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getChemicalPotentialdP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public final double getChemicalPotentialdP(int i, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getChemicalPotentialdT(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getChemicalPotentialdV(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentNumber(int numb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAntoineVaporPressure(double temp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAntoineVaporPressuredT(double temp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAntoineVaporTemperature(double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getHresTP(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getGresTP(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getSresTP(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getCp0(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getCv0(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // integralet av Cp0 mhp T
    @Override
    public final double getHID(double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getEnthalpy(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getIdEntropy(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropy(double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAcentricFactor(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setRacketZ(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAttractiveTerm(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AttractiveTermInterface getAttractiveTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double[] getSchwartzentruberParams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setSchwartzentruberParams(int i, double param) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double[] getTwuCoonParams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final void setTwuCoonParams(int i, double param) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoefDiffPresNumeric(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoefDiffTempNumeric(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public final double getIonicDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getStokesCationicDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setStokesCationicDiameter(double stokesCationicDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getPaulingAnionicDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPaulingAnionicDiameter(double paulingAnionicDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final int getAttractiveTermNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVoli() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVoli(double molarVol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public final double getMatiascopemanParams(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double[] getMatiascopemanParams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public final double[] getMatiascopemanParamsPR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMatiascopemanParamsPR(int index, double matiascopemanParams) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMatiascopemanParams(int index, double matiascopemanParams) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMatiascopemanParams(double[] matiascopemanParams) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFugacityCoefficient(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final int getNumberOfAssociationSites() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfAssociationSites(int numberOfAssociationSites) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void seta(double a) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setb(double b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getAssociationVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAssociationVolume(double associationVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getAssociationEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAssociationEnergy(double associationEnergy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getNormalBoilingPoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getNormalBoilingPoint(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNormalBoilingPoint(double normalBoilingPoint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStandardDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStandardDensity(double standardDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAntoineASolid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAntoineASolid(double AntoineASolid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAntoineBSolid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAntoineBSolid(double AntoineBSolid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAntoineCSolid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAntoineCSolid(double AntoineCSolid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getSolidVaporPressure(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getSolidVaporPressuredT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final double getSphericalCoreRadius() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentName(java.lang.String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLennardJonesEnergyParameter(double lennardJonesEnergyParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLennardJonesMolecularDiameter(double lennardJonesMolecularDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSphericalCoreRadius(double sphericalCoreRadius) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean calcActivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isIsTBPfraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isHydrocarbon() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setIsTBPfraction(boolean isTBPfraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected void setIsAllTypesFalse() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isIsPlusFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setIsPlusFraction(boolean isPlusFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isIsNormalComponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isInert() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setIsNormalComponent(boolean isNormalComponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isIsIon() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setIsIon(boolean isIon) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNormalLiquidDensity(double normalLiquidDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMolarMass(double molarMass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMolarMass(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public final boolean doSolidCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSolidCheck(boolean checkForSolids) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public java.lang.String getAssociationScheme() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAssociationScheme(java.lang.String associationScheme) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public java.lang.String getComponentType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHenryCoef(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHenryCoefdT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getHenryCoefParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHenryCoefParameter(double[] henryCoefParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getMatiascopemanSolidParams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMatiascopemanSolidParams(double[] matiascopemanSolidParams) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPureComponentCpSolid(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // A^2/(1-Tr)+B-2*A*C*(1-Tr)-A*D*(1-Tr)^2-C^2*(1-Tr)^3/3-C*D*(1-Tr)^4/2-D^2*(1-Tr)^5/5
    @Override
    public double getPureComponentCpLiquid(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCriticalVolume(double criticalVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCostaldCharacteristicVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCostaldCharacteristicVolume(double costaldCharacteristicVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCriticalViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCriticalViscosity(double criticalViscosity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // return mol/litre
    @Override
    public double getMolarity(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // return mol/kg
    @Override
    public double getMolality(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isHydrateFormer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setIsHydrateFormer(boolean isHydrateFormer) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getmSAFTi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setmSAFTi(double mSAFTi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSigmaSAFTi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSigmaSAFTi(double sigmaSAFTi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEpsikSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEpsikSAFT(double epsikSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLambdaRSAFTVRMie() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLambdaRSAFTVRMie(double lambdaRSAFTVRMie) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLambdaASAFTVRMie() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLambdaASAFTVRMie(double lambdaASAFTVRMie) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getmSAFTVRMie() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setmSAFTVRMie(double mSAFTVRMie) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSigmaSAFTVRMie() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSigmaSAFTVRMie(double sigmaSAFTVRMie) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEpsikSAFTVRMie() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEpsikSAFTVRMie(double epsikSAFTVRMie) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAssociationVolumeSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAssociationVolumeSAFT(double associationVolumeSAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAssociationEnergySAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAssociationEnergySAFT(double associationEnergySAFT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAssociationEnergySAFTVRMie() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAssociationEnergySAFTVRMie(double associationEnergySAFTVRMie) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAssociationVolumeSAFTVRMie() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAssociationVolumeSAFTVRMie(double associationVolumeSAFTVRMie) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCriticalCompressibilityFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCriticalCompressibilityFactor(double criticalCompressibilityFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSurfaceTenisionInfluenceParameter(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSurfTensInfluenceParam(int factNum, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSurfTensInfluenceParam(int factNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isWaxFormer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setWaxFormer(boolean waxFormer) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHeatOfFusion(double heatOfFusion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTriplePointTemperature(double triplePointTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setComponentType(String componentType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIsHydrateFormer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReferenceEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceEnthalpy(double referenceEnthalpy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCpA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCpA(double CpA) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCpB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCpB(double CpB) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCpC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCpC(double CpC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCpD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCpD(double CpD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getFormulae() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFormulae(String formulae) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getCASnumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCASnumber(String CASnumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getOrginalNumberOfAssociationSites() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdrhodN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCpE() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCpE(double CpE) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getRacketZCPA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setRacketZCPA(double racketZCPA) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumeCorrectionT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumeCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected boolean hasVolumeCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVolumeCorrectionConst(double getVolumeCorrectionConst) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVolumeCorrection(double volumeCorrection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVolumeCorrectionT(double volumeCorrectionT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumeCorrectionT_CPA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVolumeCorrectionT_CPA(double volumeCorrectionT_CPA) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setIdealGasEnthalpyOfFormation(double idealGasEnthalpyOfFormation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFlowRate(String flowunit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalFlowRate(String flowunit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public final double[] getMatiascopemanParamsUMRPRU() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public final double[] getMatiascopemanParamsUMRCPA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
