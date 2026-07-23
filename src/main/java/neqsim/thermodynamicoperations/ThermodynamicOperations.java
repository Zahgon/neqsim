package neqsim.thermodynamicoperations;

import java.awt.BorderLayout;
import java.awt.Container;
import java.util.Arrays;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.api.ioc.CalculationResult;
import neqsim.thermo.component.ComponentHydrate;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemProperties;
import neqsim.thermodynamicoperations.flashops.CalcIonicComposition;
import neqsim.thermodynamicoperations.flashops.CriticalPointFlash;
import neqsim.thermodynamicoperations.flashops.OptimizedVUflash;
import neqsim.thermodynamicoperations.flashops.PHflash;
import neqsim.thermodynamicoperations.flashops.PHflashSingleComp;
import neqsim.thermodynamicoperations.flashops.PHsolidFlash;
import neqsim.thermodynamicoperations.flashops.PSFlash;
import neqsim.thermodynamicoperations.flashops.PSFlashGERG2008;
import neqsim.thermodynamicoperations.flashops.PSFlashLeachman;
import neqsim.thermodynamicoperations.flashops.PSFlashVega;
import neqsim.thermodynamicoperations.flashops.PSflashSingleComp;
import neqsim.thermodynamicoperations.flashops.PVFflash;
import neqsim.thermodynamicoperations.flashops.PVflash;
import neqsim.thermodynamicoperations.flashops.PVrefluxflash;
import neqsim.thermodynamicoperations.flashops.SaturateWithWater;
import neqsim.thermodynamicoperations.flashops.SolidFlash1;
import neqsim.thermodynamicoperations.flashops.THflash;
import neqsim.thermodynamicoperations.flashops.TPgradientFlash;
import neqsim.thermodynamicoperations.flashops.TSFlash;
import neqsim.thermodynamicoperations.flashops.TUflash;
import neqsim.thermodynamicoperations.flashops.TVflash;
import neqsim.thermodynamicoperations.flashops.VHflashQfunc;
import neqsim.thermodynamicoperations.flashops.VUflashSingleComp;
import neqsim.thermodynamicoperations.flashops.dTPflash;
import neqsim.thermodynamicoperations.flashops.saturationops.AddIonToScaleSaturation;
import neqsim.thermodynamicoperations.flashops.saturationops.AsphalteneOnsetPressureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.AsphalteneOnsetTemperatureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.BubblePointPressureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.BubblePointPressureFlashDer;
import neqsim.thermodynamicoperations.flashops.saturationops.BubblePointTemperatureNoDer;
import neqsim.thermodynamicoperations.flashops.saturationops.CalcSaltSatauration;
import neqsim.thermodynamicoperations.flashops.saturationops.CapillaryDewPointFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.CheckScalePotential;
import neqsim.thermodynamicoperations.flashops.saturationops.ConstantDutyFlashInterface;
import neqsim.thermodynamicoperations.flashops.saturationops.ConstantDutyPressureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.ConstantDutyTemperatureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.CricondenbarFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.DewPointPressureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.DewPointTemperatureFlashDer;
import neqsim.thermodynamicoperations.flashops.saturationops.FreezingPointTemperatureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.HCdewPointPressureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.HydrateEquilibriumLine;
import neqsim.thermodynamicoperations.flashops.saturationops.HydrateFormationPressureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.HydrateFormationTemperatureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.HydrateInhibitorConcentrationFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.HydrateInhibitorwtFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.SolidComplexTemperatureCalc;
import neqsim.thermodynamicoperations.flashops.saturationops.WATcalc;
import neqsim.thermodynamicoperations.flashops.saturationops.WaterDewPointEquilibriumLine;
import neqsim.thermodynamicoperations.flashops.saturationops.WaterDewPointTemperatureFlash;
import neqsim.thermodynamicoperations.flashops.saturationops.WaterDewPointTemperatureMultiphaseFlash;
import neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops.CricondenBarFlash;
import neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops.CricondenThermFlash;
import neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops.HPTphaseEnvelope;
import neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops.PTPhaseEnvelopeMichelsen;
import neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops.PTphaseEnvelopeNew3;
import neqsim.thermodynamicoperations.phaseenvelopeops.reactivecurves.PloadingCurve2;
import neqsim.thermodynamicoperations.propertygenerator.OLGApropertyTableGeneratorWaterKeywordFormat;
import neqsim.thermodynamicoperations.propertygenerator.OLGApropertyTableGeneratorWaterStudents;
import neqsim.thermodynamicoperations.propertygenerator.OLGApropertyTableGeneratorWaterStudentsPH;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.exception.IsNaNException;

