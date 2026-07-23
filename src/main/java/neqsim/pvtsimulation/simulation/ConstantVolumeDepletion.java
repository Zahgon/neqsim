package neqsim.pvtsimulation.simulation;

import java.util.ArrayList;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.pvtsimulation.util.parameterfitting.CVDFunction;
import neqsim.statistics.parameterfitting.SampleSet;
import neqsim.statistics.parameterfitting.SampleValue;
import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardt;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * ConstantVolumeDepletion class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ConstantVolumeDepletion extends BasePVTsimulation {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ConstantVolumeDepletion.class);

    private double[] relativeVolume = null;

    double[] totalVolume = null;

    double[] liquidVolumeRelativeToVsat = null;

    double[] liquidVolume = null;

    boolean saturationConditionFound = false;

    private double[] liquidRelativeVolume = null;

    private double[] Zmix;

    private double[] Zgas = null;

    private double[] cummulativeMolePercDepleted = null;

    double[] temperatures = null;

    double[] pressure = null;

    /**
     * Constructor for ConstantVolumeDepletion.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ConstantVolumeDepletion(SystemInterface tempSystem) {
        super(tempSystem);
    }

    public void setTemperaturesAndPressures(double[] temperature, double[] pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcSaturationConditions() {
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

    @Override
    public double getSaturationPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getZmix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getZgas() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLiquidRelativeVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getCummulativeMolePercDepleted() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // QC/QA Methods per Whitson methodology (https://wiki.whitson.com/phase_behavior/pvt_exp/CVD/)
    // ============================================================================
    public double[][] calculateKValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean validateMaterialBalance(double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calculateGasDensityQC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calculateOilDensityQC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLiquidDropoutCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateQCReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
