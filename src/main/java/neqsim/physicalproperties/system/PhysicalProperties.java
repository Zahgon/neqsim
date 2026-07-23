/*
 * PhysicalProperties.java
 *
 * Created on 29. oktober 2000, 16:13
 */
package neqsim.physicalproperties.system;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.conductivity.CO2ConductivityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.conductivity.ChungDenseConductivityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.conductivity.FrictionTheoryConductivityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.conductivity.HydrogenConductivityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.conductivity.PFCTConductivityMethodMod86;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.conductivity.WaterConductivityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.diffusivity.CorrespondingStatesDiffusivity;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.CO2ViscosityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.FrictionTheoryViscosityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.KTAViscosityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.KTAViscosityMethodMod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.LBCViscosityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.MethaneViscosityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.MuznyModViscosityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.MuznyViscosityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.PFCTViscosityMethod;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.PFCTViscosityMethodHeavyOil;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.PFCTViscosityMethodMod86;
import neqsim.physicalproperties.methods.gasphysicalproperties.conductivity.ChungConductivityMethod;
import neqsim.physicalproperties.methods.gasphysicalproperties.diffusivity.FullerSchettlerGiddingsDiffusivity;
import neqsim.physicalproperties.methods.gasphysicalproperties.diffusivity.WilkeLeeDiffusivity;
import neqsim.physicalproperties.methods.liquidphysicalproperties.conductivity.FilippovConductivityMethod;
import neqsim.physicalproperties.methods.liquidphysicalproperties.density.Costald;
import neqsim.physicalproperties.methods.liquidphysicalproperties.diffusivity.AmineDiffusivity;
import neqsim.physicalproperties.methods.liquidphysicalproperties.diffusivity.HaydukMinhasDiffusivity;
import neqsim.physicalproperties.methods.liquidphysicalproperties.diffusivity.HighPressureDiffusivity;
import neqsim.physicalproperties.methods.liquidphysicalproperties.diffusivity.SiddiqiLucasMethod;
import neqsim.physicalproperties.methods.liquidphysicalproperties.diffusivity.TynCalusDiffusivity;
import neqsim.physicalproperties.methods.liquidphysicalproperties.diffusivity.WilkeChangDiffusivity;
import neqsim.physicalproperties.methods.methodinterface.ConductivityInterface;
import neqsim.physicalproperties.methods.methodinterface.DensityInterface;
import neqsim.physicalproperties.methods.methodinterface.DiffusivityInterface;
import neqsim.physicalproperties.methods.methodinterface.ViscosityInterface;
import neqsim.physicalproperties.mixingrule.PhysicalPropertyMixingRuleInterface;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseInterface;

/**
 * Abstract PhysicalProperties class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public abstract class PhysicalProperties implements Cloneable, ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhysicalProperties.class);

    protected PhaseInterface phase;

    protected int binaryDiffusionCoefficientMethod;

    protected int multicomponentDiffusionMethod;

    private PhysicalPropertyMixingRuleInterface mixingRule = null;

    public ConductivityInterface conductivityCalc;

    public ViscosityInterface viscosityCalc;

    public DiffusivityInterface diffusivityCalc;

    public DensityInterface densityCalc;

    public double kinematicViscosity = 0;

    public double density = 0;

    public double viscosity = 0;

    public double conductivity = 0;

    private double[] waxViscosityParameter = { 37.82, 83.96, 8.559e6 };

    /**
     * Constructor for PhysicalProperties.
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public PhysicalProperties(PhaseInterface phase) {
        setPhase(phase);
    }

    /**
     * Constructor for PhysicalProperties.
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     * @param binaryDiffusionCoefficientMethod a int
     * @param multicomponentDiffusionMethod a int
     */
    public PhysicalProperties(PhaseInterface phase, int binaryDiffusionCoefficientMethod, int multicomponentDiffusionMethod) {
        this(phase);
        this.binaryDiffusionCoefficientMethod = binaryDiffusionCoefficientMethod;
        this.multicomponentDiffusionMethod = multicomponentDiffusionMethod;
    }

    @Override
    public PhysicalProperties clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PhaseInterface getPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PhysicalPropertyMixingRuleInterface getMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMixingRule(PhysicalPropertyMixingRuleInterface mixingRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMixingRuleNull() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ViscosityInterface getViscosityModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDensityModel(String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConductivityModel(String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setViscosityModel(String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLbcParameters(double[] parameters) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLbcParameter(int index, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLbcParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isLBCViscosityModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPFCTViscosityModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCspViscosityCorrectionFactors(double[] correctionFactors) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCspViscosityParameters(double[] parameters) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCspViscosityCorrectionFactor(int index, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCspViscosityParameter(int index, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getCspViscosityCorrectionFactors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getCspViscosityParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDiffusionCoefficientModel(String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ConductivityInterface getConductivityModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBinaryDiffusionCoefficientMethod(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMulticomponentDiffusionMethod(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcKinematicViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPhases() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPhase(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void init(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void init(PhaseInterface phase, PhysicalPropertyType ppt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void init(PhaseInterface phase, String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getViscosityOfWaxyOil(double waxVolumeFraction, double shareRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPureComponentViscosity(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKinematicViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDiffusionCoefficient(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDiffusionCoefficient(String comp1, String comp2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFickDiffusionCoefficient(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcEffectiveDiffusionCoefficients() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEffectiveDiffusionCoefficient(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEffectiveDiffusionCoefficient(String compName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEffectiveSchmidtNumber(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getWaxViscosityParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaxViscosityParameter(double[] waxViscosityParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaxViscosityParameter(int paramNumber, double waxViscosityParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
