package neqsim.pvtsimulation.simulation;

import java.util.ArrayList;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.pvtsimulation.util.parameterfitting.CMEFunction;
import neqsim.statistics.parameterfitting.SampleSet;
import neqsim.statistics.parameterfitting.SampleValue;
import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardt;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * ConstantMassExpansion class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ConstantMassExpansion extends BasePVTsimulation {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ConstantMassExpansion.class);

    double[] relativeVolume = null;

    double[] totalVolume = null;

    private double[] liquidRelativeVolume = null;

    private double[] viscosity = null;

    private double[] viscosityOil = null;

    private double[] Zgas = null;

    private double[] density = null;

    private double[] Yfactor = null;

    private double[] isoThermalCompressibility = null;

    private double[] gasExpensionFactor = null;

    private double[] gasFormationVolumeFactor = null;

    private double[] Bg = null;

    private double[] gasStandardVolume = null;

    private double[] gasVolume = null;

    boolean saturationConditionFound = false;

    private double saturationIsoThermalCompressibility = 0.0;

    double[] temperatures = null;

    /**
     * Constructor for ConstantMassExpansion.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ConstantMassExpansion(SystemInterface tempSystem) {
        super(tempSystem);
    }

    public void calcSaturationConditions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSaturationPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runTuning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getRelativeVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLiquidRelativeVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getZgas() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getYfactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getBg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getIsoThermalCompressibility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSaturationIsoThermalCompressibility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperaturesAndPressures(double[] temperature, double[] pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // QC/QA Methods per Whitson methodology (https://wiki.whitson.com/phase_behavior/pvt_exp/CCE/)
    // ============================================================================
    public boolean validateMassBalance(double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calculateZFactorQC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calculateRelativeVolumeDeviation(double[] experimentalRelVol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateAAD(double[] experimentalRelVol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateQCReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
