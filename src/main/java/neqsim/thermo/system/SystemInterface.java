package neqsim.thermo.system;

import neqsim.chemicalreactions.ChemicalReactionOperations;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.physicalproperties.interfaceproperties.InterphasePropertiesInterface;
import neqsim.physicalproperties.system.PhysicalPropertyModel;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.characterization.OilAssayCharacterisation;
import neqsim.thermo.characterization.PseudoComponentCombiner;
import neqsim.thermo.characterization.WaxModelInterface;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.mixingrule.EosMixingRuleType;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SystemInterface interface.
 *
 * @author asmund
 * @version $Id: $Id
 */
public interface SystemInterface extends Cloneable, java.io.Serializable {

    public static SystemInterface addFluids(SystemInterface addFluid1, SystemInterface addFluid2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface combineReservoirFluids(int numberOfPseudoComponents, SystemInterface... fluids) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface characterizeToReference(SystemInterface source, SystemInterface reference) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * addCapeOpenProperty.
     *
     * @param propertyName a {@link java.lang.String} object
     */
    public void addCapeOpenProperty(String propertyName);

    /**
     * addCharacterized.
     *
     * @param charNames an array of {@link java.lang.String} objects
     * @param charFlowrate an array of type double
     * @param molarMass an array of type double
     * @param relativedensity an array of type double
     */
    public void addCharacterized(String[] charNames, double[] charFlowrate, double[] molarMass, double[] relativedensity);

    /**
     * add a component to a fluid. If component already exists, the moles will be added to the existing component.
     *
     * @param inComponent Component object to add.
     */
    public void addComponent(ComponentInterface inComponent);

    /**
     * addComponent.
     *
     * @param index Component number to add
     * @param moles number of moles (per second) of the component to be added to the fluid
     */
    public void addComponent(int index, double moles);

    /**
     * addComponent.
     *
     * @param index Component number to add
     * @param moles number of moles (per second) of the component to be added to the fluid
     * @param phaseNumber Number of the phase to add the component to
     */
    public void addComponent(int index, double moles, int phaseNumber);

    public default void addComponent(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * add a component to a fluid. If component already exists, the moles will be added to the existing component.
     *
     * @param name Name of the component to add. See NeqSim database for component in the database.
     * @param moles number of moles (per second) of the component to be added to the fluid
     */
    public void addComponent(String name, double moles);

    /**
     * addComponent.
     *
     * @param name Name of the component to add. See NeqSim database for component in the database.
     * @param moles number of moles (per second) of the component to be added to the fluid
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param acs a double
     */
    public void addComponent(String name, double moles, double TC, double PC, double acs);

    /**
     * add a component to a fluid. If component already exists, the moles will be added to the existing component.
     *
     * @param name Name of the component to add. See NeqSim database for component in the database.
     * @param moles number of moles (per second) of the component to be added to the fluid
     * @param phaseNumber Number of the phase to add the component to
     */
    public void addComponent(String name, double moles, int phaseNumber);

    /**
     * add a component to a fluid. If component already exists, the amount will be added to the existing component.
     *
     * @param name Name of the component to add. See NeqSim database for component in the database.
     * @param value The amount.
     * @param unitName the unit of rate (sported units are kg/sec, mol/sec, Nlitre/min, kg/hr, Sm^3/hr, Sm^3/day,
     * MSm^3/day ..
     */
    public void addComponent(String name, double value, String unitName);

    /**
     * add a component to a fluid. I component already exists, it will be added to the component
     *
     * @param name Name of the component to add. See NeqSim database for component in the database.
     * @param value rate of the component to add to the fluid
     * @param unitName the unit of the flow rate (eg. mol/sec, kg/sec, etc.)
     * @param phaseNumber Number of the phase to add the component to
     */
    public void addComponent(String name, double value, String unitName, int phaseNumber);

    public default void addComponents(String[] names) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void addComponents(String[] names, double[] moles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * addFluid.
     *
     * @param addSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @return SystemInterface
     */
    public SystemInterface addFluid(SystemInterface addSystem);

    /**
     * addFluid.
     *
     * @param addSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @param phaseNum phase number of phase to add fluid to
     * @return SystemInterface
     */
    public SystemInterface addFluid(SystemInterface addSystem, int phaseNum);

    /**
     * addGasToLiquid.
     *
     * @param fraction a double
     */
    public void addGasToLiquid(double fraction);

    /**
     * addLiquidToGas.
     *
     * @param fraction a double
     */
    public void addLiquidToGas(double fraction);

    /**
     * addCharacterized.
     *
     * @param charNames an array of {@link java.lang.String} objects
     * @param charFlowrate an array of type double
     * @param molarMass an array of type double
     * @param relativedensity an array of type double
     * @param lastIsPlusFraction True if last fraction is a Plus fraction
     */
    public void addOilFractions(String[] charNames, double[] charFlowrate, double[] molarMass, double[] relativedensity, boolean lastIsPlusFraction);

    /**
     * addCharacterized.
     *
     * @param charNames an array of {@link java.lang.String} objects
     * @param charFlowrate an array of type double
     * @param molarMass an array of type double
     * @param relativedensity an array of type double
     * @param lastIsPlusFraction True if last fraction is a Plus fraction
     * @param lumpComponents True if component should be lumped
     * @param numberOfPseudoComponents number of pseudo components
     */
    public void addOilFractions(String[] charNames, double[] charFlowrate, double[] molarMass, double[] relativedensity, boolean lastIsPlusFraction, boolean lumpComponents, int numberOfPseudoComponents);

    /**
     * Add phase to SystemInterface object.
     */
    public void addPhase();

    /**
     * addPhaseFractionToPhase.
     *
     * @param fraction a double
     * @param specification a {@link java.lang.String} object
     * @param fromPhaseName a {@link java.lang.String} object
     * @param toPhaseName a {@link java.lang.String} object
     */
    public void addPhaseFractionToPhase(double fraction, String specification, String fromPhaseName, String toPhaseName);

    /**
     * addPhaseFractionToPhase.
     *
     * @param fraction a double
     * @param specification a {@link java.lang.String} object
     * @param specifiedStream a {@link java.lang.String} object
     * @param fromPhaseName a {@link java.lang.String} object
     * @param toPhaseName a {@link java.lang.String} object
     */
    public void addPhaseFractionToPhase(double fraction, String specification, String specifiedStream, String fromPhaseName, String toPhaseName);

    /**
     * addPlusFraction.
     *
     * @param componentName a {@link java.lang.String} object
     * @param numberOfMoles a double
     * @param molarMass a double
     * @param density a double
     */
    public void addPlusFraction(String componentName, double numberOfMoles, double molarMass, double density);

    /**
     * addSalt.
     *
     * @param componentName a {@link java.lang.String} object
     * @param value a double
     */
    public void addSalt(String componentName, double value);

    /**
     * addSolidComplexPhase.
     *
     * @param type a {@link java.lang.String} object
     */
    public void addSolidComplexPhase(String type);

    /**
     * Add a true boiling point (TBP) fraction.
     *
     * <p>
     * The density parameter is the <b>specific gravity</b> (relative density) of the fraction, which numerically equals
     * the density in g/cm3. Typical values for petroleum fractions range from 0.65 (light naphtha) to about 1.1 (heavy
     * residues). If a value greater than 1.5 is supplied (e.g. 738.0), it is assumed to be density in kg/m3 and is
     * automatically converted by dividing by 1000.
     * </p>
     *
     * @param componentName selected name of the component to be added
     * @param numberOfMoles number of moles to be added
     * @param molarMass molar mass of the component in kg/mol
     * @param density specific gravity (relative density) of the component, i.e. density in g/cm3. Typical range: 0.65 to
     * 1.1. Values above 1.5 are auto-converted from kg/m3.
     */
    public void addTBPfraction(String componentName, double numberOfMoles, double molarMass, double density);

    /**
     * Add a true boiling point (TBP) fraction with user-specified critical properties.
     *
     * <p>
     * The density parameter is the <b>specific gravity</b> (relative density) of the fraction, i.e. density in g/cm3.
     * Values above 1.5 are auto-converted from kg/m3.
     * </p>
     *
     * @param componentName name of the TBP fraction (e.g. "C7", "C10")
     * @param numberOfMoles number of moles to be added
     * @param molarMass molar mass in kg/mol
     * @param density specific gravity (relative density), i.e. density in g/cm3. Typical range: 0.65 to 1.1. Values above
     * 1.5 are auto-converted from kg/m3.
     * @param criticalTemperature critical temperature in K
     * @param criticalPressure critical pressure in Pa
     * @param acentricFactor acentric factor (dimensionless)
     */
    public void addTBPfraction(String componentName, double numberOfMoles, double molarMass, double density, double criticalTemperature, double criticalPressure, double acentricFactor);

    /**
     * addTBPfraction2.
     *
     * @param componentName a {@link java.lang.String} object
     * @param numberOfMoles a double
     * @param molarMass a double
     * @param boilingPoint a double
     */
    public void addTBPfraction2(String componentName, double numberOfMoles, double molarMass, double boilingPoint);

    /**
     * Calculate density from boiling point and molar mass using TBP correlation.
     *
     * @param molarMass molar mass in kg/mol
     * @param boilingPoint boiling point in K
     * @return density in g/cm3
     */
    public double calculateDensityFromBoilingPoint(double molarMass, double boilingPoint);

    /**
     * Add to component names.
     *
     * @param name Component name to add
     */
    public void addToComponentNames(String name);

    /**
     * Getter for property allowPhaseShift.
     *
     * @return a boolean
     */
    public boolean allowPhaseShift();

    /**
     * Setter for property allowPhaseShift.
     *
     * @param allowPhaseShift a boolean
     */
    public void allowPhaseShift(boolean allowPhaseShift);

    /**
     * autoSelectMixingRule.
     */
    public void autoSelectMixingRule();

    /**
     * autoSelectModel.
     *
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface autoSelectModel();

    /**
     * calc_x_y.
     */
    public void calc_x_y();

    /**
     * calc_x_y_nonorm.
     */
    public void calc_x_y_nonorm();

    /**
     * calcHenrysConstant.
     *
     * @param component a {@link java.lang.String} object
     * @return a double
     */
    public double calcHenrysConstant(String component);

    /**
     * calcInterfaceProperties.
     */
    public void calcInterfaceProperties();

    /**
     * calcKIJ.
     *
     * @param ok a boolean
     */
    public void calcKIJ(boolean ok);

    public default String[][] calcResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * changeComponentName.
     *
     * @param name a {@link java.lang.String} object
     * @param newName a {@link java.lang.String} object
     */
    public void changeComponentName(String name, String newName);

    /**
     * checkStability.
     *
     * @return a boolean
     */
    public boolean checkStability();

    /**
     * checkStability.
     *
     * @param val a boolean
     */
    public void checkStability(boolean val);

    /**
     * chemicalReactionInit.
     */
    public void chemicalReactionInit();

    /**
     * clearAll.
     */
    public void clearAll();

    /**
     * clone.
     *
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface clone();

    /**
     * method to read pure component and interaction parameters from the NeqSim database and create temporary tables with
     * parameters for active fluid.
     *
     * <p>
     * NB! Resets the mixing rule of each phase.
     * </p>
     *
     * @param reset If reset is set to true, new temporary tables with parameters for the added components will be
     * created. When parameters are needed (eg. when adding components or when setting a mixing rule) it will try to find
     * them in the temporary tables first eg. COMPTEMP (for pure component parameters) and INTERTEMP (for interaction
     * parameters). If reset is set to false it will not create new temporary tables. If a fluid is created with the same
     * components many times, performance improvements will be obtained, if temporary tables are created the first time
     * (reset=true), and then the same tables is used when creating new fluids with the same temporary tables
     * (reset=false)
     */
    public void createDatabase(boolean reset);

    /**
     * createTable.
     *
     * @param name a {@link java.lang.String} object
     * @return an array of {@link java.lang.String} objects
     */
    public String[][] createTable(String name);

    /**
     * deleteFluidPhase.
     *
     * @param phaseNum a int
     */
    public void deleteFluidPhase(int phaseNum);

    @ExcludeFromJacocoGeneratedReport
    public default void display() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * display.
     *
     * @param name a {@link java.lang.String} object
     */
    public void display(String name);

    /**
     * Getter for property <code>multiPhaseCheck</code>.
     *
     * @return a boolean
     */
    public boolean doMultiPhaseCheck();

    /**
     * Check if enhanced stability analysis is enabled. When enabled, the flash calculation uses Wilson K-value initial
     * guesses and tests both vapor-like and liquid-like trial phases for more robust detection of multiple liquid phases
     * (e.g., liquid-liquid-vapor equilibria in sour gas or CO2 systems).
     *
     * @return true if enhanced stability analysis is enabled
     */
    public boolean doEnhancedMultiPhaseCheck();

    /**
     * doSolidPhaseCheck.
     *
     * @return a boolean
     */
    public boolean doSolidPhaseCheck();

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o);

    /**
     * Getter for property <code>beta</code>.
     *
     * <p>
     * Gets value for heaviest phase.
     *
     * @return Beta value
     */
    public double getBeta();

    /**
     * Getter for property <code>beta</code> for a specific phase.
     *
     * @param phaseNum Number of phase to get beta for.
     * @return Beta value for
     */
    public double getBeta(int phaseNum);

    /**
     * getCapeOpenProperties10.
     *
     * @return an array of {@link java.lang.String} objects
     */
    public String[] getCapeOpenProperties10();

    /**
     * getCapeOpenProperties11.
     *
     * @return an array of {@link java.lang.String} objects
     */
    public String[] getCapeOpenProperties11();

    /**
     * getCASNumbers.
     *
     * @return an array of {@link java.lang.String} objects
     */
    public String[] getCASNumbers();

    /**
     * Getter for property characterization.
     *
     * @return a {@link neqsim.thermo.characterization.Characterise} object
     */
    public neqsim.thermo.characterization.Characterise getCharacterization();

    /**
     * getChemicalReactionOperations.
     *
     * @return a {@link neqsim.chemicalreactions.ChemicalReactionOperations} object
     */
    public ChemicalReactionOperations getChemicalReactionOperations();

    /**
     * getCompFormulaes.
     *
     * @return an array of {@link java.lang.String} objects
     */
    public String[] getCompFormulaes();

    /**
     * getCompIDs.
     *
     * @return an array of {@link java.lang.String} objects
     */
    public String[] getCompIDs();

    /**
     * Get normalized names of all components in System.
     *
     * @return Array of names of components in System.
     */
    public String[] getCompNames();

    public default ComponentInterface getComponent(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default ComponentInterface getComponent(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default String[] getComponentNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * getComponentNameTag.
     *
     * @return a {@link java.lang.String} object
     */
    public String getComponentNameTag();

    /**
     * method to return fluid volume with Peneloux volume correction.
     *
     * @return volume in unit m3
     */
    public double getCorrectedVolume();

    /**
     * method to return the volume fraction of a phase note: with Peneloux volume correction.
     *
     * @param phaseNumber number of the phase to get volume fraction for
     * @return volume fraction
     */
    public double getCorrectedVolumeFraction(int phaseNumber);

    /**
     * method to return specific heat capacity (Cp).
     *
     * @return Cp in unit J/K
     */
    public double getCp();

    /**
     * method to return specific heat capacity (Cp) in a specified unit.
     *
     * @param unit Supported units are J/K, J/molK, J/kgK and kJ/kgK
     * @return Cp in specified unit
     */
    public double getCp(String unit);

    /**
     * method to return specific heat capacity (Cv).
     *
     * @return Cv in unit J/K
     */
    public double getCv();

    /**
     * method to return specific heat capacity (Cp) in a specified unit.
     *
     * @param unit Supported units are J/K, J/molK, J/kgK and kJ/kgK
     * @return Cp in specified unit
     */
    public double getCv(String unit);

    /**
     * Get density of a fluid note: without Peneloux volume correction.
     *
     * @return density with unit kg/m3
     */
    public double getDensity();

    /**
     * Get density of a fluid note: with Peneloux volume correction.
     *
     * @param unit Supported units are kg/m3, mol/m3
     * @return density in specified unit
     */
    public double getDensity(String unit);

    public default double getDensityAtReferenceConditions(double refTemperature, String tempUnit, double refPressure, String pressUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * getdVdPtn.
     *
     * @return a double
     */
    public double getdVdPtn();

    /**
     * getdVdTpn.
     *
     * @return a double
     */
    public double getdVdTpn();

    /**
     * getEmptySystemClone.
     *
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface getEmptySystemClone();

    /**
     * Get the total enthalpy of a fluid.
     *
     * @return molar mass in unit J (Joule)
     */
    public double getEnthalpy();

    /**
     * method to return total enthalpy in a specified unit.
     *
     * @param unit Supported units are 'J', 'J/mol', 'kJ/kmol', 'J/kg' and 'kJ/kg'
     * @return enthalpy in specified unit
     */
    public double getEnthalpy(String unit);

    /**
     * method to return total entropy of the fluid.
     *
     * @return entropy in unit J/K (Joule/Kelvin)
     */
    public double getEntropy();

    /**
     * method to return total entropy of the fluid.
     *
     * @param unit unit supported units are J/K, J/molK, J/kgK and kJ/kgK
     * @return entropy in specified unit
     */
    public double getEntropy(String unit);

    /**
     * method to return exergy defined as (h1-T0*s1) in a unit Joule.
     *
     * @param temperatureOfSurroundings in Kelvin
     * @return a double
     */
    public double getExergy(double temperatureOfSurroundings);

    /**
     * method to return exergy in a specified unit.
     *
     * @param temperatureOfSurroundings in Kelvin
     * @param exergyUnit a {@link java.lang.String} object
     * @return exergy in specified unit
     */
    public double getExergy(double temperatureOfSurroundings, String exergyUnit);

    /**
     * method to return flow rate of fluid.
     *
     * @param flowunit Supported units are kg/sec, kg/min, kg/hr, kg/day, m3/sec, m3/min, m3/hr, idSm3/hr, Sm3/sec,
     * Sm3/hr, Sm3/day, MSm3/day, MSm3/hr, mole/sec, mol/sec, mole/min, mol/min, mole/hr, mol/hr, kmole/sec, kmol/sec,
     * kmole/min, kmol/min, kmole/hr, kmol/hr, kmole/day, kmol/day, lbmole/hr, lb/hr, barrel/day, gallons/min
     * @return flow rate in specified unit
     */
    public double getFlowRate(String flowunit);

    /**
     * Getter for property info.
     *
     * @return a {@link java.lang.String} object
     */
    public String getFluidInfo();

    /**
     * getFluidName.
     *
     * @return a {@link java.lang.String} object
     */
    public String getFluidName();

    /**
     * method to return heat capacity ratio/adiabatic index/Poisson constant.
     *
     * @return kappa
     */
    public double getGamma();

    public default double getGamma2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * getGasPhase.
     *
     * @return a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public PhaseInterface getGasPhase();

    /**
     * getGibbsEnergy.
     *
     * @return a double
     */
    public double getGibbsEnergy();

    /**
     * getHeatOfVaporization.
     *
     * @return a double
     */
    public double getHeatOfVaporization();

    /**
     * getHelmholtzEnergy.
     *
     * @return a double
     */
    public double getHelmholtzEnergy();

    /**
     * Getter for property hydrateCheck.
     *
     * @return a boolean
     */
    public boolean getHydrateCheck();

    /**
     * Get ideal liquid density of fluid in given unit.
     *
     * @param unit {@link java.lang.String} Supported units are kg/m3 and gr/cm3
     * @return a double
     */
    public double getIdealLiquidDensity(String unit);

    /**
     * method to return interfacial tension between two phases.
     *
     * @param phase1 phase number of phase1
     * @param phase2 phase number of phase2
     * @return interfacial tension with unit N/m
     */
    public double getInterfacialTension(int phase1, int phase2);

    /**
     * getInterfacialTension.
     *
     * @param phase1 phase number of phase1
     * @param phase2 phase number of phase2
     * @param unit a {@link java.lang.String} object
     * @return interfacial tension with specified unit
     */
    public double getInterfacialTension(int phase1, int phase2, String unit);

    /**
     * method to return interfacial tension between two phases.
     *
     * @param phase1 phase type of phase1 as string (valid phases are gas, oil, aqueous)
     * @param phase2 phase type of phase2 as string (valid phases are gas, oil, aqueous)
     * @return interfacial tension with unit N/m. If one or both phases does not exist - the method will return NaN
     */
    public double getInterfacialTension(String phase1, String phase2);

    /**
     * method to return internal energy (U) in unit J.
     *
     * @return internal energy in unit Joule (J)
     */
    public double getInternalEnergy();

    /**
     * method to return internal energy (U) in a specified unit.
     *
     * @param unit Supported units are 'J', 'J/mol', 'J/kg' and 'kJ/kg'
     * @return enthalpy in specified unit
     */
    public double getInternalEnergy(String unit);

    /**
     * getInterphaseProperties.
     *
     * @return a {@link neqsim.physicalproperties.interfaceproperties.InterphasePropertiesInterface} object
     */
    public InterphasePropertiesInterface getInterphaseProperties();

    /**
     * Get the Joule Thomson Coefficient of a system. Based on a phase mole fraction basis average
     *
     * @return Joule Thomson coefficient in K/bar
     */
    public double getJouleThomsonCoefficient();

    /**
     * Get the Joule Thomson Coefficient of a system. Based on a phase mole fraction basis average.
     *
     * @param unit Supported units are K/bar, C/bar
     * @return Joule Thomson coefficient in specified unit
     */
    public double getJouleThomsonCoefficient(String unit);

    /**
     * method to return heat capacity ratio/adiabatic index/Poisson constant.
     *
     * @return kappa
     */
    public double getKappa();

    /**
     * getKinematicViscosity.
     *
     * @return a double
     */
    public double getKinematicViscosity();

    /**
     * method to return kinematic viscosity in a specified unit.
     *
     * @param unit Supported units are m2/sec
     * @return kinematic viscosity in specified unit
     */
    public double getKinematicViscosity(String unit);

    /**
     * getLiquidPhase.
     *
     * @return a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public PhaseInterface getLiquidPhase();

    /**
     * getLiquidVolume.
     *
     * @return a double
     */
    public double getLiquidVolume();

    /**
     * getLowestGibbsEnergyPhase.
     *
     * @return a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public PhaseInterface getLowestGibbsEnergyPhase();

    /**
     * method to return mass of fluid.
     *
     * @param unit Supported units are kg, gr, tons
     * @return mass in specified unit
     */
    public double getMass(String unit);

    /**
     * Getter for property <code>maxNumberOfPhases</code>.
     *
     * @return Gets the maximum allowed number of phases to use.
     */
    public int getMaxNumberOfPhases();

    /**
     * getMixingRule.
     *
     * @return A MixingRuleTypeInterface
     */
    public MixingRuleTypeInterface getMixingRule();

    /**
     * getMixingRuleName.
     *
     * @return a {@link java.lang.String} object
     */
    public String getMixingRuleName();

    /**
     * Getter for property <code>modelName</code>.
     *
     * @return a {@link java.lang.String} object
     */
    public String getModelName();

    /**
     * Returns the overall mole composition vector in unit mole fraction.
     *
     * @return an array of type double
     */
    public double[] getMolarComposition();

    /**
     * Returns the overall composition vector in unit mass fraction.
     *
     * @return an array of type double
     */
    public double[] getWeightBasedComposition();

    /**
     * Get molar mass of system.
     *
     * <p>
     * Note: the return value is in kg/mol (SI), not g/mol. Multiply by 1000 to convert to g/mol, or use
     * {@link #getMolarMass(String)} with unit "g/mol".
     * </p>
     *
     * @return molar mass in unit kg/mol
     */
    public double getMolarMass();

    /**
     * Get molar mass of a fluid in the specified unit.
     *
     * @param unit Supported units are kg/mol, g/mol, gr/mol, lbm/lbmol
     * @return molar mass in specified unit
     */
    public double getMolarMass(String unit);

    /**
     * Get the total molar flow rate of individual components in a fluid.
     *
     * @return molar flow of individual components in unit mol/sec
     */
    public double[] getMolarRate();

    /**
     * method to return molar volume of the fluid note: without Peneloux volume correction.
     *
     * @return molar volume volume in unit m3/mol*1e5
     */
    public double getMolarVolume();

    /**
     * method to return molar volume of the fluid: eventual volume correction included.
     *
     * @param unit Supported units are m3/mol, litre/mol
     * @return molar volume volume in unit
     */
    public double getMolarVolume(String unit);

    /**
     * getMolecularWeights.
     *
     * @return an array of type double
     */
    public double[] getMolecularWeights();

    /**
     * getMoleFraction.
     *
     * @param phaseNumber a int
     * @return a double
     */
    public double getMoleFraction(int phaseNumber);

    /**
     * Get sum of mole fractions for all components. NB! init(0) must be called first.
     *
     * @return a double
     */
    public double getMoleFractionsSum();

    /**
     * getNormalBoilingPointTemperatures.
     *
     * @return an array of type double
     */
    public double[] getNormalBoilingPointTemperatures();

    /**
     * Get number of components added to System.
     *
     * @return the number of components in System.
     */
    public int getNumberOfComponents();

    /**
     * Getter for property <code>numberOfMoles</code>.
     *
     * @return a double
     * @deprecated Replaced by {@link getTotalNumberOfMoles}
     */
    @Deprecated
    public default double getNumberOfMoles() {
        return getTotalNumberOfMoles();
    }

    /**
     * getNumberOfOilFractionComponents.
     *
     * @return a int
     */
    public int getNumberOfOilFractionComponents();

    /**
     * Getter for property <code>numberOfPhases</code>.
     *
     * @return Number of phases used
     */
    public int getNumberOfPhases();

    /**
     * getOilFractionIDs.
     *
     * @return an array of int objects
     */
    public int[] getOilFractionIDs();

    /**
     * getOilFractionLiquidDensityAt25C.
     *
     * @return an array of type double
     */
    public double[] getOilFractionLiquidDensityAt25C();

    /**
     * getOilFractionMolecularMass.
     *
     * @return an array of type double
     */
    public double[] getOilFractionMolecularMass();

    /**
     * getOilFractionNormalBoilingPoints.
     *
     * @return an array of type double
     */
    public double[] getOilFractionNormalBoilingPoints();

    /**
     * Getter for property <code>PC</code>.
     *
     * @return Critical pressure in unit bara.
     */
    public double getPC();

    /**
     * Get phase number i from SystemInterface object.
     *
     * @param i Phase number
     * @return a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public PhaseInterface getPhase(int i);

    /**
     * getPhase.
     *
     * @param pt a {@link neqsim.thermo.phase.PhaseType} object
     * @return a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public PhaseInterface getPhase(PhaseType pt);

    /**
     * getPhase.
     *
     * @param phaseTypeName a {@link java.lang.String} object
     * @return a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public PhaseInterface getPhase(String phaseTypeName);

    /**
     * method to return phase fraction of selected phase.
     *
     * @param phaseTypeName gas/oil/aqueous
     * @param unit mole/volume/weight
     * @return phase: fraction in specified unit
     */
    public double getPhaseFraction(String phaseTypeName, String unit);

    /**
     * Indexed getter for property phaseIndex.
     *
     * @param i Phase number
     * @return PhaseIndex to index into phaseArray.
     */
    public int getPhaseIndex(int i);

    /**
     * Get property phaseIndex corresponding to a phase.
     *
     * @param phase Phase object to search for.
     * @return PhaseIndex to index into phaseArray.
     */
    public int getPhaseIndex(PhaseInterface phase);

    /**
     * Get property phaseIndex corresponding to a phase.
     *
     * @param phaseTypeName a {@link java.lang.String} object
     * @return PhaseIndex to index into phaseArray.
     */
    public int getPhaseIndex(String phaseTypeName);

    /**
     * Get phase number of phase of specific type.
     *
     * @param pt Phase type to look for.
     * @return Phase number
     */
    public int getPhaseNumberOfPhase(PhaseType pt);

    public default int getPhaseNumberOfPhase(String phaseTypeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * return the phase of to specified type if the phase does not exist, the method will return null.
     *
     * @param phaseTypeName the phase type to be returned (gas, oil, aqueous, wax, hydrate are supported)
     * @return a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public PhaseInterface getPhaseOfType(String phaseTypeName);

    /**
     * getPhases.
     *
     * @return an array of {@link neqsim.thermo.phase.PhaseInterface} objects
     */
    public PhaseInterface[] getPhases();

    /**
     * Get the pressure of the system.
     *
     * @return pressure in unit bara
     */
    public double getPressure();

    /**
     * Get the pressure of a specific phase in the system.
     *
     * @param phaseNumber Number of the phase to get pressure for
     * @return pressure in unit bara
     */
    public double getPressure(int phaseNumber);

    /**
     * Get the pressure of the system in a specified unit.
     *
     * @param unit Supported units are bara, barg, Pa, MPa, psi, psia, psig
     * @return pressure in specified unit
     */
    public double getPressure(String unit);

    /**
     * Get physical properties of System.
     *
     * @return System properties
     */
    public SystemProperties getProperties();

    /**
     * Get a specific physical property of the system.
     *
     * @param prop a {@link java.lang.String} Property to get.
     * @return a double
     */
    public double getProperty(String prop);

    /**
     * Get a specific physical property of a specific phase of the system.
     *
     * @param prop a {@link java.lang.String} Property to get.
     * @param phaseNum a int Phase number to get property of
     * @return a double
     */
    public double getProperty(String prop, int phaseNum);

    /**
     * Get a specific physical property of a component in a specific phase in the system.
     *
     * @param prop a {@link java.lang.String} Property to get.
     * @param compName a {@link java.lang.String} Component name to get property of
     * @param phaseNum a int Phase number to get property of
     * @return a double
     */
    public double getProperty(String prop, String compName, int phaseNum);

    /**
     * getResultTable.
     *
     * @return an array of {@link java.lang.String} objects
     */
    public String[][] getResultTable();

    /**
     * Get the speed of sound of a system. The sound speed is implemented based on a molar average over the phases
     *
     * @return speed of sound in m/s
     */
    public double getSoundSpeed();

    /**
     * Get the speed of sound of a system in a specific unit. The sound speed is implemented based on a molar average over
     * the phases
     *
     * @param unit Supported units are m/s, km/h
     * @return speed of sound in m/s
     */
    public double getSoundSpeed(String unit);

    /**
     * Getter for property standard.
     *
     * @return a {@link neqsim.standards.StandardInterface} object
     */
    public neqsim.standards.StandardInterface getStandard();

    /**
     * Getter for property standard.
     *
     * @param standardName a {@link java.lang.String} object
     * @return a {@link neqsim.standards.StandardInterface} object
     */
    public neqsim.standards.StandardInterface getStandard(String standardName);

    /**
     * Get critical temperature.
     *
     * @return Critical temperature in unit Kelvin
     */
    public double getTC();

    /**
     * Get temperature.
     *
     * @return temperature in unit Kelvin
     */
    public double getTemperature();

    /**
     * method to return temperature from a specific phase.
     *
     * @param phaseNumber phase to get temperature of
     * @return temperature in unit Kelvin
     */
    public double getTemperature(int phaseNumber);

    // TODO: is it possible for the phases to have different temperatures?
    /**
     * method to return temperature in a specified unit.
     *
     * @param unit Supported units are K, C, R
     * @return temperature in specified unit
     */
    public double getTemperature(String unit);

    /**
     * method to return conductivity of a fluid.
     *
     * @return conductivity in unit W/mK
     */
    public double getThermalConductivity();

    /**
     * method to return thermal conductivity in a specified unit.
     *
     * @param unit Supported units are W/mK, W/cmK
     * @return conductivity in specified unit
     */
    public double getThermalConductivity(String unit);

    /**
     * Getter for property <code>totalNumberOfMoles</code>.
     *
     * @return Total molar flow rate of fluid in unit mol/sec
     */
    public double getTotalNumberOfMoles();

    /**
     * method to return viscosity of a fluid.
     *
     * @return viscosity in unit kg/msec
     */
    public double getViscosity();

    /**
     * method to return viscosity in a specified unit.
     *
     * @param unit Supported units are kg/msec, cP (centipoise), Pas (Pascal*second)
     * @return viscosity in specified unit
     */
    public double getViscosity(String unit);

    /**
     * method to return fluid volume.
     *
     * @return volume in unit m3*1e5
     */
    public double getVolume();

    /**
     * method to return fluid volume.
     *
     * @param unit Supported units are m3, litre, m3/kg, m3/mol
     * @return volume in specified unit
     */
    public double getVolume(String unit);

    /**
     * method to return the volume fraction of a phase note: without Peneloux volume correction.
     *
     * @param phaseNumber number of the phase to get volume fraction for
     * @return volume fraction
     */
    public double getVolumeFraction(int phaseNumber);

    /**
     * getOilAssayCharacterisation.
     *
     * @return a {@link neqsim.thermo.characterization.OilAssayCharacterisation} object
     */
    public OilAssayCharacterisation getOilAssayCharacterisation();

    /**
     * getWaxCharacterisation.
     *
     * @return a {@link neqsim.thermo.characterization.WaxCharacterise} object
     */
    public neqsim.thermo.characterization.WaxCharacterise getWaxCharacterisation();

    /**
     * getWaxModel.
     *
     * @return a {@link neqsim.thermo.characterization.WaxModelInterface} object
     */
    public WaxModelInterface getWaxModel();

    /**
     * getWtFraction.
     *
     * @param phaseNumber a int
     * @return a double
     */
    public double getWtFraction(int phaseNumber);

    /**
     * method to return compressibility factor of a fluid compressibility factor is defined in EoS from PV=ZnRT where V is
     * total volume of fluid.
     *
     * @return compressibility factor Z
     */
    public double getZ();

    /**
     * method to return Z volume corrected gas compressibility.
     *
     * @return double Z volume corrected
     */
    public double getZvolcorr();

    public default boolean hasComponent(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean hasComponent(String name, boolean normalized) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode();

    /**
     * Verify if system has a phase of a specific type.
     *
     * @param pt PhaseType to look for
     * @return True if system contains a phase of requested type
     */
    public boolean hasPhaseType(PhaseType pt);

    public default boolean hasPhaseType(String phaseTypeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Getter for property hasPlusFraction.
     *
     * @return a boolean
     */
    public boolean hasPlusFraction();

    public default boolean hasIons() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean hasSolidPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean hasHydratePhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getHydrateFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default PhaseInterface getHydratePhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getpH() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * method to calculate thermodynamic properties of the fluid. The temperature, pressure, number of phases and
     * composition of the phases will be used as basis for calculation.
     *
     * @param initType - The number can be 0, 1, 2 or 3. 0: Set feed composition for all phases. 1: Calculation of
     * density, fugacities and Z-factor 2: 1 + calculation of enthalpy, entropy, Cp, Cv, and most other thermodynamic
     * properties 3: 1+2 + Calculation of composition derivatives of fugacity coefficients.
     */
    public void init(int initType);

    /**
     * method to calculate thermodynamic properties of the selected phase. The temperature, pressure, number of phases and
     * composition of the phase will be used as basis for calculation.
     *
     * @param initType - The number can be 0, 1, 2 or 3. 0: Set feed composition. 1: Calculation of density, fugacities
     * and Z-factor 2: 1 + calculation of enthalpy, entropy, Cp, Cv, and most other thermodynamic properties 3: 1+2 +
     * Calculation of composition derivatives of fugacity coefficients.
     * @param phaseNum a int
     */
    public void init(int initType, int phaseNum);

    /**
     * init_x_y.
     */
    public void init_x_y();

    /**
     * Calculate system beta values using Phase.getNumberOfMolesInPhase and getTotalNumberOfMoles.
     */
    public void initBeta();

    /**
     * initNumeric.
     */
    public void initNumeric();

    /**
     * Initialize / calculate all physical properties for all phases and interfaces.
     */
    public void initPhysicalProperties();

    /**
     * Initialize / calculate a specified physical properties for all phases and interfaces.
     *
     * @param ppt PhysicalPropertyType enum object.
     */
    public void initPhysicalProperties(PhysicalPropertyType ppt);

    public default void initPhysicalProperties(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void initProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * initRefPhases.
     */
    public void initRefPhases();

    public default void initThermoProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * initTotalNumberOfMoles.
     *
     * @param change a double
     */
    public void initTotalNumberOfMoles(double change);

    /**
     * invertPhaseTypes.
     */
    public void invertPhaseTypes();

    /**
     * isChemicalSystem.
     *
     * @return a boolean
     */
    public boolean isChemicalSystem();

    /**
     * isChemicalSystem.
     *
     * @param temp a boolean
     */
    public void isChemicalSystem(boolean temp);

    /**
     * isForcePhaseTypes.
     *
     * @return a boolean
     */
    public boolean isForcePhaseTypes();

    /**
     * isImplementedCompositionDeriativesofFugacity.
     *
     * @return a boolean
     */
    public boolean isImplementedCompositionDeriativesofFugacity();

    /**
     * isImplementedCompositionDeriativesofFugacity.
     *
     * @param isImpl a boolean
     */
    public void isImplementedCompositionDeriativesofFugacity(boolean isImpl);

    /**
     * isImplementedPressureDeriativesofFugacity.
     *
     * @return a boolean
     */
    public boolean isImplementedPressureDeriativesofFugacity();

    /**
     * isImplementedTemperatureDeriativesofFugacity.
     *
     * @return a boolean
     */
    public boolean isImplementedTemperatureDeriativesofFugacity();

    /**
     * isMultiphaseWaxCheck.
     *
     * @return a boolean
     */
    public boolean isMultiphaseWaxCheck();

    /**
     * Getter for property numericDerivatives.
     *
     * @return a boolean
     */
    public boolean isNumericDerivatives();

    /**
     * Returns true if phase exists and is not null.
     *
     * @param i Phase number
     * @return True if phase exists, false if not.
     */
    public boolean isPhase(int i);

    /**
     * normalizeBeta.
     */
    public void normalizeBeta();

    /**
     * Order phases 0-3, as many as there are, by density such that getPhase(0) is lightest.
     *
     * <p>
     * Typically GAS, LIQUID for two-phase or GAS, OIL, AQUEOUS for multiphase .
     * </p>
     */
    public void orderByDensity();

    /**
     * phaseToSystem.
     *
     * @param phaseNumber a int
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface phaseToSystem(int phaseNumber);

    /**
     * phaseToSystem.
     *
     * @param phaseNumber1 a int
     * @param phaseNumber2 a int
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface phaseToSystem(int phaseNumber1, int phaseNumber2);

    /**
     * phaseToSystem.
     *
     * @param newPhase a {@link neqsim.thermo.phase.PhaseInterface} object
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface phaseToSystem(PhaseInterface newPhase);

    /**
     * phaseToSystem.
     *
     * @param phaseName a {@link java.lang.String} object
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface phaseToSystem(String phaseName);

    public default void prettyPrint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * readFluid.
     *
     * @param fluidName a {@link java.lang.String} object
     */
    public void readFluid(String fluidName);

    /**
     * readObject.
     *
     * @param ID a int
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface readObject(int ID);

    /**
     * readObjectFromFile.
     *
     * @param filePath a {@link java.lang.String} object
     * @param fluidName a {@link java.lang.String} object
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface readObjectFromFile(String filePath, String fluidName);

    /**
     * reInitPhaseType.
     */
    public void reInitPhaseType();

    /**
     * removeComponent.
     *
     * @param name Name of the component to remove. See NeqSim database for component in the database.
     */
    public void removeComponent(String name);

    /**
     * removePhase.
     *
     * @param specPhase a int
     */
    public void removePhase(int specPhase);

    /**
     * removePhaseKeepTotalComposition.
     *
     * @param specPhase a int
     */
    public void removePhaseKeepTotalComposition(int specPhase);

    /**
     * renameComponent.
     *
     * @param oldName a {@link java.lang.String} object
     * @param newName a {@link java.lang.String} object
     */
    public void renameComponent(String oldName, String newName);

    /**
     * replacePhase.
     *
     * @param repPhase a int
     * @param newPhase a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public void replacePhase(int repPhase, PhaseInterface newPhase);

    /**
     * Set mole fractions of all components to 0.
     */
    public void reset();

    /**
     * reset_x_y.
     */
    public void reset_x_y();

    /**
     * resetCharacterisation.
     */
    public void resetCharacterisation();

    /**
     * resetDatabase.
     */
    public void resetDatabase();

    /**
     * resetPhysicalProperties.
     */
    public void resetPhysicalProperties();

    /**
     * Save System object to file.
     *
     * @param name File path to save to.
     */
    public void save(String name);

    /**
     * saveFluid.
     *
     * @param id a int
     */
    public void saveFluid(int id);

    /**
     * saveFluid.
     *
     * @param id a int
     * @param text a {@link java.lang.String} object
     */
    public void saveFluid(int id, String text);

    /**
     * saveObject.
     *
     * @param ID a int
     * @param text a {@link java.lang.String} object
     */
    public void saveObject(int ID, String text);

    /**
     * saveObjectToFile.
     *
     * @param filePath a {@link java.lang.String} object
     * @param fluidName a {@link java.lang.String} object
     */
    public void saveObjectToFile(String filePath, String fluidName);

    /**
     * saveToDataBase.
     */
    public void saveToDataBase();

    /**
     * setAllComponentsInPhase.
     *
     * @param phaseNum a int
     */
    public void setAllComponentsInPhase(int phaseNum);

    /**
     * Set phase type of all phases.
     *
     * @param pt PhaseType to set phases as.
     */
    public void setAllPhaseType(PhaseType pt);

    /**
     * setAttractiveTerm.
     *
     * @param i a int
     */
    public void setAttractiveTerm(int i);

    /**
     * Setter for property <code>beta</code>.
     * <p>
     * NB! Sets beta = b for first (heaviest) phase and 1-b for second (lightest) phase, not for multiphase systems.
     * </p>
     *
     * @param b Beta value to set.
     */
    public void setBeta(double b);

    /**
     * Setter for property <code>beta</code> for a given phase.
     *
     * @param phaseNum Phase number to set beta for.
     * @param b Beta value to set.
     */
    public void setBeta(int phaseNum, double b);

    /**
     * setBmixType.
     *
     * @param bmixType a int
     */
    public void setBmixType(int bmixType);

    /**
     * setComponentNames.
     *
     * @param componentNames an array of {@link java.lang.String} objects
     */
    public void setComponentNames(String[] componentNames);

    /**
     * setComponentNameTag.
     *
     * @param nameTag a {@link java.lang.String} object
     */
    public void setComponentNameTag(String nameTag);

    /**
     * setComponentNameTagOnNormalComponents.
     *
     * @param nameTag a {@link java.lang.String} object
     */
    public void setComponentNameTagOnNormalComponents(String nameTag);

    /**
     * Set the flow rate (moles) of all components to zero.
     */
    public void setEmptyFluid();

    /**
     * Setter for property info. .
     *
     * @param info a {@link java.lang.String} object
     */
    public void setFluidInfo(String info);

    /**
     * setFluidName.
     *
     * @param fluidName a {@link java.lang.String} object
     */
    public void setFluidName(String fluidName);

    /**
     * setForcePhaseTypes.
     *
     * @param forcePhaseTypes a boolean
     */
    public void setForcePhaseTypes(boolean forcePhaseTypes);

    /**
     * setHeavyTBPfractionAsPlusFraction.
     *
     * @return a boolean
     */
    public boolean setHeavyTBPfractionAsPlusFraction();

    /**
     * setHydrateCheck.
     *
     * @param hydrateCheck a boolean
     */
    public void setHydrateCheck(boolean hydrateCheck);

    /**
     * setImplementedCompositionDeriativesofFugacity.
     *
     * @param implementedCompositionDeriativesofFugacity a boolean
     */
    public void setImplementedCompositionDeriativesofFugacity(boolean implementedCompositionDeriativesofFugacity);

    /**
     * setImplementedPressureDeriativesofFugacity.
     *
     * @param implementedPressureDeriativesofFugacity a boolean
     */
    public void setImplementedPressureDeriativesofFugacity(boolean implementedPressureDeriativesofFugacity);

    /**
     * setImplementedTemperatureDeriativesofFugacity.
     *
     * @param implementedTemperatureDeriativesofFugacity a boolean
     */
    public void setImplementedTemperatureDeriativesofFugacity(boolean implementedTemperatureDeriativesofFugacity);

    /**
     * Setter for property <code>maxNumberOfPhases</code>.
     *
     * @param maxNumberOfPhases The maximum allowed number of phases to use.
     */
    public void setMaxNumberOfPhases(int maxNumberOfPhases);

    /**
     * method to set mixing rule used for the fluid.
     *
     * @param emrt MixingRuleTypeInterface enum
     */
    public void setMixingRule(MixingRuleTypeInterface emrt);

    public default void setMixingRule(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setMixingRule(String typename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * setMixingRule.
     *
     * @param typename a {@link java.lang.String} object
     * @param GEmodel a {@link java.lang.String} object
     */
    public void setMixingRule(String typename, String GEmodel);

    /**
     * setModel.
     *
     * @param model a {@link java.lang.String} object
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface setModel(String model);

    /**
     * This method is used to set the total molar composition of a fluid. The total flow rate will be kept constant. The
     * input mole fractions will be normalized.
     *
     * @param moles an array of type double
     */
    public void setMolarComposition(double[] moles);

    /**
     * This method is used to set the total molar composition of a characterized fluid. The total flow rate will be kept
     * constant. The input mole fractions will be normalized.
     *
     * @param molefractions is a double array taking the molar fraction of the components in the fluid. THe last fraction
     * in the array is the total molefraction of the characterized components.
     */
    public void setMolarCompositionOfPlusFluid(double[] molefractions);

    /**
     * This method is used to set the total molar composition of a plus fluid. The total flow rate will be kept constant.
     * The input mole fractions will be normalized.
     *
     * @param molefractions is a double array taking the molar fraction of the components in the fluid. THe last
     * molfraction is the mole fraction of the plus component
     */
    public void setMolarCompositionPlus(double[] molefractions);

    /**
     * setMolarFlowRates.
     *
     * @param moles an array of type double
     */
    public void setMolarFlowRates(double[] moles);

    /**
     * setComponentFlowRates.
     *
     * @param componentFlowRates an array of type double
     * @param unit a {@link java.lang.String} object. Allowed units are: "mol/sec", "mole/sec", "kmol/sec", "kmole/sec",
     * "kmol/hr", "kmole/hr", "mol/hr", "mole/hr", "mol/min", "mole/min", "kg/hr", "kg/sec", "kmol/day", "kmole/day"
     * (case-insensitive)
     */
    public void setComponentFlowRates(double[] componentFlowRates, String unit);

    /**
     * method to specify if calculations should check for more than two fluid phases.
     *
     * @param doMultiPhaseCheck Specify if the calculations should check for more than two fluid phases. Default is two
     * fluid phases (gas and liquid). If set to true the program will check for gas and multiple liquid phases (eg.
     * gas-oil-aqueous).
     */
    public void setMultiPhaseCheck(boolean doMultiPhaseCheck);

    /**
     * Enable or disable enhanced stability analysis for flash calculations. When enabled, uses Wilson K-value initial
     * guesses and tests both vapor-like and liquid-like trial phases. This is more robust for detecting liquid-liquid
     * equilibria in complex mixtures (e.g., sour gas, CO2 systems) but adds computational overhead. Default is false
     * (disabled).
     *
     * @param enhancedMultiPhaseCheck true to enable enhanced multi-phase detection
     */
    public void setEnhancedMultiPhaseCheck(boolean enhancedMultiPhaseCheck);

    /**
     * setMultiphaseWaxCheck.
     *
     * @param multiphaseWaxCheck a boolean
     */
    public void setMultiphaseWaxCheck(boolean multiphaseWaxCheck);

    public default void setWaxModelType(String modelName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Setter for property <code>numberOfPhases</code>.
     *
     * @param number Number of phases to use.
     */
    public void setNumberOfPhases(int number);

    /**
     * Setter for property numericDerivatives.
     *
     * @param numericDerivatives a boolean
     */
    public void setNumericDerivatives(boolean numericDerivatives);

    /**
     * Getter for property <code>PC</code>.
     *
     * @param PC Critical pressure to set in unit bara.
     */
    public void setPC(double PC);

    /**
     * Set critical properties and acentric factor for a component in all phases.
     *
     * @param componentIndex index of component to update
     * @param tc critical temperature in K
     * @param pc critical pressure in bara
     * @param acentricFactor component acentric factor
     */
    public void setComponentCriticalParameters(int componentIndex, double tc, double pc, double acentricFactor);

    /**
     * Set critical properties and acentric factor for a component in all phases.
     *
     * @param componentName name of component to update
     * @param tc critical temperature in K
     * @param pc critical pressure in bara
     * @param acentricFactor component acentric factor
     */
    public void setComponentCriticalParameters(String componentName, double tc, double pc, double acentricFactor);

    /**
     * Set Peneloux volume correction for a component in all phases.
     *
     * @param componentIndex index of component to update
     * @param volumeCorrection Peneloux volume correction
     */
    public void setComponentVolumeCorrection(int componentIndex, double volumeCorrection);

    /**
     * Set Peneloux volume correction for a component in all phases.
     *
     * @param componentName name of component to update
     * @param volumeCorrection Peneloux volume correction
     */
    public void setComponentVolumeCorrection(String componentName, double volumeCorrection);

    /**
     * Set binary interaction parameter for all phase mixing rules.
     *
     * @param component1 index of first component
     * @param component2 index of second component
     * @param value kij value
     */
    public void setBinaryInteractionParameter(int component1, int component2, double value);

    /**
     * Set binary interaction parameter for all phase mixing rules.
     *
     * @param component1 name of first component
     * @param component2 name of second component
     * @param value kij value
     */
    public void setBinaryInteractionParameter(String component1, String component2, double value);

    /**
     * Set <code>phaseArray[phaseIndex] = phase</code>. NB! Transfers the pressure and temperature from the currently
     * existing phase object at index numb
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     * @param index Phase index to insert object at
     */
    public void setPhase(PhaseInterface phase, int index);

    /**
     * Indexed setter for property <code>phaseIndex</code>. <code>this.phaseIndex[index] = phaseIndex;</code>
     *
     * @param index a int
     * @param phaseIndex a int
     */
    public void setPhaseIndex(int index, int phaseIndex);

    /**
     * Change the phase type of a given phase.
     *
     * @param phaseToChange the phase number of the phase to set phase type
     * @param pt PhaseType to set
     */
    public void setPhaseType(int phaseToChange, PhaseType pt);

    /**
     * Change the phase type of a given phase.
     *
     * @param phaseToChange the phase number of the phase to set phase type
     * @param phaseName String to set
     */
    public void setPhaseType(int phaseToChange, String phaseName);

    public default void setPhysicalPropertyModel(PhysicalPropertyModel ppm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setPhysicalPropertyModel(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setLiquidDensityModel(String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setLiquidDensityModel(String model, String phaseTypeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * method to set the pressure of a fluid (same pressure for all phases).
     *
     * @param pres pressure in unit bara (absolute pressure in bar)
     */
    public void setPressure(double pres);

    /**
     * method to set the pressure of a fluid (same pressure for all phases).
     *
     * @param newPressure in specified unit
     * @param unit unit can be bar, bara, barg or atm
     */
    public void setPressure(double newPressure, String unit);

    /**
     * Setter for property solidPhaseCheck.
     *
     * @param test a boolean
     */
    public void setSolidPhaseCheck(boolean test);

    /**
     * setSolidPhaseCheck.
     *
     * @param solidComponent a {@link java.lang.String} object
     */
    public void setSolidPhaseCheck(String solidComponent);

    /**
     * Setter for property standard.
     *
     * @param standardName a {@link java.lang.String} object
     */
    public void setStandard(String standardName);

    /**
     * Getter for property <code>TC</code>.
     *
     * @param TC Critical temperature to set
     */
    public void setTC(double TC);

    /**
     * Set the temperature of a fluid (same temperature for all phases).
     *
     * @param temp Temperature in unit Kelvin
     */
    public void setTemperature(double temp);

    /**
     * Set the temperature of a single phase in the fluid.
     *
     * @param temp Temperature in unit Kelvin
     * @param phaseNumber a int
     */
    public void setTemperature(double temp, int phaseNumber);

    /**
     * method to set the temperature of a fluid (same temperature for all phases).
     *
     * @param temp Temperature in specified unit
     * @param unit unit can be C or K (Celsius or Kelvin)
     */
    public void setTemperature(double temp, String unit);

    /**
     * setTotalFlowRate.
     *
     * @param flowRate a double
     * @param flowunit a {@link java.lang.String} object. flow units are: kg/sec, kg/min, kg/hr, kg/day, m3/sec, m3/min,
     * m3/hr, mole/sec, mol/sec, mole/min, mol/min, mole/hr, mol/hr, kmole/sec, kmol/sec, kmole/min, kmol/min, kmole/hr,
     * kmol/hr, kmole/day, kmol/day, Sm3/sec, Sm3/hr, Sm3/day, MSm3/day, MSm3/hr, idSm3/sec, idSm3/hr, idSm3/day
     */
    public void setTotalFlowRate(double flowRate, String flowunit);

    /**
     * Setter for property <code>totalNumberOfMoles</code>.
     *
     * @param totalNumberOfMoles Total molar flow rate of fluid in unit mol/sec
     */
    public void setTotalNumberOfMoles(double totalNumberOfMoles);

    /**
     * setUseTVasIndependentVariables.
     *
     * @param useTVasIndependentVariables a boolean
     */
    public void setUseTVasIndependentVariables(boolean useTVasIndependentVariables);

    /**
     * tuneModel.
     *
     * @param model a {@link java.lang.String} object
     * @param val a double
     * @param phaseNum a int
     */
    public void tuneModel(String model, double val, int phaseNum);

    /**
     * useVolumeCorrection.
     *
     * @param volcor a boolean
     */
    public void useVolumeCorrection(boolean volcor);

    /**
     * write.
     *
     * @param name a {@link java.lang.String} object
     * @param filename a {@link java.lang.String} object
     * @param newfile a boolean
     */
    public void write(String name, String filename, boolean newfile);

    /**
     * getKvector - return vector of equilibrium constants.
     *
     * @return an array of type double
     */
    public double[] getKvector();

    /**
     * getzvector - return vector of total molar composition.
     *
     * @return an array of type double
     */
    public double[] getzvector();

    /**
     * toJson - return String with json inormation of fluid.
     *
     * @return a {@link java.lang.String} object
     */
    public String toJson();

    /**
     * toCompJson - return String with json inormation of pure component properties of fluid.
     *
     * @return a {@link java.lang.String} object
     */
    public String toCompJson();

    /**
     * setForceSinglePhase - force the fluid to be single phase of type as spesified by phasetype input.
     *
     * @param phasetype a {@link neqsim.thermo.phase.PhaseType} object
     */
    public void setForceSinglePhase(PhaseType phasetype);

    /**
     * setForceSinglePhase - force the fluid to be single phase of type as spesified by phasetype input. phasetypename can
     * be GAS, OIL and AQUEOUS
     *
     * @param phasetypename a {@link java.lang.String} object
     */
    public void setForceSinglePhase(String phasetypename);

    /**
     * isInitialized.
     *
     * @return a boolean
     */
    public boolean isInitialized();

    /**
     * Sets the molar composition of components whose names contain the specified definition.
     *
     * @param nameDef the definition to match component names against
     * @param molarComposition an array of molar compositions to set for the matching components
     */
    public void setMolarCompositionOfNamedComponents(String nameDef, double[] molarComposition);

    /**
     * Adds a TBP fraction to the system.
     *
     * @param componentName the name of the component
     * @param numberOfMoles number of moles
     * @param density density of the component
     * @param boilingPoint boiling point
     */
    public void addTBPfraction3(String componentName, double numberOfMoles, double density, double boilingPoint);

    /**
     * Adds a TBP fraction to the system.
     *
     * @param componentName the name of the component
     * @param numberOfMoles number of moles
     * @param molarMass molar mass
     * @param density density of the component
     * @param boilingPoint boiling point
     */
    public void addTBPfraction4(String componentName, double numberOfMoles, double molarMass, double density, double boilingPoint);

    /**
     * calculateMolarMassFromDensityAndBoilingPoint.
     *
     * @param density a double
     * @param boilingPoint a double
     * @return a double
     */
    public double calculateMolarMassFromDensityAndBoilingPoint(double density, double boilingPoint);

    public default neqsim.util.validation.ValidationResult validateSetup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