/**
 * ThermodynamicOperations class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ThermodynamicOperations implements java.io.Serializable, Cloneable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ThermodynamicOperations.class);

    private transient Thread thermoOperationThread = new Thread();

    private OperationInterface operation = null;

    SystemInterface system = null;

    boolean writeFile = false;

    String fileName = null;

    private boolean runAsThread = false;

    protected String[][] resultTable = null;

    /**
     * Constructor for ThermodynamicOperations.
     */
    public ThermodynamicOperations() {
    }

    /**
     * Constructor for ThermodynamicOperations.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ThermodynamicOperations(SystemInterface system) {
        this.system = system;
    }

    public SystemInterface getSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSystem(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TPSolidflash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TPVflash(double volumeSpec, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TPflash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TPflashSoreideWhitson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TPflash(boolean checkForSolids) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void hydrateTPflash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void hydrateTPflash(boolean checkForSolids) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void gasHydrateTPflash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface TPgradientFlash(double height, double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void dTPflash(String[] comps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void saturateWithWater() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void chemicalEquilibrium() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void reactiveTPflash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void reactivePHflash(double Hspec, int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void reactivePSflash(double Sspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PHflash(double Hspec, int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private boolean isPureComponentWithinEnthalpyRange(double Hspec) {
        if (system.getPhase(0).getNumberOfComponents() != 1) {
            return false;
        }
        double pc = system.getPhase(0).getComponent(0).getPC();
        double tc = system.getPhase(0).getComponent(0).getTC();
        if (system.getPressure() >= pc || system.getTemperature() >= tc) {
            return false;
        }
        SystemInterface tmpSystem = system.clone();
        ThermodynamicOperations ops = new ThermodynamicOperations(tmpSystem);
        try {
            ops.TPflash();
            if (tmpSystem.getPhase(0).getType() == PhaseType.GAS) {
                try {
                    ops.dewPointTemperatureFlash();
                } catch (Exception e) {
                    return false;
                }
            } else {
                ops.bubblePointTemperatureFlash();
            }
        } catch (Exception ex) {
            return false;
        }
        tmpSystem.init(3);
        double gasEnthalpy = tmpSystem.getPhase(0).getEnthalpy() / tmpSystem.getPhase(0).getNumberOfMolesInPhase() * tmpSystem.getTotalNumberOfMoles();
        double liqEnthalpy = tmpSystem.getPhase(1).getEnthalpy() / tmpSystem.getPhase(1).getNumberOfMolesInPhase() * tmpSystem.getTotalNumberOfMoles();
        return Hspec >= liqEnthalpy && Hspec <= gasEnthalpy;
    }

    public void PHflash(double Hspec, String enthalpyUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PHflash(double Hspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PHflashGERG2008(double Hspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PHflashLeachman(double Hspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PHflashVega(double Hspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PUflash(double Uspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PUflash(double Pspec, double Uspec, String unitPressure, String unitEnergy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PUflash(double Uspec, String unitEnergy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PHflash2(double Hspec, int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PVFflash(double vaporFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PVFflash(double vaporFraction, double pressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void criticalPointFlash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PHsolidFlash(double Hspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PSflash(double Sspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PSflash(double Sspec, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TSflash(double Sspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TSflash(double Sspec, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PSflashGERG2008(double Sspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PSflashLeachman(double Sspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PSflashVega(double Sspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PSflash2(double Sspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void VSflash(double volume, double entropy, String unitVol, String unitEntropy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void VSflash(double volume, double entropy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TVflash(double Vspec, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TVflash(double Vspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void THflash(double Hspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void THflash(double Hspec, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TUflash(double Uspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TUflash(double Uspec, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PVflash(double Vspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PVflash(double Vspec, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void TVfractionFlash(double Vspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void PVrefluxFlash(double refluxspec, int refluxPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void VHflash(double Vspec, double Hspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void VHflash(double volume, double enthalpy, String unitVol, String unitEnthalpy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void VUflash(double volume, double energy, String unitVol, String unitEnergy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void VUflash(double Vspec, double Uspec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private boolean isPureComponentWithinInternalEnergyRange(double Uspec) {
        if (system.getPhase(0).getNumberOfComponents() != 1) {
            return false;
        }
        double pc = system.getPhase(0).getComponent(0).getPC();
        double tc = system.getPhase(0).getComponent(0).getTC();
        if (system.getPressure() >= pc || system.getTemperature() >= tc) {
            return false;
        }
        SystemInterface tmpSystem = system.clone();
        ThermodynamicOperations ops = new ThermodynamicOperations(tmpSystem);
        try {
            ops.TPflash();
            if (tmpSystem.getPhase(0).getType() == PhaseType.GAS) {
                try {
                    ops.dewPointTemperatureFlash();
                } catch (Exception e) {
                    return false;
                }
            } else {
                ops.bubblePointTemperatureFlash();
            }
        } catch (Exception ex) {
            return false;
        }
        tmpSystem.init(2);
        double gasU = tmpSystem.getPhase(0).getInternalEnergy("J/mol") * tmpSystem.getTotalNumberOfMoles();
        double liqU = tmpSystem.getPhase(1).getInternalEnergy("J/mol") * tmpSystem.getTotalNumberOfMoles();
        return Uspec >= liqU && Uspec <= gasU;
    }

    public void bubblePointTemperatureFlash() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void freezingPointTemperatureFlash() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void freezingPointTemperatureFlash(String phaseName) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void waterDewPointTemperatureFlash() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void waterDewPointTemperatureMultiphaseFlash() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void waterPrecipitationTemperature() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcSaltSaturation(String saltName) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void checkScalePotential(int phaseNumber) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRelativeScalePotential(String saltName) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRelativeScalePotential(int phaseNumber, String saltName) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Reads one salt's relative scale potential from the latest scale-potential result table.
     *
     * @param saltName salt name to read from the result table
     * @return relative scale potential for the salt
     * @throws IllegalArgumentException if no result table exists or the salt is not reported
     */
    private double getRelativeScalePotentialFromTable(String saltName) {
        if (resultTable == null) {
            throw new IllegalArgumentException("No scale-potential result table is available");
        }
        for (int i = 1; i < resultTable.length; i++) {
            if (saltName.equals(resultTable[i][0])) {
                return Double.parseDouble(resultTable[i][1]);
            }
        }
        throw new IllegalArgumentException("Missing salt in scale-potential table: " + saltName);
    }

    public void addIonToScaleSaturation(int phaseNumber, String scaleSaltName, String nameOfIonToBeAdded) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void hydrateFormationPressure() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcWAT() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean waitAndCheckForFinishedCalculation(int maxTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void waitToFinishCalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcSolidComlexTemperature() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcSolidComlexTemperature(String comp1, String comp2) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calcImobilePhaseHydrateTemperature(double[] temperature, double[] pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcTOLHydrateFormationTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void hydrateInhibitorConcentration(String inhibitorName, double hydEqTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void hydrateInhibitorConcentrationSet(String inhibitorName, double wtfrac) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void hydrateFormationTemperature(double initialTemperatureGuess) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void hydrateFormationTemperature() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void hydrateFormationTemperature(int structure) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void hydrateEquilibriumLine(double minimumPressure, double maximumPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcCricoP(double[] cricondenBar, double[] cricondenBarX, double[] cricondenBarY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcCricoT(double[] cricondenTherm, double[] cricondenThermX, double[] cricondenThermY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void waterDewPointLine(double minimumPressure, double maximumPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCricondenBar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void bubblePointPressureFlash() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void bubblePointPressureFlash(boolean derivatives) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void constantPhaseFractionPressureFlash(double fraction) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void constantPhaseFractionTemperatureFlash(double fraction) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void dewPointMach(String componentName, String specification, double spec) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void dewPointTemperatureFlash() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void dewPointTemperatureFlash(boolean derivatives) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void capillaryDewPointTemperatureFlash(double poreRadiusM) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void capillaryDewPointTemperatureFlash(double poreRadiusM, double contactAngleRad) throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void dewPointPressureFlashHC() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void dewPointPressureFlash() throws IsNaNException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public org.jfree.chart.JFreeChart getJfreeChart() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // public void dewPointPressureFlash(){
    // constantDutyFlashInterface operation = new constantDutyPressureFlash(system);
    // operation.setBeta((1-1e-7));
    // operation.run();
    // }
    public void calcPTphaseEnvelope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPTphaseEnvelope(boolean bubfirst, double lowPres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPTphaseEnvelope(double lowPres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPTphaseEnvelope(boolean bubfirst) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPTphaseEnvelope(double lowPres, double phasefraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates a PT phase envelope.
     *
     * @deprecated Use {@link #calcPTphaseEnvelope()} instead. This method now delegates to the standard phase envelope
     * calculation.
     */
    @Deprecated
    public void calcPTphaseEnvelope2() {
        calcPTphaseEnvelope();
    }

    /**
     * Calculates a PT phase envelope.
     *
     * @deprecated Use {@link #calcPTphaseEnvelope()} instead. This method now delegates to the standard phase envelope
     * calculation.
     */
    @Deprecated
    public void calcPTphaseEnvelopeNew() {
        calcPTphaseEnvelope();
    }

    public void calcPTphaseEnvelopeNew3(double minPressure, double maxPressure, double minTemp, double maxTemp, double pressureStep, double tempStep) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPTphaseEnvelopeWithQualityLines(double[] betaValues) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPTphaseEnvelopeWithQualityLines(boolean bubfirst, double[] betaValues) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPTphaseEnvelopeWithStabilityAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void OLGApropTable(double minTemp, double maxTemp, int temperatureSteps, double minPres, double maxPres, int pressureSteps, String filename, int TABtype) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void OLGApropTablePH(double minEnthalpy, double maxEnthalpy, int enthalpySteps, double minPres, double maxPres, int pressureSteps, String filename, int TABtype) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPloadingCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcHPTphaseEnvelope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // public double[] get(String name){
    // return operation.get(name);
    // }
    public double[][] getData() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[][] getDataPoints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dewPointTemperatureCondensationRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setResultTable(String[][] resultTable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public void display() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] get(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] get(String name, double[] defaultValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops.EnvelopeSegment> getEnvelopeSegments() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OperationInterface getOperation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRunAsThread() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRunAsThread(boolean runAsThread) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Thread getThermoOperationThread() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThermoOperationThread(Thread thermoOperationThread) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addData(String name, double[][] data) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcIonComposition(int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void flash(FlashType flashType, double spec1, double spec2, String unitSpec1, String unitSpec2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CalculationResult propertyFlash(List<Double> Spec1, List<Double> Spec2, int FlashMode, List<String> components, List<List<Double>> onlineFractions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== ASPHALTENE STABILITY METHODS ====================
    public double asphalteneOnsetPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double asphalteneOnsetPressure(double startPressure, double minPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double asphalteneOnsetTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double asphalteneOnsetTemperature(double startTemperature, double minTemperature, double maxTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Definitions of flash types.
     */
    public static enum FlashType {

        TP,
        PT,
        PH,
        PS,
        TV,
        TS
    }
}
